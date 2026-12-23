// Regions: mark and selection commands, thin aliases over the IDE selection.

// The IDE has no mark, so a sticky selection plays its role.
alias("set-mark-command", "ide:EditorToggleStickySelection",
    description = "Start or stop a selection that follows the caret")

// Jump to the other end of the selection, like Emacs exchange-point-and-mark.
alias("exchange-point-and-mark", "ide:EditorSwapSelectionBoundaries",
    description = "Jump to the other end of the selection")

// Cut the selection to the clipboard, like Emacs kill-region.
alias("kill-region", "ide:\$Cut", description = "Cut the selection to the clipboard")

// Copy the selection to the clipboard, like Emacs kill-ring-save.
alias("kill-ring-save", "ide:\$Copy", description = "Copy the selection to the clipboard")

// Paste from the clipboard, like Emacs yank.
alias("yank", "ide:\$Paste", description = "Paste from the clipboard")

// Paste from the clipboard history, like Emacs yank-pop.
alias("yank-pop", "ide:PasteMultiple", description = "Paste from the clipboard history")
