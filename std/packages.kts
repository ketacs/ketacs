// Packages: scripts that other people share in a git repository. They go in
// the folder packages/ next to init.kts, where nothing runs until init.kts
// loads it. Git does the downloading, and only when you run these commands.

// The scripts in a folder, as paths in it.
fun scriptsIn(folder: java.io.File): List<String> = folder.walkTopDown()
    .onEnter { it.name != ".git" }
    .filter { it.isFile && it.extension == "kts" }
    .map { it.relativeTo(folder).invariantSeparatorsPath }
    .sorted().toList()

// Download the scripts of a git repository and load them after a question.
command("install-scripts",
    description = "Download scripts from a Git repository into packages/ beside init.kts") {
    val packages = scriptsFolder?.resolve("packages")
    if (packages == null) {
        message("There is no folder for scripts")
        return@command
    }
    val url = readString("Git URL of the scripts: ", allowEmpty = false).trim()
    val name = url.trimEnd('/').substringAfterLast('/').substringAfterLast(':').removeSuffix(".git")
    if (!Regex("[A-Za-z0-9][A-Za-z0-9._-]*").matches(name)) {
        message("The URL must end with the name of the repository")
        return@command
    }
    val folder = packages.resolve(name).toFile()
    val line = "load(\"packages/$name/\")"
    if (folder.exists()) {
        message("packages/$name is there already: $line in init.kts loads it")
        return@command
    }
    packages.toFile().mkdirs()
    // A link in the repository could point to a file outside it, so git makes none.
    val clone = progress("Getting $name") {
        runProcess(
            "git", "-c", "credential.interactive=false", "clone", "--quiet",
            "-c", "core.symlinks=false", "--", url, folder.path,
        )
    }
    clone.orAbort()
    val scripts = scriptsIn(folder)
    if (scripts.isEmpty()) {
        folder.deleteRecursively()
        message("$name has no scripts")
        return@command
    }

    val list = output("Scripts of $name")
    list.println("From $url. Scripts run with your permissions, so read them first:\n")
    for (script in scripts) {
        list.link(script, folder.resolve(script).path)
        list.println()
    }
    val answer = readChoice(
        "Load ${scripts.size} files from $name? (y, v, n)",
        listOf(
            Choice("v", "v", "Open them to read first"),
            Choice("y", "y", "Add $line to init.kts and run them"),
            Choice("n", "n", "Remove them again"),
        ),
    )
    when (answer) {
        "y" -> {
            // init.kts can be open with changes that are not on the disk yet.
            executeAction("SaveAll")
            val init = scriptsFolder!!.resolve("init.kts").toFile()
            val text = if (init.exists()) init.readText() else ""
            if (line !in text) init.writeText(text.trimEnd() + "\n\n// From $url\n$line\n")
            execute("scripts-reload")
        }
        "v" -> {
            scripts.take(10).forEach { openFile(folder.resolve(it).path) }
            message("To use them, add $line to init.kts")
        }
        else -> {
            folder.deleteRecursively()
            message("Removed $name")
        }
    }
}

// Get the new version of installed scripts, after showing what changed.
command("update-scripts",
    description = "Review changes to an installed Git package before updating its scripts") {
    val installed = scriptsFolder?.resolve("packages")?.toFile()?.listFiles().orEmpty()
        .filter { it.resolve(".git").exists() }.sortedBy { it.name }
    if (installed.isEmpty()) {
        message("No scripts are installed, install-scripts gets some")
        return@command
    }
    val folder = readChoice("Update: ", installed.map { Choice(it.name, it) })
    suspend fun git(vararg arguments: String) =
        runProcess("git", *arguments, directory = folder.path).orAbort().output.trim()

    progress("Looking for changes in ${folder.name}") {
        git("-c", "credential.interactive=false", "fetch", "--quiet", "origin", "HEAD")
    }
    // The answer counts for exactly this version.
    val version = git("rev-parse", "FETCH_HEAD")
    if (version == git("rev-parse", "HEAD")) {
        message("${folder.name} is up to date")
        return@command
    }
    output("Changes in ${folder.name}").println(git("diff", "HEAD", version))
    if (confirm("Use the new version of ${folder.name}?")) {
        git("merge", "--quiet", "--ff-only", version)
        execute("scripts-reload")
    } else {
        message("${folder.name} is unchanged")
    }
}
