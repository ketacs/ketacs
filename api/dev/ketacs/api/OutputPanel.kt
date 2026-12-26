package dev.ketacs.api

/**
 * A tab in the Ketacs tool window for text that is too long for a message,
 * opened with [CommandContext.output]. A place written as `path:line` or
 * `path:line:column` becomes a link to that place, so the output of a
 * compiler or a search needs no work. The path is absolute or relative to
 * the project. The functions can be called from any thread.
 */
interface OutputPanel {
    /** Adds [text] at the end. */
    fun print(text: String)

    /** Adds [text] and a new line at the end. */
    fun println(text: String = "") = print(text + "\n")

    /** Adds [text] and a new line in the color of an error. */
    fun error(text: String)

    /**
     * Adds [text] as a link that opens the file [path], at the 1-based
     * [line] and [column] when given. A relative path starts at the project.
     */
    fun link(text: String, path: String, line: Int? = null, column: Int? = null)

    /** Removes everything. */
    fun clear()
}
