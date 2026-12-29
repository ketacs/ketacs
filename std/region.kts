// Regions: mark and selection commands, thin aliases over the IDE selection.

// The IDE has no mark, so a sticky selection plays its role.
alias("set-mark-command", "ide:EditorToggleStickySelection",
    description = "Toggle selection by caret movement")

// Jump to the other end of the selection, like Emacs exchange-point-and-mark.
alias("exchange-point-and-mark", "ide:EditorSwapSelectionBoundaries",
    description = "Move the caret to the opposite end of the selection")

// Cut the selection to the clipboard, like Emacs kill-region.
alias("kill-region", "ide:\$Cut", description = "Cut the selected text to the clipboard")

// Copy the selection to the clipboard, like Emacs kill-ring-save.
alias("kill-ring-save", "ide:\$Copy",
    description = "Copy the selected text to the clipboard and leave it in place")

// Paste from the clipboard, like Emacs yank.
alias("yank", "ide:\$Paste", description = "Paste the current clipboard contents")

// Paste from the clipboard history, like Emacs yank-pop.
alias("yank-pop", "ide:PasteMultiple", description = "Choose an earlier clipboard entry to paste")
