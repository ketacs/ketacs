// Show a sample of the color in front of every color code such as #3574F0, in
// every file you open and while you type. A click on a sample copies its code.
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

val colorCode = Regex("#[0-9A-Fa-f]{6}\\b")

fun colorSamples(text: String): List<EditorMark> = colorCode.findAll(text).take(1_000).map { code ->
    EditorMark.Inline(
        code.range.first,
        "■ ",
        MarkLook.of { foreground = code.value },
        command = "copy-color",
        argument = code.value,
    )
}.toList()

onFileOpened("color-samples") { showMarks("color-samples", colorSamples(documentText())) }
onTextChanged("color-samples") { showMarks("color-samples", colorSamples(documentText())) }

command("copy-color", description = "Copy a color code") {
    val color = argument ?: readString("Color: ", default = "#3574F0")
    Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(color), null)
    message("Copied $color")
}
