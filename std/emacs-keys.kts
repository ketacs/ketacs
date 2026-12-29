// Emacs keys for the standard library. shadow = true wins over the IDE.
bind("C-x C-s", "save-buffer", shadow = true)
bind("M-g g", "goto-line", shadow = true)
bind("M-g M-g", "goto-line", shadow = true)
bind("C-SPC", "set-mark-command", shadow = true)
bind("C-x C-x", "exchange-point-and-mark", shadow = true)
// Cancels the selection. Without one the IDE keeps the key.
bind("C-g", "ide:EditorEscape", shadow = true)
bind("C-w", "kill-region", shadow = true)
bind("M-w", "kill-ring-save", shadow = true)
bind("C-y", "yank", shadow = true)
bind("M-y", "yank-pop", shadow = true)
bind("C-x C-b", "list-buffers", shadow = true)
bind("C-x b", "switch-to-buffer", shadow = true)
bind("C-x k", "kill-buffer", shadow = true)
bind("C-x C-f", "find-file", shadow = true)
bind("C-x C-w", "write-file", shadow = true)
bind("C-h t", "help-with-tutorial", shadow = true)
bind("C-h k", "describe-key", shadow = true)
bind("C-h v", "describe-option", shadow = true)
bind("C-h w", "where-is", shadow = true)
bind("C-h a", "apropos-command", shadow = true)
bind("C-h m", "describe-mode", shadow = true)
bind("M-%", "query-replace", shadow = true)
bind("C-s", "isearch-forward", shadow = true)
bind("C-r", "isearch-backward", shadow = true)
bind("M-s o", "occur", shadow = true)
bind("M-g i", "imenu", shadow = true)
bind("M-s h r", "highlight-regexp", shadow = true)
bind("M-s h u", "unhighlight-regexp", shadow = true)

// Editing.
bind("C-x u", "undo", shadow = true)
bind("C-k", "kill-line", shadow = true)
bind("M-d", "kill-word", shadow = true)
bind("M-BACKSPACE", "backward-kill-word", shadow = true)
bind("C-S-BACKSPACE", "kill-whole-line", shadow = true)
bind("C-x C-t", "transpose-lines", shadow = true)
bind("M-u", "upcase-word", shadow = true)
bind("M-l", "downcase-word", shadow = true)
bind("M-c", "capitalize-word", shadow = true)
bind("M-SPC", "just-one-space", shadow = true)

// Moving the caret. These run the IDE's own actions, so they also work in a
// completion list, and they keep the IDE's meaning where no editor has the focus.
bind("C-n", "ide:EditorDown", shadow = true)
bind("C-p", "ide:EditorUp", shadow = true)
bind("C-f", "ide:EditorRight", shadow = true)
bind("C-b", "ide:EditorLeft", shadow = true)
bind("C-a", "ide:EditorLineStart", shadow = true)
bind("C-e", "ide:EditorLineEnd", shadow = true)
bind("M-f", "ide:EditorNextWord", shadow = true)
bind("M-b", "ide:EditorPreviousWord", shadow = true)

// Moving, files and windows.
bind("C-l", "recenter", shadow = true)
bind("M-m", "back-to-indentation", shadow = true)
bind("M-g c", "goto-char", shadow = true)
bind("C-x h", "mark-whole-buffer", shadow = true)
bind("C-x s", "save-some-buffers", shadow = true)
bind("C-x o", "other-window", shadow = true)
bind("C-x 0", "delete-window", shadow = true)
bind("C-x 1", "delete-other-windows", shadow = true)
bind("C-x 2", "split-window-below", shadow = true)
bind("C-x 3", "split-window-right", shadow = true)

// Punctuation. The character is the one the key types, on any layout.
bind("M-;", "comment-dwim", shadow = true)
bind("M-.", "goto-definition", shadow = true)
bind("M-?", "find-references", shadow = true)
bind("M-<", "beginning-of-buffer", shadow = true)
bind("M->", "end-of-buffer", shadow = true)
bind("M-^", "join-line", shadow = true)
bind("M-/", "dabbrev-expand", shadow = true)
bind("M-!", "shell-command", shadow = true)

// Kotlin code to run once.
bind("M-:", "eval-expression", shadow = true)

// The argument of the next command, and the last command again.
bind("C-u", "universal-argument", shadow = true)
bind("C-x z", "repeat", shadow = true)

// Recording a macro. C-x e replays it.
bind("C-x (", "kmacro-start-macro", shadow = true)
bind("C-x )", "kmacro-end-macro", shadow = true)
bind("C-x e", "kmacro-end-and-call-macro", shadow = true)
bind("C-x C-k r", "apply-macro-to-region-lines", shadow = true)
