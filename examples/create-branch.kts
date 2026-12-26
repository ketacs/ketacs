command("create-branch", description = "Create a git branch from a ticket and its title") {
    val ticket = readString("Ticket: ", allowEmpty = false, history = "ticket")
    val title = readString("Title: ", allowEmpty = false)
    // "Crash on an empty list!" becomes crash-on-an-empty-list.
    val words = title.lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), "-").trim('-')
    val branch = readString("Branch: ", default = "feature/$ticket-$words")
    git("switch", "--create", branch)
    message("On the new branch $branch")
}
