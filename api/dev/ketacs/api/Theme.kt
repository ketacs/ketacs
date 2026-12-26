package dev.ketacs.api

/**
 * A set of styles that belong together, turned on with [ScriptScope.theme].
 * Ketacs comes with the ones in [Themes]. A script makes its own like this:
 *
 * ```
 * val mine = Theme { style(minibuffer.prompt) { bold = true } }
 * theme(mine)
 * ```
 */
class Theme(val styles: ScriptScope.() -> Unit)

/** The themes that come with Ketacs. Each has colors for light and for dark IDE themes. */
object Themes {
    /** Warm orange and gold. */
    val amber = Theme {
        palette("#B45309", "#F5A623", selection = "#FDE8C4", darkSelection = "#5A3E12")
    }

    /** Calm blue and teal. */
    val ocean = Theme {
        palette("#0B7285", "#4FD1C5", selection = "#CDEFF3", darkSelection = "#134E5E")
    }

    /** Purple and pink. */
    val orchid = Theme {
        palette("#9C36B5", "#E599F7", selection = "#F3D9FA", darkSelection = "#52306B")
    }

    /** One [accent] for the prompt, the matches and the keys, over a selected row in a shade of it. */
    private fun ScriptScope.palette(accent: String, darkAccent: String, selection: String, darkSelection: String) {
        for (target in listOf(minibuffer.prompt, minibuffer.match)) {
            style(target) {
                foreground = accent
                darkForeground = darkAccent
                bold = true
            }
        }
        style(minibuffer.keys) {
            foreground = accent
            darkForeground = darkAccent
        }
        style(minibuffer.selection) {
            foreground = "#1E1F22"
            darkForeground = "#FFFFFF"
            background = selection
            darkBackground = darkSelection
        }
    }
}

/**
 * Turns on [theme], for example `theme(Themes.ocean)`. A [ScriptScope.style]
 * call after it changes a part of the theme.
 */
fun ScriptScope.theme(theme: Theme) = theme.styles(this)
