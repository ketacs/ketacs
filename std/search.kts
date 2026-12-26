// Search: interactive search and replace commands.

// List the lines that contain a text and jump to the picked one, like Emacs
// occur. The editor shows the match of the selected line. The text is a literal
// string, not a regex, and case only matters when it has a capital.
command("occur", description = "List the lines that contain a text and jump to one") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val wanted = readString("List lines matching: ", history = "occur")
    if (wanted.isEmpty()) {
        message("Nothing to search for")
        return@command
    }
    val ignoreCase = wanted.none { it.isUpperCase() }
    val matches = mutableListOf<Choice<Int>>()
    var lineStart = 0
    documentText().split('\n').forEachIndexed { index, line ->
        val column = line.indexOf(wanted, ignoreCase = ignoreCase)
        if (column >= 0) {
            val start = lineStart + column
            matches += Choice(
                "${index + 1}: ${line.trim().take(200)}",
                start,
                preview = TextSpan(start, start + wanted.length),
            )
        }
        lineStart += line.length + 1
    }
    if (matches.isEmpty()) {
        message("No line contains $wanted")
        return@command
    }
    val lines = if (matches.size == 1) "1 line" else "${matches.size} lines"
    moveCaret(readChoice("$lines with $wanted: ", matches))
}

// Replace text match by match, asking each time, like Emacs query-replace.
// The match is searched case sensitively and forward from the caret only,
// with no wrap around the end of the document; both prompts are literal
// strings, not regexes.
command("query-replace", description = "Replace text match by match, asking each time") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    // An edit that does nothing refuses a read-only file before any question.
    edit("query-replace") {}
    // Spaces are text to search for too, so only the empty answer is refused.
    val from = readString("Query replace: ", history = "query-replace-from")
    if (from.isEmpty()) {
        message("Nothing to replace")
        return@command
    }
    val to = readString("Query replace $from with: ", history = "query-replace-to")
    val choices = listOf(
        Choice("y", "y", "Replace this match"),
        Choice("n", "n", "Skip this match"),
        Choice("!", "!", "Replace every remaining match"),
        Choice(".", ".", "Replace this match and stop"),
        Choice("q", "q", "Stop query-replace"),
    )
    var pos = caretOffset()
    var replaced = 0
    var replaceAll = false
    while (true) {
        val text = documentText()
        val i = text.indexOf(from, pos)
        if (i < 0) break
        var answer = ""
        if (!replaceAll) {
            moveCaret(i)
            // Every answer is about this match, so it stays highlighted.
            val match = TextSpan(i, i + from.length)
            val shown = choices.map { it.copy(preview = match) }
            answer = readChoice("Replace? (y, n, !, ., q)", shown)
            when (answer) {
                "n" -> {
                    pos = i + from.length
                    continue
                }
                "!" -> replaceAll = true
                "q" -> break
            }
        }
        edit("query-replace") { replaceRange(i, i + from.length, to) }
        replaced++
        pos = i + to.length
        if (answer == ".") break
    }
    message("Replaced $replaced occurrence" + if (replaced == 1) "" else "s")
}
