package dev.ketacs.api

/**
 * Something a script shows in an editor without changing the text. See
 * [CommandContext.showMarks] and [FileHookContext.showMarks]. The offsets
 * are UTF-16 offsets in the document, and a mark moves along with the text
 * around it.
 */
sealed interface EditorMark {

    /** Colors the text of [span]. The [tooltip] shows at its stripe next to the scrollbar. */
    data class Highlight(
        val span: TextSpan,
        val tooltip: String? = null,
        val look: MarkLook = MarkLook.MATCH,
    ) : EditorMark

    /** Shows [text] in gray after the end of the line that [offset] is in. */
    data class LineHint(val offset: Int, val text: String) : EditorMark

    /**
     * Shows an icon in the gutter of the line that [offset] is in. A click
     * runs the command named [command], when there is one.
     */
    data class Gutter(val offset: Int, val tooltip: String, val command: String? = null) : EditorMark
}

/** What an [EditorMark.Highlight] looks like. The colors are those of the user's color scheme. */
enum class MarkLook {
    /** Like a search result. */
    MATCH,

    /** Like a warning of the IDE. */
    WARNING,

    /** Like an error of the IDE. */
    ERROR,
}
