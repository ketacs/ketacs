package dev.ketacs.api

/** What every hook body can do: show a message in the echo area, run IDE actions and run programs. Hooks cannot prompt. */
interface HookContext {
    /** The project the event belongs to. */
    val projectName: String
    fun message(text: String)

    /**
     * Dispatches the native IDE action [actionId], for example
     * `SaveAll`, against the window of the event's project. The action
     * sees the project but no editor or file, so an action that needs one is
     * unavailable. The result tells whether the action was dispatched; a
     * background action may still be running then.
     */
    suspend fun executeAction(actionId: String): ActionDispatchResult = ActionDispatchResult.Missing

    /**
     * Runs the program [command] with its arguments in the project and
     * returns when it ended, like [CommandContext.runProcess].
     */
    suspend fun runProcess(vararg command: String): ProcessResult =
        throw UnsupportedOperationException("This context cannot run programs")
}

/** The context of a project event. */
interface ProjectHookContext : HookContext {
    /** The project's base directory, or null when it has none. */
    val projectPath: String?
}

/** The context of a file event. */
interface FileHookContext : HookContext {
    /** The file name, for example `Hello.kt`. */
    val fileName: String
    /** The file's path as the IDE reports it. */
    val filePath: String

    /** The text of the file as the editor has it now, or an empty text when the file is gone or is not text. */
    suspend fun documentText(): String = ""

    /**
     * Shows [marks] in the editors of the file, like
     * [CommandContext.showMarks]. A mark outside the text is left out,
     * because the user can type while the hook runs. In an
     * [ScriptScope.onTextChanged] hook nothing changes when the user typed
     * since the hook started, because it runs again for the new text.
     */
    suspend fun showMarks(id: String, marks: List<EditorMark>) {}
}

/** The context of a burst of file changes in one project. */
interface FilesChangedHookContext : HookContext {
    /** The names of the changed files, for example `build.gradle.kts`. */
    val fileNames: Set<String>
    /** The paths of the changed files as the IDE reports them. */
    val filePaths: Set<String>
}

/** The context of a build that ended. */
interface BuildHookContext : HookContext {
    /** Whether the build ended without errors and was not stopped. */
    val succeeded: Boolean
}

/** The context of a run configuration that ended: a program, a test run or a Gradle task. */
interface RunHookContext : HookContext {
    /** The name of the run configuration, for example `MainKt` or `Tests in core`. */
    val runName: String
    /** The exit code of its process. A test run with failed tests does not end with 0. */
    val exitCode: Int
    /** Whether [exitCode] is 0. */
    val succeeded: Boolean get() = exitCode == 0
}

/** The context of a switch to another git branch. */
interface BranchHookContext : HookContext {
    /** The branch that is checked out now, or null when a commit is checked out without a branch. */
    val branch: String?
    /** The branch before the switch, or null when there was none. */
    val previousBranch: String?
}
