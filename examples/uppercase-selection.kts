command("uppercase-selection", description = "Uppercase the selected text") {
    val selected = selection
    if (selected == null) {
        message("Nothing is selected")
    } else {
        edit("Uppercase selection") {
            replaceSelection(selected.uppercase())
        }
    }
}
