package dev.ketacs.api

/**
 * A part of the Ketacs interface whose look a script changes with
 * [ScriptScope.face]. Every face is a Kotlin object, exposed as a top-level
 * property so a script refers to it by name with completion.
 */
sealed interface Face {
    /** The name of the face in messages, spelled as in Emacs. */
    val name: String
}

/** The `minibuffer-prompt` face: the prompt in front of the text you type, such as `M-x`. */
object MinibufferPrompt : Face {
    override val name = "minibuffer-prompt"
}

/** The prompt in front of the text you type, such as `M-x`. */
val minibufferPrompt: MinibufferPrompt get() = MinibufferPrompt
