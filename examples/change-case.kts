// Change the case of the selected text. The editor shows what the selected row
// would make of it. Enter keeps that and Escape leaves the text alone.
command("change-case", description = "Change the case of the selection, with a preview") {
    if (selectionSpan() == null) {
        message("Nothing is selected")
        return@command
    }
    previewEdit("Change case: ") {
        option("UPPERCASE") { it.uppercase() }
        option("lowercase") { it.lowercase() }
        option("Capitalized Words") { text ->
            Regex("\\p{L}+").replace(text.lowercase()) { word -> word.value.replaceFirstChar { it.uppercase() } }
        }
        option("snake_case", "someName and some-name become some_name") { text ->
            text.replace(Regex("(?<=[a-z0-9])(?=[A-Z])"), "_").replace(Regex("[ -]+"), "_").lowercase()
        }
        option("camelCase", "some_name and some-name become someName") { text ->
            Regex("[ _-]+(\\p{L})").replace(text) { it.groupValues[1].uppercase() }.replaceFirstChar { it.lowercase() }
        }
    }
}
