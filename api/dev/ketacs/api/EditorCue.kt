package dev.ketacs.api

/**
 * Something a script shows in an editor without changing the text. See
 * [CommandContext.showCues] and [FileHookContext.showCues]. The offsets
 * are UTF-16 offsets in the document, and a cue moves along with the text
 * around it.
 *
 * A cue with a `command` can be clicked. The click runs the command with
 * that name in the editor of the cue, and the `argument` of the cue is its
 * [CommandContext.argument].
 */
sealed interface EditorCue {

    /** Colors the text of [span]. The [tooltip] shows at its stripe next to the scrollbar. */
    data class Highlight(
        val span: TextSpan,
        val tooltip: String? = null,
        val look: CueLook = CueLook.MATCH,
    ) : EditorCue

    /** Shows [text] after the end of the line that [offset] is in, in gray when it has no [look]. */
    data class LineHint(
        val offset: Int,
        val text: String,
        val look: CueLook? = null,
        val command: String? = null,
        val argument: String? = null,
    ) : EditorCue

    /** Shows [text] inside the line, in front of the character at [offset], in gray when it has no [look]. */
    data class Inline(
        val offset: Int,
        val text: String,
        val look: CueLook? = null,
        val command: String? = null,
        val argument: String? = null,
    ) : EditorCue

    /**
     * Shows [text] on a line of its own above the line that [offset] is in,
     * indented like that line, in gray when it has no [look].
     */
    data class LineAbove(
        val offset: Int,
        val text: String,
        val look: CueLook? = null,
        val command: String? = null,
        val argument: String? = null,
    ) : EditorCue

    /** Shows an icon in the gutter of the line that [offset] is in. */
    data class Gutter(
        val offset: Int,
        val tooltip: String,
        val command: String? = null,
        val argument: String? = null,
    ) : EditorCue
}
