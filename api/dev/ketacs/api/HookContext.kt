package dev.ketacs.api

/** What every hook body can do: show a message in the echo area. Hooks cannot prompt. */
interface HookContext {
    /** The project the event belongs to. */
    val projectName: String
    fun message(text: String)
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
