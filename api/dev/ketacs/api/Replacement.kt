package dev.ketacs.api

/**
 * New [text] for the piece [span] of the document, see
 * [CommandContext.previewReplace]. An empty span inserts the text, and an
 * empty text removes the piece.
 */
data class Replacement(val span: TextSpan, val text: String)

/** Lists what the user can choose from in [CommandContext.previewEdit]. */
class EditOptionsScope {
    data class Option(val label: String, val description: String, val transform: (String) -> String)

    private val added = mutableListOf<Option>()
    val options: List<Option> get() = added.toList()

    /**
     * Adds the choice [label]. The [transform] gets the old text and returns
     * the new one. It also runs for the preview, in the background, so it
     * must do nothing else than that.
     */
    fun option(label: String, description: String = "", transform: (String) -> String) {
        added += Option(label, description, transform)
    }
}
