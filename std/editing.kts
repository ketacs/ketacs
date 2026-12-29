// Editing: line commands and word commands.

// Undo the last change, like Emacs undo.
alias("undo", "ide:\$Undo", description = "Undo the most recent change")

// Join the next line onto this one, like Emacs join-line.
alias("join-line", "ide:EditorJoinLines",
    description = "Join the next line to the end of the current line")

// Duplicate the current line or selection, like Emacs duplicate-line.
alias("duplicate-line", "ide:EditorDuplicate",
    description = "Duplicate the selected text or, with no selection, the current line")

// Cut the current line to the clipboard, like Emacs kill-whole-line.
command("kill-whole-line",
    description = "Cut the whole line, including the text before the caret, to the clipboard") {
    execute("ide:EditorSelectLine")
    execute("ide:\$Cut")
}

// Cut from the caret to the end of the line, like Emacs kill-line.
alias("kill-line", "ide:EditorCutLineEnd",
    description = "Cut from the caret to the end of the line")

// Cut from the caret to the end of the word, like Emacs kill-word.
alias("kill-word", "ide:EditorKillToWordEnd",
    description = "Cut from the caret to the end of the word")

// Cut from the caret back to the start of the word, like Emacs backward-kill-word.
alias("backward-kill-word", "ide:EditorKillToWordStart",
    description = "Cut backward from the caret to the start of the word")

// Complete the word from the words in the open files, like Emacs dabbrev-expand.
// Every further call tries the next word.
alias("dabbrev-expand", "ide:HippieCompletion",
    description = "Complete the word at the caret using words from open files")

// Swap the current line with the line above, like Emacs transpose-lines.
alias("transpose-lines", "ide:MoveLineUp",
    description = "Swap the current line with the line above it")

// Uppercase the word at or after the caret, like Emacs upcase-word.
command("upcase-word",
    description = "Convert the rest of the current word or the next word to uppercase") {
    edit("upcase-word") {
        val text = documentText
        val caret = caretOffset
        val start = if (caret < text.length && text[caret].isLetterOrDigit()) {
            caret
        } else {
            (caret until text.length).firstOrNull { text[it].isLetterOrDigit() }
        }
        if (start == null) return@edit
        var end = start
        while (end < text.length && text[end].isLetterOrDigit()) end++
        val word = text.substring(start, end).uppercase()
        replaceRange(start, end, word)
        moveCaret(start + word.length)
    }
}

// Lowercase the word at or after the caret, like Emacs downcase-word.
command("downcase-word",
    description = "Convert the rest of the current word or the next word to lowercase") {
    edit("downcase-word") {
        val text = documentText
        val caret = caretOffset
        val start = if (caret < text.length && text[caret].isLetterOrDigit()) {
            caret
        } else {
            (caret until text.length).firstOrNull { text[it].isLetterOrDigit() }
        }
        if (start == null) return@edit
        var end = start
        while (end < text.length && text[end].isLetterOrDigit()) end++
        val word = text.substring(start, end).lowercase()
        replaceRange(start, end, word)
        moveCaret(start + word.length)
    }
}

// Capitalize the word at or after the caret, like Emacs capitalize-word.
command("capitalize-word", description = "Capitalize the next word or the part after the caret") {
    edit("capitalize-word") {
        val text = documentText
        val caret = caretOffset
        val start = if (caret < text.length && text[caret].isLetterOrDigit()) {
            caret
        } else {
            (caret until text.length).firstOrNull { text[it].isLetterOrDigit() }
        }
        if (start == null) return@edit
        var end = start
        while (end < text.length && text[end].isLetterOrDigit()) end++
        val word = text[start].uppercaseChar() + text.substring(start + 1, end).lowercase()
        replaceRange(start, end, word)
        moveCaret(start + word.length)
    }
}

// Replace the spaces around the caret with one space, like Emacs just-one-space.
command("just-one-space", description = "Replace spaces and tabs around the caret with one space") {
    edit("just-one-space") {
        val text = documentText
        val caret = caretOffset
        fun isSpaceAt(index: Int) = index in text.indices && text[index] in " \t"
        var start = caret
        while (isSpaceAt(start - 1)) start--
        var end = caret
        while (isSpaceAt(end)) end++
        if (start == end) {
            insert(" ")
        } else {
            replaceRange(start, end, " ")
            moveCaret(start + 1)
        }
    }
}
