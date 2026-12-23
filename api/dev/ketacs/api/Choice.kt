package dev.ketacs.api

/**
 * One choice of a [CommandContext.readChoice] prompt.
 *
 * @property label the text shown as the candidate row of the prompt; the
 *   labels of one prompt must be unique.
 * @property value the value the prompt returns when this choice is selected.
 * @property description short explanation shown with the candidate row; may
 *   be empty.
 */
data class Choice<T>(val label: String, val value: T, val description: String = "")
