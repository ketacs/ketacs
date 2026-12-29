// Files: saving, reloading and closing files.

// Save the current file, like Emacs C-x C-s.
alias("save-buffer", "ide:SaveDocument", description = "Save the current file")

// Reload the current file from disk after something else changed it. Unlike
// Emacs revert-buffer this keeps unsaved changes.
alias("revert-buffer", "ide:SynchronizeCurrentFile",
    description = "Refresh the current file from disk")

// Save all modified files, like Emacs C-x s.
alias("save-some-buffers", "ide:SaveAll", description = "Save all modified files")

// Close the current editor tab, like Emacs kill-this-buffer.
alias("kill-this-buffer", "ide:CloseContent", description = "Close the current editor tab")

// Opens a file by path, or creates it after a y-or-n question.
command("find-file", description = "Open a file by path") {
    val path = readPath("Find file: ")
    if (openFile(path)) return@command
    if (java.io.File(path).isDirectory) return@command
    if (!confirm("Create $path?")) return@command
    val file = java.io.File(path)
    file.parentFile?.mkdirs()
    file.createNewFile()
    openFile(path)
}

// Writes the current file's text to a new path and opens that file. The new
// file keeps the encoding and the line endings of the current one.
command("write-file", description = "Save a copy of the current text at a new path and open it") {
    if (!hasEditor) {
        message("No editor")
        return@command
    }
    val path = readPath("Write file: ")
    val target = java.io.File(path)
    if (target.isDirectory) {
        message("$path is a directory")
        return@command
    }
    if (target.exists() && !confirm("$path exists; overwrite?")) return@command
    val text = documentText()
    val bytes = ide.read {
        val source = virtualFile
        // Like the IDE, fall back to UTF-8 for a character the encoding lacks.
        val charset = source?.charset?.takeIf { it.newEncoder().canEncode(text) } ?: Charsets.UTF_8
        val lines = text.replace("\n", source?.detectedLineSeparator ?: "\n")
        (source?.bom ?: ByteArray(0)) + lines.toByteArray(charset)
    }
    target.parentFile?.mkdirs()
    target.writeBytes(bytes)
    openFile(path)
}
