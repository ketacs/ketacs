command("insert-marker", description = "Insert a marker picked from a list") {
    val marker = readChoice("Marker: ", listOf(
        Choice("TODO", "// TODO: ", "Work to be done"),
        Choice("FIXME", "// FIXME: ", "Known problem"),
        Choice("NOTE", "// NOTE: ", "Explanation"),
    ))
    insert(marker)
}
