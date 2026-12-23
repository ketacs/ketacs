package dev.ketacs.api

/**
 * The bindings of one mode: like the script's own [ScriptScope.bind] and
 * [ScriptScope.unbind], active only where the mode applies.
 *
 * Implementations are provided by the host; a script must not implement or
 * subclass this interface.
 */
interface ModeScope {

    /**
     * Binds [command] to the key sequence written in [keys], for example
     * `bind("C-c t", "ide:Run")`, active only where the mode applies. The
     * sequence follows the same notation and rules as the script's own
     * [ScriptScope.bind].
     */
    fun bind(keys: String, command: String)

    /**
     * Removes the binding of the key sequence written in [keys], active only
     * where the mode applies, as in [ScriptScope.unbind].
     */
    fun unbind(keys: String)
}
