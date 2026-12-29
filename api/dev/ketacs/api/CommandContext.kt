package dev.ketacs.api

import java.nio.file.Path

/**
 * The receiver of a command body while it runs.
 *
 * Implementations are provided by the host; a script must not implement or
 * subclass this interface.
 *
 * ## Prompts and cancellation
 *
 * The `readString`, `readChoice`, `readInt` and `confirm` helpers ask the
 * user for input in the minibuffer line. Every prompt suspends the calling
 * coroutine instead of blocking the UI thread, and a command can issue
 * several prompts in sequence. Only one prompt is open per project at a
 * time; a command that prompts while another command's prompt is open fails
 * with a [CommandAbortException].
 *
 * Escape or C-gduring a prompt cancels the whole command: the suspended
 * call throws [CancellationException] and the coroutine is cancelled, the
 * prompt closes, focus returns to the component the command was invoked
 * from and nothing is echoed. Cancellation is not an ordinary failure: a
 * body that catches [Exception] must let it propagate — rethrow it or stop
 * the body — because a cancelled command must not keep running or report
 * its cancellation as a result.
 *
 * A `withTimeout` of the body that runs out cancels only its own block. When
 * the body lets it propagate, the command is reported as failed.
 */
interface CommandContext {
    /**
     * Immutable snapshot of the project that initiated the invocation, or
     * `null` when no project was open. The snapshot is a portable value; it
     * does not retain the native project object. It is frozen when the
     * invocation is captured, before the minibuffer opens, and every frame
     * of the invocation reuses the same value.
     */
    val project: ProjectInfo?

    /**
     * Immutable snapshot of the file the initiating editor showed, or `null`
     * when the invocation had no editor or the editor showed no file. The
     * snapshot is a portable value; it does not retain the native file. It
     * is frozen when the invocation is captured, so a file renamed
     * afterwards still appears under its captured name.
     */
    val file: FileInfo?

    /** Whether the invocation captured an editor. */
    val hasEditor: Boolean

    /**
     * The primary selection captured at invocation as text, or `null` when
     * no selection was active. It is a snapshot: later editor changes are
     * not reflected in it, and editor mutations work against the invocation's
     * own tracked selection instead.
     */
    val selection: String?

    /** The folder of the user's `init.kts`, or `null` when this context has none. */
    val scriptsFolder: Path?
        get() = null

    /**
     * The argument supplied for this command invocation, or `null` when
     * omitted. [execute] supplies one, and so does a click on an [EditorCue].
     */
    val argument: String?

    /**
     * The universal argument this command was invoked with, or `null` when no
     * universal argument was given. Only a command that declared
     * `acceptsPrefixArgument = true` ever runs with one.
     */
    val prefixArgument: Int?
        get() = null

    /**
     * Runs another registered command in this command's invocation and
     * returns when it is done. For a built-in that is when its prompt ends;
     * cancelling that prompt cancels this command too. A command that
     * replaces a built-in runs the original as `builtin:<name>`. A built-in
     * ignores [argument].
     */
    suspend fun execute(name: String, argument: String? = null)

    /**
     * Runs the command [name] like [execute] and answers its prompts with
     * [answers], in the order it asks. An answer is what the user would
     * type: a text, a number, a path or the label of a choice. When the
     * answers run out, or the command refuses one, it asks the user from
     * there on.
     *
     * Two kinds of questions always go to the user and use no answer: the
     * y-or-n questions of [confirm], and choices that show a place in the
     * text. The prompts of a built-in command take no answers either.
     */
    suspend fun executeWith(name: String, vararg answers: String): Unit =
        throw UnsupportedOperationException("This context cannot answer the prompts of a command")

    /**
     * Dispatches a native IDE action against the initiating context. The
     * command continues from where the action leaves the text and the caret.
     */
    suspend fun executeAction(actionId: String): ActionDispatchResult = ActionDispatchResult.Missing

    /**
     * Shows [text] to the user as part of the running command.
     */
    fun message(text: String)

    /**
     * Open or replace a named read-only editor tab. The block builds a
     * snapshot. Local keys and links receive a fresh command context when
     * activated and expire when the command registry is replaced.
     */
    suspend fun buffer(title: String, block: BufferScope.() -> Unit): Unit =
        throw CommandAbortException("Interactive buffers are unavailable")

    /**
     * Shows the menu [name] above the minibuffer and runs what the user
     * chooses. It returns when the menu closed and the last entry is done, and
     * Escape in a menu nothing was chosen from cancels the command. The values
     * of the options are remembered under [name]. A menu that is a command of
     * its own is easier to write with [ScriptScope.menu].
     */
    suspend fun showMenu(name: String, block: MenuScope.() -> Unit): Unit =
        throw CommandAbortException("Menus are unavailable")

    /**
     * Shows an empty output tab named [title] in the Ketacs tool window and
     * returns it to write to. The focus stays where it is. A tab with that
     * title is used again.
     */
    suspend fun output(title: String): OutputPanel =
        throw UnsupportedOperationException("This context has no output panel")

    /**
     * Runs the program [command] with its arguments and returns when it
     * ended. It starts in [directory], or else in the project. With [output]
     * the text also appears there while the program runs. Cancelling the
     * command stops the program. [git], [gradle], [adb] and [shell] are
     * shorter for the usual programs.
     *
     * @throws CommandAbortException when the program cannot start.
     */
    suspend fun runProcess(
        vararg command: String,
        directory: String? = null,
        output: OutputPanel? = null,
    ): ProcessResult = throw UnsupportedOperationException("This context cannot run programs")

    /**
     * Runs [block] while the status bar shows the progress bar [title]. Its
     * cancel button cancels the command.
     */
    suspend fun <T> progress(title: String, block: suspend () -> T): T = block()

    /**
     * Returns a fresh immutable snapshot of the current document text.
     *
     * The snapshot is a `String` captured at the moment of the call; later
     * document changes are not reflected in it. Reading large documents can
     * be expensive.
     *
     * @throws CommandAbortException when the command has no editor, the
     *   editor was disposed or the project closed, the editor shows more
     *   than one caret, or the document changed since the command started.
     */
    suspend fun documentText(): String

    /**
     * Shows [cues] in the current file, in every editor it is open in. They
     * replace the cues shown earlier under the same [id], so an empty list
     * removes them. Cues change no text and are gone when the editor closes
     * or scripts are disabled.
     *
     * @throws CommandAbortException under the same conditions as
     *   [documentText], or when an offset is outside the document.
     */
    suspend fun showCues(id: String, cues: List<EditorCue>): Unit =
        throw UnsupportedOperationException("This context cannot show cues")

    /**
     * The classes, functions and other declarations of the current file, in
     * the order of the file. The list is empty when the IDE has no structure
     * for the language. See also [symbolAtCaret].
     *
     * @throws CommandAbortException under the same conditions as [documentText].
     */
    suspend fun symbols(): List<CodeSymbol> = emptyList()

    /**
     * The comments of the current file, in the order of the file. The list is
     * empty when the IDE does not know the language. Throws like
     * [documentText].
     */
    suspend fun comments(): List<TextSpan> = emptyList()

    /**
     * The texts of the strings in the current file, without their quotes, in
     * the order of the file. Empty strings are left out. The list is empty
     * when the IDE does not know the language. Throws like [documentText].
     */
    suspend fun strings(): List<TextSpan> = emptyList()

    /**
     * Every place in the current file with the name at the caret, when it
     * means the same thing: its declaration and its uses. The same name of
     * something else is left out. The list is empty when there is no such
     * name at the caret and while the IDE is indexing. Other files are not
     * searched, so this does not replace the Rename of the IDE. Throws like
     * [documentText].
     */
    suspend fun usesAtCaret(): List<TextSpan> = emptyList()

    /**
     * Inserts [text] into the current document as one undo step.
     *
     * When a selection is active at the invocation's tracked target, the
     * selection is replaced by [text]; otherwise [text] is inserted at the
     * tracked caret. After the call the caret sits after the inserted text
     * and no selection is active.
     *
     * @throws CommandAbortException when the command has no editor, the
     *   editor was disposed or the project closed, the editor shows more
     *   than one caret, the document changed since the command started, or
     *   the document is read-only.
     */
    suspend fun insert(text: String)

    /**
     * Types [text] at every caret as if the user did, as one undo step: the
     * IDE indents new lines and adds closing brackets and quotes. Use
     * [insert] to put in exactly [text]. A completion list does not open.
     *
     * @throws CommandAbortException when any of the conditions of [insert]
     *   apply, except that several carets are fine.
     */
    suspend fun type(text: String) = insert(text)

    /**
     * Replaces the document range `[startOffset, endOffset)` with [text] as
     * one undo step. After the call the caret sits after the replaced text
     * and no selection is active.
     *
     * Offsets are UTF-16 code unit offsets into the document, the same units
     * the platform editor uses.
     *
     * @throws CommandAbortException when the bounds are invalid (`startOffset`
     *   or `endOffset` negative, `startOffset` after `endOffset`, or
     *   `endOffset` past the end of the document), when the command has no
     *   editor, the editor was disposed or the project closed, the editor
     *   shows more than one caret, the document changed since the command
     *   started, or the document is read-only.
     */
    suspend fun replaceRange(startOffset: Int, endOffset: Int, text: String)

    /**
     * Replaces the tracked primary selection with [text] as one undo step.
     * After the call the caret sits after the inserted text and no selection
     * is active.
     *
     * @throws CommandAbortException when no selection is active at the
     *   invocation's tracked target, or when any of the conditions of
     *   [insert] apply.
     */
    suspend fun replaceSelection(text: String)

    /**
     * Moves the primary caret to the UTF-16 document offset [offset], clears
     * any selection and scrolls the editor to the caret. The offset must lie
     * within the document bounds. This works in a read-only document too.
     *
     * @throws CommandAbortException when the bounds are invalid, or when any
     *   of the conditions of [documentText] apply.
     */
    suspend fun moveCaret(offset: Int)

    /**
     * Returns a fresh immutable snapshot of the logical line that contains
     * the tracked primary caret, without its line terminator. Reading large
     * documents can be expensive.
     *
     * @throws CommandAbortException when the invocation captured no caret,
     *   or when any of the conditions of [documentText] apply.
     */
    suspend fun currentLine(): String

    /**
     * The offset of the primary caret in the current document, read without
     * changing anything. Throws like [documentText] when there is no editor.
     *
     * The default throws because the interface itself has no editor to read
     * from; every host implementation overrides it.
     *
     * @throws CommandAbortException when the invocation captured no caret,
     *   or when any of the conditions of [documentText] apply.
     */
    suspend fun caretOffset(): Int = throw CommandAbortException("No editor")

    /**
     * Where the selection is now, or `null` when nothing is selected. Unlike
     * [selection] it follows what this command does: an edit ends the
     * selection. Throws like [caretOffset].
     */
    suspend fun selectionSpan(): TextSpan? = throw CommandAbortException("No editor")

    /**
     * What every caret has selected, in the order of the text. A caret
     * without a selection is left out. Unlike [selectionSpan] it also works
     * with several carets.
     */
    suspend fun selectionSpans(): List<TextSpan> = listOfNotNull(selectionSpan())

    /**
     * Selects all [spans], each with a caret of its own, so that the user can
     * type in all of them at once. An empty span gets only a caret. After
     * several spans, only [message], [selectionSpans], [previewEdit],
     * [editEachCaret] and [type] still work in this command, because the
     * other ones need one caret.
     *
     * @throws CommandAbortException without spans, when spans overlap or lie
     *   outside the document, or when there are more than the IDE allows
     *   carets.
     */
    suspend fun selectAll(spans: List<TextSpan>): Unit =
        throw UnsupportedOperationException("This context cannot select")

    /**
     * Asks how to change the text of [span], or without one of every
     * selection, and shows in the editor what the selected row would make of
     * it. The document stays as it is until Enter, which makes the change as
     * one undo step. Escape cancels the command, as in every prompt. Several
     * carets stay, each after its new text.
     *
     * ```
     * previewEdit("Change case: ") {
     *     option("UPPERCASE") { it.uppercase() }
     *     option("lowercase") { it.lowercase() }
     * }
     * ```
     *
     * Running the command again with the same answers makes the same choice
     * without a prompt or a preview.
     *
     * @return the number of places that changed, so 0 when the text was
     *   already like that.
     * @throws CommandAbortException without a [span] and a selection, when
     *   the document is read-only or when it changed while the prompt was
     *   open.
     * @throws IllegalArgumentException without options, or with a label that
     *   is used twice.
     */
    suspend fun previewEdit(
        prompt: String,
        span: TextSpan? = null,
        help: String? = null,
        block: EditOptionsScope.() -> Unit,
    ): Int = throw UnsupportedOperationException("This context cannot preview an edit")

    /**
     * Asks for a line of text and shows in the editor, while the user types,
     * the changes that [replacements] makes of it. The document stays as it
     * is until Enter, which makes them as one undo step. Escape cancels the
     * command, as in every prompt.
     *
     * ```
     * val text = documentText()
     * val tabs = Regex("\t").findAll(text).map { TextSpan(it.range.first, it.range.last + 1) }.toList()
     * previewReplace("Replace tabs with: ") { typed -> tabs.map { Replacement(it, typed) } }
     * ```
     *
     * [replacements] gets the typed text, which can be empty, and runs in the
     * background. A [CommandAbortException] or [IllegalArgumentException] it
     * throws is shown in the prompt. The replacements can be in any order but
     * must not overlap. [history] and [help] are as in [readString].
     *
     * @return the number of places that changed.
     * @throws CommandAbortException when the document is read-only or
     *   changed while the prompt was open, or when replacements overlap or
     *   lie outside the document.
     */
    suspend fun previewReplace(
        prompt: String,
        history: String? = null,
        help: String? = null,
        replacements: (typed: String) -> List<Replacement>,
    ): Int = throw UnsupportedOperationException("This context cannot preview an edit")

    /**
     * Groups the synchronous editor operations of [block] into one named
     * undo command. [block] runs against an [EditorEditScope] inside a
     * single write action; it cannot suspend and must not outlive the call.
     *
     * If [block] throws after partial edits, the edits made before the
     * failure are retained in the document and can be undone as the single
     * group: grouping is not a transaction rollback. The invocation's tracked
     * target is then left stale, so later mutations in the same command fail
     * safely instead of editing ambiguous positions.
     *
     * @throws CommandAbortException when the command has no editor or any of
     *   the conditions of [insert] apply; a failure thrown by [block] itself
     *   propagates unchanged.
     */
    suspend fun edit(label: String, block: EditorEditScope.() -> Unit)

    /**
     * Edits at every caret of the initiating editor as one undo step.
     *
     * The [block] runs once per caret, in document order, and only records
     * operations: every run sees the document as it was when this call
     * started, through its [EditorCaretScope]. Only when every run returned
     * are the recorded operations applied, from the last caret to the first
     * so earlier offsets stay valid, in one write command named
     * `Ketacs: <label>`, which makes the whole group a single undo step.
     *
     * The application is all or nothing: an exception in any run, a
     * cancellation before the apply, or a changed target (the document
     * stamp, the caret count or any caret or selection moved since the
     * invocation) applies nothing and aborts with the usual friendly
     * message. Each caret takes at most one operation; a second one aborts.
     * One caret is a valid case, so a command works the same with and
     * without multiple carets.
     *
     * @throws CommandAbortException when the command has no editor, the
     *   editor was disposed or the project closed, the invocation captured
     *   no caret, the document changed since the command started, the caret
     *   count or any caret or selection changed since the invocation, the
     *   document is read-only, or a recorded operation was rejected.
     * @throws UnsupportedOperationException when the host does not support
     *   multi-caret editing.
     */
    suspend fun editEachCaret(label: String, block: EditorCaretScope.() -> Unit) {
        throw UnsupportedOperationException("editEachCaret is not supported by this context")
    }

    /**
     * Asks the user for one line of text in the minibuffer, showing [prompt]
     * in front of the input, and suspends until the answer arrives.
     *
     * Enter on blank input returns [default] when one is given; otherwise it
     * returns the input as typed when [allowEmpty] is true, and keeps the
     * prompt open with `[Input required]` feedback when it is false.
     * [validate] runs on submission with non-blank typed text: a non-null
     * return value is the user-facing reason and keeps the prompt open with
     * `[<reason>]` feedback, while `null` accepts the text as typed.
     *
     * [completions] are advisory candidate rows, matched and ranked like
     * `readChoice` labels; Tab completes like the palette, and Enter takes
     * the selected row when the typed text matches it by the ranking rules,
     * otherwise the typed text as is, because free text that matches no row
     * is always accepted. [history] names an argument history: M-p and
     * M-n browse earlier answers given under the same key, newest first,
     * and every accepted answer is recorded under it; blank answers and
     * cancelled prompts are not recorded. Answers are kept per key, at most
     * 50 per key, and a duplicate answer moves to the front.
     *
     * F1 while the prompt is open shows [help] in the command details
     * dialog; without [help] it shows the running command's own details.
     * The prompt stays open and keeps its input either way.
     *
     * Escape or C-gcancels the command: this call throws
     * [CancellationException] and the coroutine is cancelled; the cancellation
     * must propagate (see the interface documentation).
     */
    suspend fun readString(
        prompt: String,
        default: String? = null,
        allowEmpty: Boolean = true,
        validate: ((String) -> String?)? = null,
        completions: List<String> = emptyList(),
        history: String? = null,
        help: String? = null,
    ): String

    /**
     * Asks for a file system path in the minibuffer, Emacs `read-file-name`
     * style. The input starts at [initial] or, when null, at the current
     * file's directory (else the project base path, else `~/`), the home
     * directory shown as `~/`. Rows are the directory entries completing the
     * typed name, directories first with a trailing `/`; typing `//` or `~/`
     * after a path starts over. Tab completes the unique or longest common
     * entry. Enter on a directory row descends into it and keeps the prompt
     * open; otherwise Enter returns the typed path, or the selected row when
     * the typed name is not itself a row. The answer is absolute, with `~`
     * expanded. The file need not exist.
     * Escape or C-gcancels the command (CancellationException).
     */
    suspend fun readPath(prompt: String, initial: String? = null): String =
        readString(prompt)

    /**
     * Opens the file at the absolute [path] in an editor and focuses it.
     * Returns false when no such regular file exists.
     */
    suspend fun openFile(path: String): Boolean = false

    /**
     * Asks the user to pick one of [choices] in the minibuffer and suspends
     * until the answer arrives. The choice labels form the candidate list,
     * ranked like the command palette but matched on labels only; Enter takes
     * the selected row, and free text that matches no label keeps the prompt
     * open with `[No match]` feedback. Blank input takes [default].
     *
     * The prompt definition is validated before prompting: duplicate labels,
     * an empty [choices] list, or a [default] that matches no choice value or
     * more than one throw [IllegalArgumentException].
     *
     * F1 while the prompt is open shows [help] in the command details
     * dialog; without [help] it shows the running command's own details.
     * The prompt stays open and keeps its input either way.
     *
     * Escape or C-gcancels the command: this call throws
     * [CancellationException] and the coroutine is cancelled; the cancellation
     * must propagate (see the interface documentation).
     */
    suspend fun <T> readChoice(
        prompt: String,
        choices: List<Choice<T>>,
        default: T? = null,
        help: String? = null,
    ): T

    /**
     * Like [readChoice], and calls [onSelect] with the value of the selected
     * row while the user moves through the list, so a command can show what
     * the choice would do.
     *
     * The prompt opens with the row of [default] selected, and Enter takes
     * the selected row. [onSelect] is also called for the row the prompt
     * opens on. It runs on the IDE's event dispatch thread, so it must return
     * quickly. It is not called when an earlier answer is replayed.
     *
     * The command puts back what [onSelect] changed. A cancelled prompt
     * throws, so a `finally` block does that for both endings:
     *
     * ```
     * var chosen = current
     * try {
     *     chosen = readChoice("Show: ", choices, default = current) { show(it) }
     * } finally {
     *     show(chosen)
     * }
     * ```
     */
    suspend fun <T> readChoice(
        prompt: String,
        choices: List<Choice<T>>,
        default: T? = null,
        help: String? = null,
        onSelect: (T) -> Unit,
    ): T = readChoice(prompt, choices, default, help)

    /**
     * Asks the user for a whole number in the minibuffer and suspends until
     * the answer arrives. The input must parse as an `Int` within
     * `[min, max]`: invalid or out-of-range input keeps the prompt open with
     * `[Enter a whole number]` or `[Enter a number from <min> to <max>]`
     * feedback. Blank input takes [default] when one is given.
     *
     * F1 while the prompt is open shows [help] in the command details
     * dialog; without [help] it shows the running command's own details.
     * The prompt stays open and keeps its input either way.
     *
     * Escape or C-gcancels the command: this call throws
     * [CancellationException] and the coroutine is cancelled; the cancellation
     * must propagate (see the interface documentation).
     */
    suspend fun readInt(
        prompt: String,
        default: Int? = null,
        min: Int = Int.MIN_VALUE,
        max: Int = Int.MAX_VALUE,
        help: String? = null,
    ): Int

    /**
     * Asks the user a yes-or-no question in the minibuffer as Emacs `y-or-n`:
     * the prompt text is shown with ` (y or n) ` behind it and the call
     * suspends until the answer arrives. `y` answers true, `n` answers false
     * and Enter takes [default]; any other input is ignored and keeps the
     * prompt open.
     *
     * F1 while the prompt is open shows [help] in the command details
     * dialog; without [help] it shows the running command's own details.
     * The prompt stays open and keeps its input either way.
     *
     * Escape or C-gcancels the command: this call throws
     * [CancellationException] and the coroutine is cancelled; the cancellation
     * must propagate (see the interface documentation).
     */
    suspend fun confirm(prompt: String, default: Boolean = false, help: String? = null): Boolean
}

/**
 * Immutable snapshot of the project that initiated a command invocation.
 *
 * @property name the project name shown to the user.
 * @property basePath the project base directory, or `null` when the project
 *   has none.
 */
data class ProjectInfo(val name: String, val basePath: Path?)

/**
 * Immutable snapshot of the file the initiating editor showed.
 *
 * @property name the file name shown to the user.
 * @property path the file path as a string.
 * @property languageId the identifier of the file's language, or `null`
 *   when it is unknown.
 */
data class FileInfo(val name: String, val path: String, val languageId: String?)

/**
 * The synchronous editor operations offered inside [CommandContext.edit].
 *
 * The scope is valid only while the `edit` block runs on the thread that
 * runs it: every property and function throws [IllegalStateException] once
 * the callback returned or threw, or when touched from another thread than
 * the one running the callback. Operations never suspend and run inside the
 * group's single write action; offsets and ranges are UTF-16 code unit
 * offsets into the document, the same units the platform editor uses. An
 * operation the host rejects throws [CommandAbortException].
 */
interface EditorEditScope {
    /** A fresh immutable snapshot of the current document text. */
    val documentText: String

    /** The current primary caret offset. */
    val caretOffset: Int

    /** The current primary selection as text, or `null` when none is active. */
    val selection: String?

    /**
     * Replaces the tracked selection when one is active, otherwise inserts
     * [text] at the caret.
     */
    fun insert(text: String)

    /**
     * Replaces the tracked primary selection with [text].
     *
     * @throws CommandAbortException when no selection is active.
     */
    fun replaceSelection(text: String)

    /**
     * Replaces the document range `[startOffset, endOffset)` with [text].
     *
     * @throws CommandAbortException when the bounds are invalid.
     */
    fun replaceRange(startOffset: Int, endOffset: Int, text: String)

    /**
     * Moves the primary caret to [offset] and clears the selection.
     *
     * @throws CommandAbortException when the offset lies outside the
     *   document.
     */
    fun moveCaret(offset: Int)
}

/**
 * The per-caret view offered inside a [CommandContext.editEachCaret] block.
 *
 * The block runs once per caret, in document order, and only records
 * operations: every property is a snapshot of the state when
 * [CommandContext.editEachCaret] started, and [insert] and
 * [replaceSelection] only record what the caret should do. The recorded
 * operations are applied afterwards, from the last caret to the first, in
 * one write command named `Ketacs: <label>`, a single undo step, all or
 * nothing: an exception in any run or a changed target applies nothing.
 */
interface EditorCaretScope {
    /** The document text as it was when `editEachCaret` started. */
    val documentText: String

    /** This caret's offset in that document. */
    val caretOffset: Int

    /** This caret's selection as text, or `null` when it has none. */
    val selection: String?

    /** This caret's run order, 0 based, in document order. */
    val index: Int

    /** The number of carets `editEachCaret` runs for. */
    val caretCount: Int

    /**
     * Records an insertion of [text] at this caret: it replaces the caret's
     * selection when it has one, and inserts at the caret otherwise.
     *
     * @throws CommandAbortException when the caret already recorded an
     *   operation.
     */
    fun insert(text: String)

    /**
     * Records replacing this caret's selection with [text].
     *
     * @throws CommandAbortException when this caret has no selection, or
     *   when the caret already recorded an operation.
     */
    fun replaceSelection(text: String)
}

/** Result of dispatching a native IDE action. */
sealed interface ActionDispatchResult {
    /** The action was dispatched. */ data object Dispatched : ActionDispatchResult
    /** No action is registered under this ID. */ data object Missing : ActionDispatchResult
    /** The action exists but is unavailable in this context. */ data class Unavailable(val reason: String) : ActionDispatchResult
    /** Dispatch failed. */ data class Failed(val reason: String) : ActionDispatchResult
}
