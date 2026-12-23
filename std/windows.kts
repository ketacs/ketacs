// Windows: editor splits.

// Move to the next editor split, like Emacs other-window.
alias("other-window", "ide:NextSplitter", description = "Move to the next editor split")

// Split the editor below, like Emacs split-window-below.
alias("split-window-below", "ide:SplitHorizontally", description = "Split the editor below")

// Split the editor on the right, like Emacs split-window-right.
alias("split-window-right", "ide:SplitVertically", description = "Split the editor on the right")

// Close the current editor split, like Emacs delete-window.
alias("delete-window", "ide:Unsplit", description = "Close the current editor split")

// Close every other editor split, like Emacs delete-other-windows.
alias("delete-other-windows", "ide:UnsplitAll", description = "Close every other editor split")
