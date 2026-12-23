command("insert-heading", description = "Insert a comment heading") {
    val heading = readString("Heading: ", allowEmpty = false)
    insert("// --- $heading ---\n")
}
