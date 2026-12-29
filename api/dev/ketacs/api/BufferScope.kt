package dev.ketacs.api

/**
 * Builds one read-only tab. The builder runs in the opening command. Each
 * action runs later as a new command with the buffer as its current editor.
 * Keys q, Escape and C-g leave the buffer. Enter follows a link.
 */
class BufferScope {
    data class Shortcut(val key: String, val label: String, val action: suspend CommandContext.() -> Unit)
    data class Row(val text: String, val action: (suspend CommandContext.() -> Unit)?)

    private val shortcuts = mutableListOf<Shortcut>()
    private val lines = mutableListOf<Row>()
    val keys: List<Shortcut> get() = shortcuts.toList()
    val rows: List<Row> get() = lines.toList()

    fun header(block: Header.() -> Unit) = Header().block()
    fun content(block: Content.() -> Unit) = Content().block()

    inner class Header {
        /** One lower-case letter or digit. The label is clickable too. */
        fun key(key: String, label: String, action: suspend CommandContext.() -> Unit) {
            require(key.length == 1 && (key[0] in 'a'..'z' || key[0] in '0'..'9') && key != "q") {
                "Use one lower-case letter or digit other than q"
            }
            require(shortcuts.none { it.key == key }) { "Duplicate buffer key: $key" }
            require(label.isNotBlank() && label.lines().size == 1) { "Expected a single-line key label" }
            shortcuts += Shortcut(key, label, action)
        }
    }

    inner class Content {
        /** Append text, preserving line breaks. */
        fun line(text: String = "") {
            text.lines().forEach { lines += Row(it, null) }
        }

        /** Append one clickable line, also reachable with Enter. */
        fun link(text: String, action: suspend CommandContext.() -> Unit) {
            require(text.isNotBlank() && text.lines().size == 1) { "Expected a single-line link" }
            lines += Row(text, action)
        }
    }
}
