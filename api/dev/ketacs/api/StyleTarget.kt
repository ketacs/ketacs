package dev.ketacs.api

/**
 * A part of the Ketacs interface whose look a script changes with
 * [ScriptScope.style]. The targets are grouped by the part of the interface
 * they belong to, such as [minibuffer], so completion after the dot lists them.
 */
sealed interface StyleTarget {
    /** The name of the target in messages, spelled as in a script. */
    val name: String
}

/** The `minibuffer.prompt` target: the prompt in front of the text you type, such as `M-x`. */
object MinibufferPrompt : StyleTarget {
    override val name = "minibuffer.prompt"
}

/** The `minibuffer.candidates` target: the names in the list above the line. */
object MinibufferCandidates : StyleTarget {
    override val name = "minibuffer.candidates"
}

/** The `minibuffer.selection` target: the selected row of the list. */
object MinibufferSelection : StyleTarget {
    override val name = "minibuffer.selection"
}

/** The `minibuffer.match` target: the characters of a name that match what you typed. */
object MinibufferMatch : StyleTarget {
    override val name = "minibuffer.match"
}

/** The `minibuffer.details` target: the source and the description behind a name. */
object MinibufferDetails : StyleTarget {
    override val name = "minibuffer.details"
}

/** The `minibuffer.keys` target: the keys of a command, at the right edge of the list. */
object MinibufferKeys : StyleTarget {
    override val name = "minibuffer.keys"
}

/** The parts of the minibuffer that [ScriptScope.style] can change. */
object MinibufferStyles {
    /** The prompt in front of the text you type, such as `M-x`. */
    val prompt: MinibufferPrompt get() = MinibufferPrompt

    /** The names in the list above the line; the background is that of the whole list. */
    val candidates: MinibufferCandidates get() = MinibufferCandidates

    /** The selected row of the list. */
    val selection: MinibufferSelection get() = MinibufferSelection

    /** The characters of a name that match what you typed. */
    val match: MinibufferMatch get() = MinibufferMatch

    /** The source and the description behind a name. */
    val details: MinibufferDetails get() = MinibufferDetails

    /** The keys of a command, at the right edge of the list. */
    val keys: MinibufferKeys get() = MinibufferKeys
}

/** The parts of the minibuffer to style, for example `style(minibuffer.prompt) { bold = true }`. */
val minibuffer: MinibufferStyles get() = MinibufferStyles
