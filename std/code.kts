// Code: navigating, refactoring and formatting the file.

// Jump to the definition at point, like Emacs goto-definition.
alias("goto-definition", "ide:GotoDeclaration", description = "Jump to the definition at point")

// Find the usages of the symbol at point, like Emacs find-references.
alias("find-references", "ide:FindUsages", description = "Find the usages of the symbol at point")

// Rename the symbol at point everywhere, like Emacs rename-symbol.
alias("rename-symbol", "ide:RenameElement", description = "Rename the symbol at point everywhere")

// Reformat the current file, like Emacs format-buffer.
alias("format-buffer", "ide:ReformatCode", description = "Reformat the current file")

// Comment or uncomment the current line or selection, like Emacs comment-dwim.
alias("comment-dwim", "ide:CommentByLineComment", description = "Comment or uncomment the line")

// Select all function names, strings, comments or uses of a name in this file,
// or in the selection, each with a caret of its own. The editor shows what the
// selected row is about. Then type, or run a command that changes selections.
command("select-code", description = "Select all code of one kind, to change it at once") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val text = documentText()
    val part = selectionSpan() ?: TextSpan(0, text.length)
    val found = linkedMapOf<String, List<TextSpan>>()
    fun add(label: String, spans: List<TextSpan>) {
        val inPart = spans.filter { it.start >= part.start && it.end <= part.end }
        if (inPart.isNotEmpty()) found[label] = inPart
    }
    val uses = usesAtCaret()
    uses.firstOrNull()?.let { add("Uses of ${text.substring(it.start, it.end)}", uses) }
    val named = symbols().filter { text.startsWith(it.name, it.nameOffset) }
    for ((kind, symbols) in named.groupBy { it.kind }) {
        val names = symbols.map { TextSpan(it.nameOffset, it.nameOffset + it.name.length) }
        add("${kind.replaceFirstChar { it.uppercase() }} names", names)
    }
    add("Strings", strings())
    val comments = comments()
    add("Comments", comments)
    add("Comments with TODO", comments.filter { "TODO" in text.substring(it.start, it.end) })
    if (found.isEmpty()) {
        message("There is no code to select here")
        return@command
    }
    val rows = found.map { (label, spans) ->
        val places = if (spans.size == 1) "1 place" else "${spans.size} places"
        Choice(label, label, places, previews = spans)
    }
    selectAll(found.getValue(readChoice("Select: ", rows)))
}
