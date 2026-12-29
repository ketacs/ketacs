package dev.ketacs.api

/**
 * What an [EditorCue] looks like: one of the looks of the user's color
 * scheme, or your own colors with [of].
 */
sealed interface CueLook {
    /** Like a search result. */
    data object MATCH : CueLook

    /** Like a warning of the IDE. */
    data object WARNING : CueLook

    /** Like an error of the IDE. */
    data object ERROR : CueLook

    /** Your own look; make one with [of]. What is `null` stays as it is. */
    data class Custom(
        val foreground: String?,
        val darkForeground: String?,
        val background: String?,
        val darkBackground: String?,
        val bold: Boolean?,
    ) : CueLook {
        init {
            for (color in listOfNotNull(foreground, darkForeground, background, darkBackground)) {
                require(COLOR.matches(color)) { "'$color' is not a color such as #3574F0" }
            }
        }
    }

    companion object {
        private val COLOR = Regex("#[0-9a-fA-F]{6}")

        /**
         * A look with your own colors, written like the ones of
         * [ScriptScope.style]: `CueLook.of { background = "#FFF3B0" }`.
         */
        fun of(block: StyleScope.() -> Unit): CueLook = StyleScope().apply(block).run {
            Custom(foreground, darkForeground, background, darkBackground, bold)
        }
    }
}
