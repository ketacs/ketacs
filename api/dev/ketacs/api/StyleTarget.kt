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

/** The parts of the minibuffer that [ScriptScope.style] can change. */
object MinibufferStyles {
    /** The prompt in front of the text you type, such as `M-x`. */
    val prompt: MinibufferPrompt get() = MinibufferPrompt
}

/** The parts of the minibuffer to style, for example `style(minibuffer.prompt) { bold = true }`. */
val minibuffer: MinibufferStyles get() = MinibufferStyles
