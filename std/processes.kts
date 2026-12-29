// Processes: running other programs, with their output in a tab.

// Run a shell command and show what it prints, like Emacs shell-command.
// One line of output is shown as a message, more opens a tab.
command("shell-command", description = "Run a shell command and show its output") {
    val line = readString("Shell command: ", allowEmpty = false, history = "shell-command")
    val result = progress(line) { shell(line) }
    val text = (result.output + result.errorOutput).trim()
    when {
        '\n' in text -> output("Shell command").print("$ $line\n$text\n")
        text.isNotEmpty() -> message(text)
        result.succeeded -> message("(No output)")
        else -> message("Exit code ${result.exitCode}")
    }
}

// Run a build in the project and follow its output, like Emacs compile. The
// places it mentions are links.
command("compile",
    description = "Run a build command and follow its output in the Compilation tab") {
    val line = readString("Compile command: ", allowEmpty = false, history = "compile")
    val result = progress(line) { shell(line, output("Compilation")) }
    message(if (result.succeeded) "Compilation finished" else "Compilation failed")
}

// List the lines in the project's git files that contain a text, like Emacs
// vc-git-grep. Every line is a link.
command("vc-git-grep", description = "Find literal text in files tracked by Git") {
    val text = readString("Search in git files: ", default = selection, allowEmpty = false)
    val result = runProcess("git", "grep", "-n", "-I", "--fixed-strings", "-e", text)
    // git grep ends with 1 when it found nothing.
    if (result.exitCode > 1) result.orAbort()
    if (result.lines.isEmpty()) {
        message("No line contains $text")
    } else {
        output("Search: $text").print(result.output)
        message("${result.lines.size} lines contain $text")
    }
}
