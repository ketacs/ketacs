package dev.ketacs.api

/**
 * One choice of a [CommandContext.readChoice] prompt.
 *
 * @property label the text shown as the candidate row of the prompt; the
 *   labels of one prompt must be unique.
 * @property value the value the prompt returns when this choice is selected.
 * @property description short explanation shown with the candidate row; may
 *   be empty.
 * @property preview the text in the current editor this choice is about.
 *   While the choice is the selected row, the editor scrolls to it and
 *   highlights it. The caret stays where it is, and a cancelled prompt
 *   scrolls the editor back.
 * @property previews like [preview], for a choice about several places. They
 *   are all highlighted, and the editor only scrolls when none of them is
 *   visible.
 */
data class Choice<T>(
    val label: String,
    val value: T,
    val description: String = "",
    val preview: TextSpan? = null,
    val previews: List<TextSpan> = emptyList(),
)
