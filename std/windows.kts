// Windows: editor splits.

// Move to the next editor split, like Emacs other-window.
alias("other-window", "ide:NextSplitter", description = "Move focus to the next editor split")

// Split the editor below, like Emacs split-window-below.
alias("split-window-below", "ide:SplitHorizontally",
    description = "Open a second view of this file below the current one")

// Split the editor on the right, like Emacs split-window-right.
alias("split-window-right", "ide:SplitVertically",
    description = "Open a second view of this file to the right")

// Close the current editor split, like Emacs delete-window.
alias("delete-window", "ide:Unsplit",
    description = "Merge the current editor split with a neighboring split")

// Close every other editor split, like Emacs delete-other-windows.
alias("delete-other-windows", "ide:UnsplitAll",
    description = "Combine all editor splits into a single view")
