// Search: interactive search and replace commands.

// List the lines that contain a text and jump to the picked one, like Emacs
// occur. The editor shows the match of the selected line. The text is a literal
// string, not a regex, and case only matters when it has a capital.
command("occur", description = "List lines in this file that contain the text you enter") {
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

// Pick a class, function or other declaration of this file, like Emacs imenu.
// The editor shows the selected one before the caret goes there.
command("goto-symbol",
    description = "Jump to a class, function or other declaration in the current file") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val text = documentText()
    val rows = symbols().map { symbol ->
        val line = text.take(symbol.nameOffset).count { it == '\n' } + 1
        val nameEnd = minOf(text.length, symbol.nameOffset + symbol.name.length)
        val shown = TextSpan(symbol.nameOffset, nameEnd)
        Choice("$line: ${symbol.name}", symbol.nameOffset, symbol.kind, preview = shown)
    }.distinctBy { it.label }
    if (rows.isEmpty()) {
        message("The IDE finds no declarations in this file")
        return@command
    }
    moveCaret(readChoice("Go to: ", rows))
}

alias("imenu", "goto-symbol", description = "Emacs alias for goto-symbol")

// Color every match of a regular expression in this file until
// highlight-remove, like Emacs highlight-regexp. A new one replaces the old.
command("highlight-add", description = "Highlight matches of a regular expression in this file") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val pattern = readString(
        "Highlight regexp: ",
        validate = { input ->
            if (runCatching { Regex(input) }.isSuccess) null else "Not a regular expression"
        },
        history = "highlight",
    )
    val matches = Regex(pattern, RegexOption.MULTILINE).findAll(documentText())
        .filter { it.value.isNotEmpty() }
        .take(10_000)
        .map { TextSpan(it.range.first, it.range.last + 1) }
        .map { EditorCue.Highlight(it, tooltip = "Matches $pattern") }
        .toList()
    showCues("highlight", matches)
    message(if (matches.size == 1) "1 match" else "${matches.size} matches")
}

// Remove the colors of highlight-add, like Emacs unhighlight-regexp.
command("highlight-remove", description = "Clear the highlights added by highlight-add") {
    if (hasEditor) showCues("highlight", emptyList()) else message("No editor")
}

// Replace every match of a regular expression in the selection, or from the
// caret to the end of the file, like Emacs replace-regexp. The editor shows
// every change while you type the new text, in which $1 is the first group.
command("replace-regex", description = "Preview and replace all matches of a regular expression") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val pattern = readString(
        "Replace regex: ",
        validate = { input ->
            if (runCatching { Regex(input) }.isSuccess) null else "Not a regular expression"
        },
        history = "replace-regex-from",
    )
    val text = documentText()
    val part = selectionSpan() ?: TextSpan(caretOffset(), text.length)
    // The matcher looks at the text around the part too, so that ^ only matches
    // at the start of a line.
    fun matcher() = Regex(pattern, RegexOption.MULTILINE).toPattern().matcher(text)
        .region(part.start, part.end)
        .useAnchoringBounds(false)
        .useTransparentBounds(true)
    if (!matcher().find()) {
        message("No match for $pattern")
        return@command
    }
    val prompt = "Replace $pattern with: "
    val changes = previewReplace(prompt, history = "replace-regex-to") { typed ->
        val matches = matcher()
        val found = mutableListOf<Replacement>()
        var copied = 0
        while (matches.find()) {
            // Java writes the text since the previous match first, and then the new text.
            val written = StringBuilder()
            matches.appendReplacement(written, typed)
            val new = written.substring(matches.start() - copied)
            found += Replacement(TextSpan(matches.start(), matches.end()), new)
            copied = matches.end()
        }
        found
    }
    message(if (changes == 1) "1 change" else "$changes changes")
}

// Replace every match of a text in the selection, or from the caret to the end
// of the file, without asking, like Emacs replace-string. The match is case
// sensitive and both prompts are literal. The editor shows every change while
// you type the new text.
command("replace-string", description = "Preview and replace all occurrences of literal text") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    // An edit that does nothing refuses a read-only file before any question.
    edit("replace-string") {}
    val from = readString("Replace string: ", history = "replace-string-from")
    if (from.isEmpty()) {
        message("Nothing to replace")
        return@command
    }
    val text = documentText()
    val part = selectionSpan() ?: TextSpan(caretOffset(), text.length)
    fun next(start: Int) = text.indexOf(from, start)
    val matches = generateSequence(next(part.start)) { next(it + from.length) }
        .takeWhile { it >= 0 && it + from.length <= part.end }
        .map { TextSpan(it, it + from.length) }
        .toList()
    if (matches.isEmpty()) {
        message("No match for $from")
        return@command
    }
    val changes = previewReplace("Replace $from with: ", history = "replace-string-to") { typed ->
        matches.map { Replacement(it, typed) }
    }
    message(if (changes == 1) "1 change" else "$changes changes")
}

// Replace text match by match, asking each time, like Emacs query-replace.
// The match is searched case sensitively and forward from the caret only,
// with no wrap around the end of the document; both prompts are literal
// strings, not regexes.
command("replace-ask", description = "Choose which occurrences of literal text to replace") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    // An edit that does nothing refuses a read-only file before any question.
    edit("replace-ask") {}
    // Spaces are text to search for too, so only the empty answer is refused.
    val from = readString("Replace: ", history = "replace-ask-from")
    if (from.isEmpty()) {
        message("Nothing to replace")
        return@command
    }
    val to = readString("Replace $from with: ", history = "replace-ask-to")
    val choices = listOf(
        Choice("y", "y", "Replace this match"),
        Choice("n", "n", "Skip this match"),
        Choice("!", "!", "Replace every remaining match"),
        Choice(".", ".", "Replace this match and stop"),
        Choice("q", "q", "Stop replacing"),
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
        edit("replace-ask") { replaceRange(i, i + from.length, to) }
        replaced++
        pos = i + to.length
        if (answer == ".") break
    }
    message("Replaced $replaced occurrence" + if (replaced == 1) "" else "s")
}
