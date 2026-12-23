// Code: navigating, refactoring and formatting the file.

// Jump to the definition at point, like Emacs goto-definition.
alias("goto-definition", "ide:GotoDeclaration", description = "Jump to the definition at point")

// Find the usages of the symbol at point, like Emacs find-references.
alias("find-references", "ide:FindUsages", description = "Find the usages of the symbol at point")

// Rename the symbol at point everywhere, like Emacs rename-symbol.
alias("rename-symbol", "ide:RenameElement", description = "Rename the symbol at point everywhere")

// Reformat the current file, like Emacs format-buffer.
alias("format-buffer", "ide:ReformatCode", description = "Reformat the current file")

// Comment or uncomment the current line or selection, like Emacs comment-dwim.
alias("comment-dwim", "ide:CommentByLineComment", description = "Comment or uncomment the line")
