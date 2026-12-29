// Press the letter of an entry to run it. An option such as -a changes what the entries do.
menu("git-menu", description = "Common git commands") {
    val amend = option("-a", "Amend", help = "Commit changes the last commit instead of making a new one.")
    val count = option("-n", "Commits in the log", 10)

    group("Branch") {
        key("s", "Switch") {
            val branches = git("branch", "--format=%(refname:short)").lines()
            val branch = readChoice("Switch to: ", branches.map { Choice(it, it) })
            git("switch", branch)
            message("On the branch $branch")
        }
        key("b", "New branch") {
            val branch = readString("Branch: ", allowEmpty = false)
            git("switch", "--create", branch)
            message("On the new branch $branch")
        }
    }
    group("Changes") {
        // The menu stays open, so c can commit the file right away.
        key("a", "Add this file", stay = true, enabled = { file != null }) {
            executeAction("SaveAll")
            git("add", file!!.path)
            message("Added ${file!!.name}")
        }
        key("c", "Commit") {
            val text = readString("Message: ", allowEmpty = false, history = "commit")
            if (amend.isOn) git("commit", "--amend", "-m", text) else git("commit", "-m", text)
            message("Committed: $text")
        }
        key("l", "Log") {
            output("Git log").println(git("log", "--oneline", "-n", "${count.value}"))
        }
    }
}
