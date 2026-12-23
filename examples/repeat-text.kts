command("repeat-text", description = "Insert text several times") {
    val text = readString("Text: ", allowEmpty = false)
    val count = readInt("Repeat count: ", default = 3, min = 1, max = 100)
    insert(text.repeat(count))
}
