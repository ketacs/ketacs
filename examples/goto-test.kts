command("goto-test", description = "Switch between a file and its test") {
    val current = file
    if (current == null) {
        message("No file")
        return@command
    }
    val name = current.name.substringBeforeLast('.')
    val extension = current.name.substringAfterLast('.')
    // Store.kt has StoreTest.kt as its test, and the other way around.
    val other = if (name.endsWith("Test")) name.removeSuffix("Test") else name + "Test"
    val wanted = "$other.$extension"

    val root = git("rev-parse", "--show-toplevel")
    val files = git(
        "-c", "core.quotepath=off", "ls-files",
        "--cached", "--others", "--exclude-standard", "--full-name", ":/",
    ).lines().filter { it.substringAfterLast('/') == wanted }.distinct()

    val path = when (files.size) {
        0 -> null
        1 -> files.single()
        else -> readChoice("Open: ", files.map { Choice(it, it) })
    }
    if (path == null || !openFile("$root/$path")) message("There is no $wanted")
}
