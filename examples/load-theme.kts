// Choose the IDE theme, like Emacs load-theme. The IDE changes while you move
// through the list: Enter keeps what you see, C-g puts your theme back.
// This uses classes of the IDE, so a new IDE version can break it. It changes
// the IDE's theme, not the colors of Ketacs: those are theme(Themes.ocean).
import com.intellij.ide.actions.QuickChangeLookAndFeel
import com.intellij.ide.ui.LafManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.colors.EditorColorsManager
import javax.swing.Timer

command("load-theme", description = "Choose the IDE theme, with a live preview") {
    val manager = LafManager.getInstance()
    val themes = manager.installedThemes.toList()
    val original = manager.currentUIThemeLookAndFeel
    // A theme brings an editor color scheme, which need not be the one you use.
    val originalScheme = EditorColorsManager.getInstance().globalScheme
    val syncedWithSystem = manager.autodetect

    fun show(id: String) {
        val theme = themes.firstOrNull { it.id == id } ?: return
        if (id != manager.currentUIThemeLookAndFeel?.id) {
            QuickChangeLookAndFeel.switchLafAndUpdateUI(manager, theme, false)
        }
    }

    // Changing the theme takes a moment, so wait until the selection rests.
    var wanted = original?.id.orEmpty()
    val preview = Timer(150) { show(wanted) }.apply { isRepeats = false }

    val shared = themes.groupingBy { it.name }.eachCount()
    val choices = themes.map {
        val label = if (shared[it.name] == 1) it.name else "${it.name} (${it.id})"
        Choice(label, it.id, if (it.isDark) "dark" else "light")
    }
    var chosen: String? = null
    try {
        chosen = readChoice("Load theme: ", choices, default = original?.id?.takeIf { id -> themes.any { it.id == id } }) {
            wanted = it
            preview.restart()
        }
        if (chosen != original?.id && syncedWithSystem) {
            message("Sync with OS is off now, so the theme stays")
        }
    } finally {
        ApplicationManager.getApplication().invokeLater {
            preview.stop()
            val answer = chosen
            if (answer == null || answer == original?.id) {
                original?.let { show(it.id) }
                EditorColorsManager.getInstance().setGlobalScheme(originalScheme)
            } else {
                manager.autodetect = false
                show(answer)
            }
        }
    }
}
