package dev.ketacs.api

/** What every hook body can do: show a message in the echo area and run IDE actions. Hooks cannot prompt. */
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
}

/** The context of a burst of file changes in one project. */
interface FilesChangedHookContext : HookContext {
    /** The names of the changed files, for example `build.gradle.kts`. */
    val fileNames: Set<String>
    /** The paths of the changed files as the IDE reports them. */
    val filePaths: Set<String>
}
