// Navigation: moving and scrolling in the editor.

// Move to the start of the file, like Emacs beginning-of-buffer.
alias("beginning-of-buffer", "ide:EditorTextStart",
    description = "Move the caret to the start of the file")

// Move to the end of the file, like Emacs end-of-buffer.
alias("end-of-buffer", "ide:EditorTextEnd", description = "Move the caret to the end of the file")

// Scroll so the caret line is centered, like Emacs recenter.
alias("recenter", "ide:EditorScrollToCenter",
    description = "Scroll until the current line is centered in the editor")

// Select the whole file, like Emacs mark-whole-buffer.
alias("mark-whole-buffer", "ide:\$SelectAll", description = "Select all text in the current file")

// Move to the first non blank character of the line, like Emacs back-to-indentation.
alias("back-to-indentation", "ide:EditorLineStart",
    description = "Move to the first nonblank character on the current line")

// Go to a line number, like Emacs goto-line. The prompt is 1 based, like
// Emacs.
command("goto-line", description = "Jump to the start of a numbered line") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val caret = caretOffset()
    val text = documentText()
    val lineCount = text.split('\n').size
    val currentLine = text.substring(0, caret).count { it == '\n' } + 1
    val line = readInt("Goto line: ", default = currentLine, min = 1, max = lineCount)
    var offset = 0
    for (index in 1 until line) {
        offset = text.indexOf('\n', offset) + 1
    }
    moveCaret(offset)
}

// Go to a character position, like Emacs goto-char. The prompt is 1 based,
// like Emacs.
command("goto-char",
    description = "Jump to a character position counted from the start of the file") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val caret = caretOffset()
    val text = documentText()
    val position = readInt("Goto char: ", default = caret + 1, min = 1, max = text.length + 1)
    moveCaret(position - 1)
}
