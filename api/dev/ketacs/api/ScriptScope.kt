package dev.ketacs.api

/**
 * The implicit receiver of a `.kts` script.
 *
 * Top-level script code runs against this scope and registers the commands the
 * script offers. Implementations are provided by the host; a script must not
 * implement or subclass this interface.
 */
interface ScriptScope {
    /**
     * Registers a command under [name].
     *
     * [description] is shown in the command list and may be empty. [body] runs
     * later, when the user invokes the command, with a [CommandContext] as its
     * receiver; it is a suspend function and may take time without blocking the
     * UI.
     *
     * [acceptsPrefixArgument] opts the command in to the universal argument:
     * when it is `true`, the command may be invoked with a numeric prefix
     * argument and reads it from [CommandContext.prefixArgument]. When it is
     * `false`, the universal argument refuses to run the command.
     */
    fun command(
        name: String,
        description: String = "",
        acceptsPrefixArgument: Boolean = false,
        body: suspend CommandContext.() -> Unit,
    )

    /**
     * Registers the command [name], which shows a menu above the minibuffer:
     *
     * ```kotlin
     * menu("cue-menu", description = "Walk through the cues") {
     *     group("Go to") {
     *         key("n", "Next cue", "cue-next", stay = true)
     *         key("p", "Previous cue", "cue-previous", stay = true)
     *     }
     * }
     * ```
     *
     * The letter runs the entry. It is a command like any other: bind a key to
     * it with [bind], and it runs from the palette too. See [MenuScope].
     */
    fun menu(name: String, description: String = "", block: MenuScope.() -> Unit) {
        // A mistake in the menu is a problem of the script, not of the first use.
        MenuScope().block()
        command(name, description) { showMenu(name, block) }
    }

    /**
     * Records a load of [path] relative to the script root. [path] names a
     * folder when it ends with `/`, for example `lib/`, whose `.kts`
     * files load recursively in path order, or one script file, for example
     * `x.kts`. The path must stay inside the script root. The call only
     * records the request: the files load after the calling script finished,
     * each on its own, so a broken file only breaks itself. Loading the same
     * file twice counts once, and loaded files do not share declarations.
     * The default implementation throws, as in [bind]: a scope that does not
     * record loads fails loudly instead of dropping the request.
     */
    fun load(path: String) {
        throw UnsupportedOperationException("This scope does not record loads")
    }

    /**
     * Turns the built-in feature [feature] on for this reload and records
     * the keywords written in [block] on a [UseScope] receiver, for example
     * `use(createCommand)` or `use(copyExample) { enabled = false }`. Only
     * `init.kts`, the entry point, may use features: a `use` call in any
     * other file is reported as a problem and does not turn the feature
     * on. A feature whose [UseScope.enabled] stays `false` is recorded as
     * off and does not become available. The default implementation throws,
     * as in [bind]: a scope that does not record features fails loudly
     * instead of dropping the request.
     */
    fun <F : Feature> use(feature: F, block: UseScope<F>.() -> Unit = {}) {
        throw UnsupportedOperationException("This scope does not record features")
    }

    /**
     * Registers an alias: [name] becomes an ordinary script command whose
     * body runs [target] with the argument of the invocation.
     *
     * A [target] that starts with `ide:` dispatches the native IDE action
     * whose id is the part after the prefix; any other target runs the
     * registered command named by it. [name] follows the command name rules,
     * so the alias lists in the command view, binds with [bind] and shows in
     * describe-command and history like any other script command. The target
     * is resolved when the alias runs, so a missing or unavailable target is
     * reported then, not when the script loads. [description] overrides the
     * default description `Runs <target>`.
     */
    fun alias(name: String, target: String, description: String = "") {
        command(name, description.ifEmpty { "Runs $target" }) {
            if (target.startsWith("ide:")) {
                val actionId = target.removePrefix("ide:")
                val result = executeAction(actionId)
                when (result) {
                    ActionDispatchResult.Dispatched -> Unit
                    ActionDispatchResult.Missing ->
                        throw CommandAbortException("No such IDE action: $actionId")
                    is ActionDispatchResult.Unavailable ->
                        throw CommandAbortException("$target is not available here: ${result.reason}")
                    is ActionDispatchResult.Failed ->
                        throw CommandAbortException("$target failed: ${result.reason}")
                }
            } else {
                execute(target, argument)
            }
        }
    }

    /**
     * Binds [command] to the key sequence written in [keys], for example
     * `bind("C-c u", "uppercase-selection")`.
     *
     * [keys] is a whitespace-separated sequence of strokes in Emacs
     * notation: `C-` is Control, `M-` Alt/Meta, `S-` Shift and `D-` the
     * platform Command/Meta modifier; named keys include `RET`, `TAB`, `ESC`,
     * `SPC`, `DEL`, the arrow keys and `F1` to `F24`. The first stroke must
     * carry `C`, `M` or `D`, or be `ESC` or a function key, so ordinary
     * typing is never captured. The binding is registered with the script and
     * published with the reload that loads it; a sequence that is already
     * bound to another command is reported as a problem instead of being
     * replaced.
     *
     * With [shadow] set to `true` the binding wins over an IDE shortcut on
     * the same first key in the IDE windows: its shortcut takes precedence
     * over the keymap action. The IDE keymap itself is not changed, and
     * removing the line or setting [shadow] back to `false` gives the key
     * back to the IDE after a reload. The default value is `false`, so a
     * colliding binding stays inactive unless the
     * `Allow key bindings to shadow IDE shortcuts` setting is on or the
     * binding asks for it. The default implementation throws: a scope that
     * does not record key bindings fails loudly instead of dropping the
     * binding.
     */
    fun bind(keys: String, command: String, shadow: Boolean = false) {
        throw UnsupportedOperationException("This scope does not record key bindings")
    }

    /**
     * Removes the binding of the key sequence written in [keys], for example
     * `unbind("C-c u")`. It removes a binding of the script's own layer only
     * and never a native IDE shortcut. The default implementation throws, as
     * in [bind].
     */
    fun unbind(keys: String) {
        throw UnsupportedOperationException("This scope does not record key bindings")
    }

    /**
     * Changes the look of [target], a part of the Ketacs interface, for
     * example `style(minibuffer.prompt) { foreground = "#3574F0" }`. The
     * targets are the properties of `minibuffer`, see [MinibufferStyles]. To
     * change all of them at once, use [theme].
     *
     * [block] runs immediately, only to record what it sets on [StyleScope].
     * When several calls set the same thing of one target, the last one wins.
     * An invalid color is reported as a problem and changes nothing.
     * Removing the call gives the target its theme look back after a reload.
     * Project scripts cannot change styles. The default implementation
     * throws, as in [bind].
     */
    fun style(target: StyleTarget, block: StyleScope.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record styles")
    }

    /**
     * Changes how the minibuffer behaves, for example
     * `minibuffer { autoHide = true }`. Its look is changed with [style].
     *
     * [block] runs immediately, only to record what it sets on
     * [MinibufferScope]. When several calls set the same thing, the last one
     * wins. Removing the call brings the default back after a reload. Project
     * scripts cannot change the minibuffer. The default implementation
     * throws, as in [bind].
     */
    fun minibuffer(block: MinibufferScope.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record minibuffer options")
    }

    /**
     * Declares the mode [name] and records its bindings with a [ModeScope]
     * receiver. The bindings behave like the script's own [bind] and
     * [unbind] but are only active where the mode applies to the invocation
     * that starts them: [whenLanguage] matches the language id of the file,
     * [whenExtension] its file extension and [whenEditor] whether the
     * invocation starts from an editor. Every selector is optional but at
     * least one must be given, and a mode name follows the command name
     * rules. [body] is not suspending and runs immediately while the script
     * is evaluated, only to record the bindings. The default implementation
     * throws, as in [bind]: a scope that does not record modes fails loudly
     * instead of dropping the bindings.
     */
    fun mode(
        name: String,
        whenLanguage: String? = null,
        whenExtension: String? = null,
        whenEditor: Boolean? = null,
        body: ModeScope.() -> Unit,
    ) {
        throw UnsupportedOperationException("This scope does not record modes")
    }

    /**
     * Registers the hook [id] to run [body] when a project is opened.
     *
     * [body] runs with a [ProjectHookContext] as its receiver, after the
     * opened project's scripts are ready; it may suspend but cannot prompt
     * the user. The id follows the command name rules and must be unique
     * for this event within the script. The default implementation throws,
     * as in [bind]: a scope that does not record hooks fails loudly instead
     * of dropping the registration.
     */
    fun onProjectOpened(id: String, body: suspend ProjectHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] when the IDE opens a file.
     *
     * [body] runs with a [FileHookContext] as its receiver, after the
     * platform has opened the file; it may suspend but cannot prompt the
     * user. The id follows the command name rules and must be unique for
     * this event within the script. The default implementation throws, as
     * in [bind].
     */
    fun onFileOpened(id: String, body: suspend FileHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] after a file is saved.
     *
     * [body] runs with a [FileHookContext] as its receiver and cannot prompt
     * the user; bursts of saves of one file are coalesced into one run by the
     * host, and the hook never triggers another save. The id follows the
     * command name rules and must be unique for this event within the
     * script. The default implementation throws, as in [bind].
     */
    fun onAfterSave(id: String, body: suspend FileHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] shortly after the text of an open
     * file changed, once the changes pause.
     *
     * [body] runs with a [FileHookContext] as its receiver and cannot prompt
     * the user. Changes made while it runs start another run afterwards, and
     * [FileHookContext.showCues] then leaves the cues as they are until
     * that run. The id follows the command name rules and must be unique for
     * this event within the script. The default implementation throws, as in
     * [bind].
     */
    fun onTextChanged(id: String, body: suspend FileHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] after files of the project
     * changed on disk, also when another program changed them and when they
     * are not open in the IDE.
     *
     * [body] runs with a [FilesChangedHookContext] as its receiver and cannot
     * prompt the user. A burst of changes in one project is one run that
     * sees all changed files. Changes made while the hook runs start another
     * run afterwards, so a hook that changes project files itself must not
     * do so on every run. Deleted files are not reported. The id follows the
     * command name rules and must be unique for this event within the
     * script. The default implementation throws, as in [bind].
     */
    fun onFilesChanged(id: String, body: suspend FilesChangedHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] after a build of the IDE ended,
     * such as Build Project. A Gradle task that runs as a run configuration
     * is reported by [onRunFinished]. The id and the rules for the body are
     * as in [onFileOpened].
     */
    fun onBuildFinished(id: String, body: suspend BuildHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] after the process of a run
     * configuration ended: a program, tests or a Gradle task. The id and the
     * rules for the body are as in [onFileOpened].
     */
    fun onRunFinished(id: String, body: suspend RunHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] after another git branch was
     * checked out, in the IDE or in a terminal. The id and the rules for the
     * body are as in [onFileOpened].
     */
    fun onBranchChanged(id: String, body: suspend BranchHookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }

    /**
     * Registers the hook [id] to run [body] every [seconds], in every open
     * project the script is for. A run that takes longer skips turns, and a
     * reload starts the interval over. The id and the rules for the body are
     * as in [onFileOpened].
     */
    fun onTimer(id: String, seconds: Int, body: suspend HookContext.() -> Unit) {
        throw UnsupportedOperationException("This scope does not record hooks")
    }
}
