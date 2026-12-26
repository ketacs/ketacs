package dev.ketacs.api

/**
 * The look of one part of the interface, set inside [ScriptScope.style]. What
 * a script leaves unset keeps the look of the IDE theme.
 */
class StyleScope {
    /** The text color as `#RRGGBB`, for example `"#3574F0"`. Dark themes use it too, unless [darkForeground] is set. */
    var foreground: String? = null

    /** The text color in dark themes, as `#RRGGBB`. */
    var darkForeground: String? = null

    /** Whether the text is bold. */
    var bold: Boolean? = null
}
