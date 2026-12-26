package dev.ketacs.api

/**
 * How the minibuffer behaves, set inside [ScriptScope.minibuffer]. What a
 * script leaves unset keeps its default. How the minibuffer looks is set with
 * [ScriptScope.style].
 */
class MinibufferScope {
    /**
     * Whether the line above the status bar is hidden while the minibuffer is
     * not in use. Prompts and messages still appear there. The default is
     * `false`.
     */
    var autoHide: Boolean? = null
}
