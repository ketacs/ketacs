# Authoring Ketacs commands

## Quickstart

1. Click the minibuffer, the line at the bottom of the window, and run `open-init`. Answer the trust question with `y`, or with `v` to read `init.kts` before you trust it. The generated `init.kts` binds **M-x** (Alt+X) to Ketacs, so the palette opens with **M-x** from that moment. This guide writes all keys of Ketacs [like that](#how-keys-are-written). You can also open **Tools → Execute Command**.
2. Run `create-command`.
3. Enter `insert-todo` and an optional description. Ketacs opens `commands/insert-todo.kts` with the caret in the body.
4. Replace the generated `message` call with `insert("TODO: ")` and save. Wait for **Loaded insert-todo**.
5. Focus a writable editor and run `insert-todo` from the palette. The insertion is undoable with the IDE's normal Undo command.

Run **`describe-option`** (C-h v with Emacs keys) to explore settings. Try `hide`, `status bar`, `color` or `folder`. Select a row and press Enter to see the current value, default and a Kotlin example in [the help buffer](#the-help-buffer). Press **w** to copy the example and **e** to edit your init.

Use `edit-command` to return to a loaded script. Use `describe-command` to see its ID, description, aliases, source, requirements, shortcuts, load status, generation and contextual availability. Built-ins and IDE actions show identifying information when selected in `edit-command`. Use `describe-key` to learn which command a key sequence runs: the prompt captures your strokes and echoes the command it runs, with its description, without running it.

Run `tutorial-start` (C-h t with Emacs keys) to open the guided tutorial. Press `p` for the previous step or `n` for the next. The line at the top shows the fourteen steps, with `#` for a completed step and `-` for an open one. Click an underlined command to run it or type it in the palette. The tutorial checks off exercises as you do them and remembers your progress across IDE restarts. Run `tutorial-reset` to clear the checkmarks.

Run `open-init` to open the root's `init.kts`. Only this file runs by itself. Ketacs creates the init when you approve the root, or when you answer the trust question with `v`, which opens it without enabling anything; it explains the model in comments, binds M-x and turns on the default features:

```kotlin
// M-x (Alt+X) opens the Ketacs minibuffer. shadow = true lets this key
// win over the IDE's own Alt+X in the IDE windows; your IDE keymap is
// not changed. Pick another key by editing "M-x", or give Alt+X back to
// the IDE by deleting this line or writing shadow = false.
bind("M-x", "execute-command", shadow = true)

// M-x describe-option lists settings and examples. To hide the line when idle,
// uncomment the next line. M-x still opens the minibuffer.
// minibuffer { autoHide = true }

// create-command writes new commands into this folder, and the folder
// loads with this file.
use(createCommand) {
    folder = "commands/"
}

// copy-example copies a bundled example into its folder (commands/ by default).
use(copyExample)

// The standard library: save-buffer, revert-buffer and more, written as
// scripts you can read with describe-command and copy.
use(standardCommands)
```

Commands saved under `commands/` run because the feature loads its folder. Run `copy-example` to copy a bundled example into `commands/`. Examples include `goto-test`, which switches between a file and its test, `create-branch`, which makes a git branch from a ticket and its title, `git-menu`, which shows git commands in a [menu](#menus), selection uppercasing, `change-case`, which [shows the change before making it](#previewing-an-edit), `load-theme`, which [previews IDE themes](#previewing-a-choice), an ordered format-and-save action chain and a [hook that syncs Gradle](#example-sync-gradle-when-a-build-file-changes). Creation and example copying use exclusive file creation, so a filename collision leaves the existing file intact.

## Browse examples

Run `browse-examples` even with scripts turned off. Start with **hello-world**, press n for **greet**, and see how a command can ask a question only when its caller did not supply an argument. Keep going for selections, choices, hooks and configuration recipes. Press p to go back.

Enter opens a read-only Kotlin file. Press h in the cookbook to inspect the corresponding declaration in `ScriptScope.kt` or `CommandContext.kt`. Press w to copy just the code. These actions run nothing. Press q to leave the cookbook.

With `copy-example` enabled, c uses the same destination and overwrite protection as that command. It writes the bundled example to a new script file. Review the code first, especially hooks that will run automatically once loaded. For bindings, modes and styles, use w and paste the snippet into `init.kts` yourself.

## The help buffer

Ketacs opens one read-only **\*Ketacs Help\*** tab per project. You can move through it, select text and copy as in any editor. Follow a link by clicking it or moving to it with Tab and pressing Enter. The line above the text shows the main keys, and you can click them too.

| Key | Action |
|---|---|
| q, Escape or C-g | Close help and return to the previous editor |
| Tab / Shift+Tab | Move to the next / previous link |
| Enter | Follow the link at the caret |
| l / r | Go back / forward in help history |
| w | Copy the Kotlin example on an option page |
| e | Open the option in `init.kts` when scripts are enabled |

For example, run `describe-option`, type `hide` and press Enter. Press w, then e. Ketacs looks for a direct assignment in the matching block of `init.kts`. If it cannot find one, it goes to the block or the end of the file. Edit an existing assignment or paste the example, then save. Ketacs never inserts the example for you. Return to the help tab to check the loaded value: the page updates itself after every reload. You can browse and copy examples even when scripts are off.

The **Defined in** link opens the Kotlin API declaration. Related options open in the same help tab. To browse the whole list again, follow the `describe-option` command link.

`describe-command` links to the source file of a script and the keys bound to it. `describe-key` links back to the command without running it. `describe-mode` lists the active modes and effective bindings for the original editor. Follow a key or command to inspect it in that same context.

## Script trust and portability

**Kotlin scripts run with your IDE user's permissions.** Top-level Kotlin executes during loading, and a command's body executes on invocation. Review the entire root before approving it, including files synchronized or edited by someone else. Ketacs does not automatically run scripts from project repositories.

The default root is `.ketacs/` in your home folder (`~/.ketacs`), and all your IDEs share it. The `.ketacs/` folder of a project is something else: it holds the scripts of that project. Choose another directory under **Settings → Tools → Ketacs**. Changing the directory retires the active script layer, and `scripts-enable` asks you to approve the new canonical path. Trust is local to the IDE profile, so every IDE asks once. To move your configuration, copy `init.kts` and the folders it loads, select the destination in settings and approve it in each IDE profile that should use it.

Auto-reload is on by default for an approved root. It uses saved files, including supported external editor saves, atomic replacements, renames and edits from another IDE instance sharing the root. Give external changes a few seconds to appear. Each IDE instance compiles and publishes its own command layer. Coordinate edits to the same file with the editor's normal conflict handling. Use `scripts-disable` to retire the script layer, or set `-Dketacs.safeMode=true` in the IDE's custom VM options and restart for recovery.

## Loading files

Run `scripts-list` to see the last published configuration. Each row gives the file, its status and counts of declared commands, bindings and hooks. Press t to expand or fold a file, Enter to visit it, g to reload, d for diagnostics and q to go back. For the keys that actually apply to a particular editor, use `list-keybindings` there.

**Last good** means the older version still runs. **Partial** means Ketacs accepted the file with errors. **Failed** means no version of the file loaded. Bundled files appear under `std/`. Only published project scripts appear under `project:`, so a revoked project disappears from the list.

`init.kts` is the entry point of the global root. It can ask for other files with `load`:

```kotlin
load("lib/")
load("lib/helpers.kts")
```

`load("lib/")` loads every `.kts` file of the folder, recursively, in path order; `load("x.kts")` loads one file. Paths are relative to the script root and must stay inside it. A call only records the load plan: after init ran, each file is compiled and evaluated on its own, in the order of the calls, so a broken file only breaks itself. A refused path, one that leaves the root or does not exist, produces an error diagnostic naming the path and the other loads continue. Loading the same file twice counts once. `load` loads, it does not import: loaded files do not share declarations.

Only `init.kts` runs by itself. Only `load` calls in `init.kts` are followed for now; a `load` call in any other file is recorded and ignored. Files anywhere under the root, including under `commands/` and `hooks/`, run when init loads them or when init turns on a feature that loads its folder; the generated init turns on `create-command` and `copy-example`, so `commands/` loads.

## Features

Built-in commands beyond the always-on core are features, and they exist only after `init.kts` turns them on with `use`:

```kotlin
use(createCommand)
use(copyExample)
use(copyExample) { enabled = false }
```

A feature writes new files into a folder and init loads that folder too, so a file the feature creates runs after it is saved. `folder` sets the folder and defaults to `commands/`:

```kotlin
use(createCommand) {
    folder = "commands/"
}
```

### Replacing a built-in

Define a command with the name of a built-in in a global script and yours takes its place, as in Emacs. The keys bound to that name run your command. Delete the command and reload, and the built-in comes back. The original stays reachable as `builtin:<name>`, on a key or inside your command, so you can do something before or after it:

```kotlin
command("isearch-forward", "Search, then say where the search ended") {
    execute("builtin:isearch-forward")
    message("Search ended at ${caretOffset()}")
}
bind("M-i s", "builtin:isearch-forward")
```

`execute` returns when the built-in is done: at once when it asks nothing, otherwise when its prompt closes. Cancelling that prompt with Escape stops your command too. When the user picks a command in a prompt such as `apropos-command`, your command goes on without waiting for the picked one. Only your command enters the history. Without the `builtin:` prefix the name means your own command, and that call is refused as recursive.

The diagnostics note the replacement once, and `describe-command` shows it in the source line.

These built-ins cannot be replaced, so a broken script can always be repaired: `execute-command`, `universal-argument`, `open-init`, `show-diagnostics`, `scripts-clear-cache`, `scripts-enable`, `scripts-disable`, `scripts-reload`, `scripts-approve-project` and `scripts-revoke-project`. Project scripts cannot replace any built-in: a project command with such a name is reachable only as `project:<name>`.

### Keys and extra commands of a feature

A feature can also bind keys inside its `use` block, and those bindings live only while the feature is used: disabling the feature or removing the `use` removes the bindings too.

```kotlin
use(createCommand) { bind("M-i n", "create-command") }
```

A feature can also be used only when another feature is used too: `after` records that condition. When the other feature is not used, or its `enabled` keyword is `false`, the feature is skipped and init reports a warning on its `use` line.

```kotlin
use(createCommand)
use(copyExample) { after(createCommand) }
```

A feature can also register commands through `config`. The block runs once the features settle, only when the feature is used, and against init's own script scope:

```kotlin
use(createCommand) {
    config {
        command("new-note", "creates a new note") { }
    }
}
```

Only `init.kts` may use features; a `use` call in any other file produces an error diagnostic and does not turn the feature on. A feature whose `enabled` keyword is `false` stays off. The generated `init.kts` turns `create-command`, `copy-example` and `standardCommands` on, with `folder = "commands/"` for `create-command`. The always-on commands, available even with a broken init, are `execute-command`, `describe-command`, `describe-key`, `describe-option`, `scripts-reload`, `show-diagnostics`, `open-init`, `scripts-enable`, `scripts-disable`, `tutorial-start` and `open-docs`.

## Standard library

The standard library is a set of commands bundled with the plugin, written as ordinary Kotlin scripts. `init.kts` turns it on with:

```kotlin
use(standardCommands)
```

The generated `init.kts` already contains this line, so the library commands join the palette once scripts are enabled. A library command keeps its name when you copy it (see below), and every name in the tables below is a real command of the bundled files, in load order.

### `std/files.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `save-buffer` | Save the current file | C-x C-s |
| `revert-buffer` | Reload the file from disk | |
| `save-some-buffers` | Save all modified files | C-x s |
| `kill-this-buffer` | Close the current editor tab | |
| `find-file` | Open a file by path, or create it | C-x C-f |
| `write-file` | Save the current file under a new name | C-x C-w |

### `std/windows.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `other-window` | Move to the next editor split | C-x o |
| `split-window-below` | Split the editor below | C-x 2 |
| `split-window-right` | Split the editor on the right | C-x 3 |
| `delete-window` | Close the current editor split | C-x 0 |
| `delete-other-windows` | Close every other editor split | C-x 1 |

### `std/navigation.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `beginning-of-buffer` | Move to the start of the file | M-< |
| `end-of-buffer` | Move to the end of the file | M-> |
| `recenter` | Scroll so the caret line is centered | C-l |
| `mark-whole-buffer` | Select the whole file | C-x h |
| `back-to-indentation` | Move to the first nonblank character of the line | M-m |
| `goto-line` | Go to a line number | M-g g |
| `goto-char` | Go to a character position | M-g c |

### `std/editing.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `undo` | Undo the last change | C-x u |
| `join-line` | Join the next line onto this one | M-^ |
| `duplicate-line` | Duplicate the line or selection | |
| `kill-whole-line` | Cut the current line to the clipboard | C-S-BACKSPACE |
| `kill-line` | Cut to the end of the line | C-k |
| `kill-word` | Cut to the end of the word | M-d |
| `backward-kill-word` | Cut back to the start of the word | M-BACKSPACE |
| `dabbrev-expand` | Complete the word from the words in the open files, and try the next one on every further call | M-/ |
| `transpose-lines` | Swap this line with the line above | C-x C-t |
| `upcase-word` | Uppercase the next word | M-u |
| `downcase-word` | Lowercase the next word | M-l |
| `capitalize-word` | Capitalize the next word | M-c |
| `just-one-space` | Replace the spaces around the caret with one space | M-SPC |

### `std/region.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `set-mark-command` | Start or stop a selection that follows the caret | C-SPC |
| `exchange-point-and-mark` | Jump to the other end of the selection | C-x C-x |
| `kill-region` | Cut the selection to the clipboard | C-w |
| `kill-ring-save` | Copy the selection to the clipboard | M-w |
| `yank` | Paste from the clipboard | C-y |
| `yank-pop` | Paste from the clipboard history | M-y |

### `std/code.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `goto-definition` | Jump to the definition at point | M-. |
| `find-references` | Find the usages of the symbol at point | M-? |
| `rename-symbol` | Rename the symbol at point everywhere | |
| `format-buffer` | Reformat the current file | |
| `comment-dwim` | Comment or uncomment the line | M-; |
| `select-code` | [Select all code of one kind](#selecting-many-places), to change it at once | |

### `std/search.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `occur` | List the lines that contain a text and jump to one | M-s o |
| `goto-symbol` | Jump to a class, function or other declaration in the current file. The Emacs name `imenu` also works. | M-g i |
| `highlight-add` | Color every match of a regular expression | M-s h r |
| `highlight-remove` | Remove the colors of `highlight-add` | M-s h u |
| `replace-regex` | Replace every match of a regular expression, with a [preview](#previewing-an-edit) | |
| `replace-string` | Replace every match of a text, with a [preview](#previewing-an-edit) | |
| `replace-ask` | Replace text match by match, asking each time | M-% |

### `std/processes.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `shell-command` | Run a shell command in the project and show what it prints | M-! |
| `compile` | Run a build command and follow its output in a tab with links | |
| `vc-git-grep` | List the lines in the project's git files that contain a text | |

### `std/packages.kts`

| Command | What it does | Emacs key |
|---|---|---|
| `install-scripts` | Get scripts from a git repository, see [Sharing scripts](#sharing-scripts) | |
| `update-scripts` | Show what changed in installed scripts and update them | |

The Emacs key column comes from `std/emacs-keys.kts` and is empty where the library binds no key.

With `use(standardCommands)` on, these interactive built-ins join the palette too:

- `isearch-forward` and `isearch-backward` search the editor as you type: C-s and C-r step to the next or previous match, a failing search wraps on the next step, Enter keeps the caret and Escape returns it to where the search started.
- `list-buffers` opens **\*Buffer List\***. The most recent tabs come first. An asterisk marks unsaved edits. Use n and p to move and Enter to visit. Press d to mark a tab for closing and advance, u to unmark the current row, then x to close all rows marked D. This uses the IDE’s normal tab close operation. Files stay on disk. The list follows tab changes, renames, edits and saves automatically. Press q to leave without applying pending marks.
- `switch-to-buffer` and `kill-buffer` pick from the files open in editors, most recently used first.
- `recentf-open` picks from the files the project had open lately, also the closed ones. It has no Emacs key, as in Emacs itself.
- `copy-std` copies one library command into your commands folder.
- `where-is` shows the keys that run a command.
- `apropos-command` lists the commands whose name or description contains a word.
- `describe-mode` shows which Ketacs modes are active for the current editor.
- `eval-expression` asks for Kotlin code, runs it once as the body of a command and shows the value of the last expression, so `documentText().length` shows the size of the file and `insert("x")` edits it. It needs enabled scripts, and the first use takes longer because it starts the compiler. The compile caches do not keep the code, but the prompt history does. A command that executes it does not wait for it. To keep what you tried, run `save-last-command`, see [Turning an expression into a command](#turning-an-expression-into-a-command).
- `repeat`, also found as `repeat-last-command`, runs the last command that succeeded again with the same answers. It repeats Ketacs commands and IDE actions run through Ketacs, not typing or other IDE shortcuts.
- `save-last-command` turns the last command into a Kotlin command and `bind-last-command` gives it a key, see [Repeating, saving and binding earlier commands](#repeating-saving-and-binding-earlier-commands).
- `macro-start`, `macro-end`, `macro-call` and `macro-name-last` record what you do, replay it and save it as a new command, see [Recording a macro](#recording-a-macro).
- `apply-to-lines` runs a command on every selected line and `macro-apply-to-region-lines` does that with the last macro, see [Working on every selected line](#working-on-every-selected-line).
- `explain-last-action` shows the last IDE action and the Kotlin that runs it, see [Explaining the last action](#explaining-the-last-action).
- `cue-next` and `cue-previous` go to the cues your scripts show in the file and `cue-follow` runs the command of one, see [Cues in the editor](#cues-in-the-editor).

`find-file` comes from the standard library as a script command instead of a
built-in: it reads a path, opens the file when it exists and creates a missing
one after a y-or-n question.

### Recording a macro

Show Ketacs what to do once and get the Kotlin for it. Run `macro-start` and do your work. The Macro tab of the Ketacs tool window shows each action as a line of Kotlin while you go:

```kotlin
execute("ide:EditorLineStart")
type("private ")
execute("ide:EditorDown")
```

Click the header or focus the Kotlin preview and press t to stop, u to undo the last recorded step, d to remove lines, i to make text interactive, r to replay, a to apply to lines or s to save. Press q to close the tool window. These letters only work in the preview, so while you are in your file the header shows the keys you bound to these commands instead, and you can click the rest. Right-click for the full menu in a narrow window.

You can also run `macro-end` to stop. The macro stays until you record the next one or close the project:

| Button | What it does |
|---|---|
| Stop | Ends the recording, as `macro-end`. |
| Undo Last | Takes the last action out of the macro. The text in the editor stays as it is. |
| Remove | Takes the selected lines out of the macro, or the line with the caret. |
| Replay | Does the macro again at the caret of the editor, as `macro-call`. One Undo takes the whole replay back. |
| Apply to Lines | Does the macro on every selected line of the editor, as `macro-apply-to-region-lines`. |
| Make Interactive | Asks for a text each time instead of repeating it. |
| Save as Command | Writes the macro as a Kotlin command, as `macro-name-last`. |

To make a macro interactive, select the text that should differ, such as `private` in `type("private ")`, press **Make Interactive** and give the input a name, such as `Modifier`:

```kotlin
val modifier = readString("Modifier: ")
execute("ide:EditorLineStart")
type("$modifier ")
execute("ide:EditorDown")
```

**Save as Command** asks for a name and for a key, which you can leave empty. A key that the IDE uses needs a second answer before Ketacs takes it. The command is an ordinary script in your commands folder, with the key in the same file, and it opens in the editor:

```kotlin
command("add-modifier", description = "Recorded macro") {
    val modifier = readString("Modifier: ")
    execute("ide:EditorLineStart")
    type("$modifier ")
    execute("ide:EditorDown")
}

bind("C-c m", "add-modifier")
```

The recording holds what you type, the completions you choose, IDE actions and Ketacs commands. A command that asked for input gets the same answers again, written as `executeWith("command", "answer")`. A yes or no question is always asked again. Mouse clicks cannot be replayed, so move the caret with the keyboard, and stay in one file: the macro works in the editor it starts in. What cannot be replayed stays visible as a comment.

### Working on every selected line

Write a command for one line, select the lines and run `apply-to-lines`. It asks which command to run and puts the caret at the start of each line in turn. This command makes a line an item of a list:

```kotlin
command("list-item", description = "Make the line an item of a list") {
    insert("- ")
}
```

The list shows your commands and those of the standard library. For an IDE action, type its ID, such as `ide:EditorToggleCase`. A command that asks for input does so on the first line and gets the same answers on the others, but a yes or no question is asked on every line. Lines without text are left out. One Undo takes everything back. When the command fails, it stops there and the message names the line.

`macro-apply-to-region-lines`, or **Apply to Lines** in the Macro tab, does the last macro on every selected line. The macro starts at the beginning of each line, so it does not have to move to the next one itself.

### Repeating, saving and binding earlier commands

`history-list` lists the commands you ran, each with the answers you gave it, such as `goto-line "42"`. Type to filter by command or by answer. Enter runs the selected one again with the same answers, and a yes or no question is always asked again. M-RET (Alt+Enter) shows its Kotlin and lists what else you can do:

| Choice | What it does |
|---|---|
| Run again | Runs it with the same answers. |
| Edit and run | Asks for its input again, with the earlier answers filled in to change. |
| Save as command | Writes a Kotlin command that does the same and opens it. |
| Bind key | Asks for a key. When the command had answers, it first asks whether the key should always give them. |

For the last command you don't need the list: `repeat` runs it again, `save-last-command` saves it and `bind-last-command` gives it a key. After `goto-line` with the answer 42, `save-last-command` writes:

```kotlin
command("goto-line-42", description = "Run goto-line with \"42\"") {
    executeWith("goto-line", "42")
}
```

A universal argument is repeated too, but a script cannot pass one on, so the saved command says in a comment that it is missing. Ketacs keeps the answers in memory only: after a restart of the IDE the list still has the commands, without their answers. `history-clear` forgets both.

### Turning an expression into a command

`eval-expression` is the quickest way to try something, and `save-last-command` keeps what works. Evaluate `documentText().lines().size`, see the number and save it:

```kotlin
command("line-count", description = "Evaluate documentText().lines().size") {
    val result = documentText().lines().size
    message(result.toString())
}
```

The code itself becomes the body, so you can go on from there. Code that edits and has no value is saved as you typed it. `bind-last-command` saves it with a key at once, and M-RET in `history-list` does both for older code. **Edit and run** there opens the code in the prompt to change it first.

### Explaining the last action

Click something in the IDE, or use a menu or a shortcut, and run `explain-last-action` to learn how a script does the same:

```text
Last action: Reformat Code

Action ID: ReformatCode

Kotlin:
    executeAction("ReformatCode")
```

The prompt below it lists what you can do next. **Copy** copies the Kotlin, **Create command** writes a command that runs the action and **Bind key** adds a key for it to `init.kts`. The actions you used before that one are listed too, and choosing one explains it instead. An action without an ID cannot run from a script, and the explanation says so. Ketacs keeps the last few actions in memory only.

### Reading and changing library commands

`describe-command` on a library command shows `Standard library (std/<file>)` as its source, naming the bundled file it comes from. `copy-std` opens a picker over the library commands and copies the one you choose into your commands folder as a new file. Your copy wins over the library version while it exists: edit it, save it and the loaded command is yours. Delete the copy and reload, and the library version comes back.

### `use(emacsKeys)`

`use(emacsKeys)` turns on the Emacs keys of the library, from `std/emacs-keys.kts`: the keys in the tables above, M-g M-g for `goto-line`, and these for built-ins:

| Built-in | Emacs key |
|---|---|
| `isearch-forward`, `isearch-backward` | C-s, C-r |
| `list-buffers` | C-x C-b |
| `switch-to-buffer`, `kill-buffer` | C-x b, C-x k |
| `tutorial-start` | C-h t |
| `describe-key`, `describe-option`, `where-is`, `apropos-command`, `describe-mode` | C-h k, C-h v, C-h w, C-h a, C-h m |
| `universal-argument`, `repeat` | C-u, C-x z |
| `macro-start`, `macro-end` | C-x (, C-x ) |
| `macro-call` | C-x e |
| `macro-apply-to-region-lines` | C-x C-k r |
| `cue-next`, `cue-previous`, `cue-follow` | M-g n, M-g p, M-g RET |
| `eval-expression` | M-: |

The keys that move the caret run the IDE's own actions, so C-n and C-p also move through a completion list. They work in editors. In a tree, a list or a search field the IDE keeps its own meaning of the key.

| Move | Emacs key |
|---|---|
| To the next or previous line | C-n, C-p |
| To the next or previous character | C-f, C-b |
| To the start or end of the line | C-a, C-e |
| To the next or previous word | M-f, M-b |

C-g cancels the selection in an editor, as Escape does. When nothing is selected, the IDE keeps its own meaning of the key.

C-a does what the Home key does in your IDE: by default it stops at the first nonblank character before it goes to the start of the line. Where a word starts and ends is also the IDE's choice.

A key is named by the character it types, as in Emacs: `M-.`, `M-<`, `M-%` and `C-x (` work on every layout, whether that character needs Shift, AltGr or neither. Do not write the Shift that only types the character. Letters are the lowercase letters, with `S-` for Shift, and `C--` is Ctrl and minus. A key that types no bound character is also tried by its place, so `M-S-,` still means Alt, Shift and the comma key. On macOS, Option changes what a key types, so there a key is read by its place on a us layout. Some desktops keep Alt+Space, so M-SPC may not arrive. Every binding is written with `shadow = true`, so the bound key wins over the IDE's own binding of the same keystroke in the IDE windows; your IDE keymap does not change. The generated `init.kts` carries the line commented out; remove the `//` to turn the keys on.

## Compiled script cache

Ketacs remembers what it compiled: a successful script compile is cached in memory for the session and, through the persistent cache, on disk across IDE restarts, so an unchanged script publishes its commands again without the Kotlin compiler starting. The disk cache lives in the IDE system directory under `ketacs/script-cache/v1`, never in your script root or a project. It holds at most 256 entries and 64 MiB; when it is full, the least recently used entries go first.

Every entry is keyed by the exact source bytes, the script's path relative to the root, the compile classpath and the compiler. Edit the script, move it, change the classpath or upgrade the IDE, and the entry misses and recompiles. A corrupt, truncated or outdated entry counts as a miss and is removed, so a damaged cache can only cost a recompile, never a wrong command, and the trust approval of a script is never replaced by the existence of a cache entry.

The **Reuse compiled script results across IDE restarts** setting under **Settings → Tools → Ketacs** switches the disk cache off, and Ketacs then compiles every script it loads. `scripts-clear-cache` empties both the in-memory and the disk cache; sources and loaded commands stay untouched.

## Project scripts

A project can contribute Ketacs commands from `.ketacs/` below the project root: `init.kts` loads first, then the files init asks for with `load` in call order, then the `.kts` files under `commands/`, then the `.kts` files under `hooks/`, each directory in path order. A project init may call `load("lib/")` to load every `.kts` file of a folder and `load("x.kts")` to load one file; paths are relative to `.ketacs/` and must stay inside it. Files in other folders stay inert unless init loads them. `use(...)` is refused in project scripts: a `use` call in any project file fails the whole project layer with a diagnostic. Project code runs only while all of these conditions hold, and they are checked at every load:

1. **Allow project scripts** is on in the Ketacs settings. Project scripts run with your IDE user's permissions, so this setting is the master decision.
2. The global scripts are enabled and safe mode is off.
3. The IDE reports the project as trusted.
4. You approved the exact snapshot with `scripts-approve-project`, and the snapshot has no problems: a symlinked root, a file left out for size or a read error, or too many files refuse the whole snapshot, so a partial snapshot is never trusted. The snapshot covers the whole `.ketacs/` tree, including the folders init may load, so everything that runs comes from the approved snapshot and no file is ever read from disk outside it.

### Approval

`scripts-approve-project` reads a fresh snapshot, shows its state and the diff of added, changed and removed files, and asks for the inline `y`/`n` confirmation. `y` approves exactly the manifest of the snapshot that was shown and reloads the project layer from that same snapshot. If a file changes on disk between showing the snapshot and answering `y`, the reload sees the changed state and publishes nothing; run the command again after the changes. When the setting is off, the project is not IDE-trusted or the project has no scripts, the command explains why and approves nothing.

Project commands are reachable as `project:<name>` and, while their name is unique, by bare name in that project. A project command named like a global command loses the bare name: the global command keeps winning, and the project command stays reachable as `project:<name>`. Project key bindings follow the same rule: the effective table is the global bindings first plus the project bindings, so a project bind on a globally bound sequence becomes a problem in the diagnostics view and global behavior never changes when you enter a repository, while a project bind on a free sequence works in that project's frames only.

### What invalidates an approval

Editing, adding, renaming or deleting any file in `.ketacs/` invalidates the approval. Ketacs watches the directory, unpublishes the project layer at once and echoes one warning; nothing is ever auto-approved and there is no per-file last-good fallback for project scripts: a compile failure in one file unpublishes the whole project layer and its failures go to the diagnostics view. Re-run `scripts-approve-project` to load the new version.

### Revocation

`scripts-revoke-project` removes the approval record, unpublishes the project layer and removes the project's key bindings; the commands and bindings are gone immediately. A project command invocation that is still running when the layer is unpublished is not stopped halfway and runs to completion, because Ketacs does not forcibly stop arbitrary JVM code; `scripts-disable` cancels every running script invocation, and safe mode (`-Dketacs.safeMode=true`) prevents scripts from evaluating at startup.

Turning **Allow project scripts** off in the settings also unpublishes the layer of every open project, and keeps the approvals. After you turn it on again, `scripts-reload` loads the approved scripts. A load that is still running when you revoke the approval, turn the setting off or disable the scripts stops before the code of the next script.

### Trust is local

Approval records live in the IDE configuration directory in their own file, never in the project, and they are excluded from settings sync. Cloning or copying a repository never carries trust: every IDE profile approves a project separately, and a copied `.ketacs/` directory changes nothing until someone approves it.

## Sharing scripts

Put your `.kts` files in a git repository, and other people can use them:

1. Run `install-scripts` and enter the URL of the repository. Your own git
   downloads it to `packages/<name>/` next to `init.kts`. Nothing in it runs yet.
2. A tab lists the scripts. Answer `v` to open and read them first, `n` to
   remove them again, or `y` to load them.
3. With `y`, Ketacs adds `load("packages/<name>/")` to `init.kts`. That line
   is what makes the scripts run. Remove it to stop using them.

**The scripts run with your permissions, like your own.** Only load scripts
that you have read or from people you trust.

`update-scripts` gets the new version of a package, shows the changes in a tab
and asks before it uses them. Nothing updates by itself. When you changed the
files yourself and git cannot combine both, the update stops and your files
stay as they are.

## Editing scripts in the IDE

Ketacs registers its script definition with the bundled Kotlin plugin whenever that plugin is present; IntelliJ IDEA and Android Studio both bundle it. The registration ships as an optional plugin part, so an IDE without the Kotlin plugin loads Ketacs unchanged and keeps the full runtime support.

With the Kotlin plugin installed, the IDE reads a `.kts` file below the global script root or a project's `.ketacs/` folder, and the library files it opens for you, as a Ketacs script through the supported script definition route: the `ScriptScope` receiver is implicit, `dev.ketacs.api.*` is imported by default, and `command`, the `CommandContext` helpers and their KDoc resolve in the editor. The definition describes the same compilation contract the runtime uses and is loaded from the plugin's `lib/compiler/` and `lib/script-classpath/` jars, so the editor route and the isolated runtime compiler stay independent of each other.

What works:

- `.kts` files in the Ketacs folders open as Kotlin scripts. The Ketacs DSL resolves, and a call to something the DSL does not have is highlighted as an error.
- Every other `.kts` file, such as `build.gradle.kts`, keeps its own script definition: Ketacs claims only the files in its folders.
- The editor reads the script root once at IDE start, so after you choose another root in the settings, restart the IDE for the editor to follow it.
- This also works for scripts outside a project's source roots, such as the global script root.
- Right after a script opens, the IDE prepares its script configuration in the background. Highlighting appears once that is done, usually within seconds.

What does not work:

- The editor's analysis does not replace the runtime compiler. The compiler inside Ketacs stays the authority: a script the editor accepts can still be rejected at load time, and the Ketacs diagnostics tool window shows the compiler's verdict.
- IDEs without the Kotlin plugin get no Ketacs-aware editor support at all.

## DSL reference

A script may register several commands with `command(name, description = "") { … }`. Names use lowercase ASCII kebab-case, start with a letter, allow digits, and are limited to 80 characters. Command bodies are suspend functions with an implicit `CommandContext` receiver.

| API | Use |
|---|---|
| `message(text)` | Show a transient message. |
| `project`, `file`, `hasEditor`, `selection`, `argument`, `prefixArgument` | Read invocation context, any supplied argument and the universal argument. |
| `readString`, `readInt`, `readChoice`, `confirm` | Prompt in the minibuffer, with optional defaults; `readString` also takes advisory `completions` and an argument `history`, and every prompt takes a `help` text that F1 shows while the prompt is open. Escape or C-g cancels the command. |
| `showMenu(name) { … }` | Show a [menu](#menus) and run what the user chooses in it. |
| `documentText()`, `currentLine()`, `caretOffset()` | Read the active document, the line at the tracked caret or the caret offset. |
| `insert`, `replaceSelection`, `replaceRange`, `moveCaret` | Edit at the invocation's tracked target or use explicit UTF-16 offsets. |
| `type(text)` | Type as the user does: the IDE indents new lines and closes brackets. `insert` puts in exactly the text. |
| `edit(label) { … }` | Group synchronous editor mutations into one undo step. |
| `editEachCaret(label) { … }` | Run a block once per caret in document order and apply the recorded edits in one undo step, or nothing. |
| `execute(name, argument)` | Run another registered command in the same invocation context and wait for it. A built-in is done when its prompt closes, and takes no argument. |
| `executeWith(name, answers...)` | Run another command and answer its prompts in order. A prompt without an answer, or one that refuses its answer, asks the user. `confirm` always asks. |
| `executeAction(actionId)` | Dispatch an IDE action by its ID and inspect the dispatch result. The command continues from where the action leaves the text and the caret. |

```kotlin
command("insert-heading", description = "Insert a comment heading") {
    val title = readString("Heading: ", allowEmpty = false)
    insert("// $title\n")
}
```

### Showing more than a message

`output(title)` opens a tab in the Ketacs tool window and returns it to write to. A place written as `path:line` or `path:line:column` becomes a link, and `link` makes one with a text of your own. The focus stays in the editor, and the next run with the same title uses the tab again.

```kotlin
command("list-todos", description = "List the TODOs of this file") {
    val path = file?.path ?: return@command message("No file")
    val todos = output("Todos")
    documentText().lines().forEachIndexed { index, line ->
        if ("TODO" in line) todos.link("${index + 1}: ${line.trim()}\n", path, index + 1)
    }
}
```

### Interactive editor buffers

A command can open its own read-only editor tab. Put this in a loaded script and run `my-tools`. Press Enter on a link, click its text or press g to rebuild the page.

```kotlin
command("my-tools") {
    buffer("*My Tools*") {
        header {
            key("g", "Refresh") { execute("my-tools") }
            key("d", "Diagnostics") { execute("show-diagnostics") }
        }
        content {
            line("Explore Ketacs")
            line()
            link("Read the cookbook") { execute("browse-examples") }
            link("Inspect loaded scripts") { execute("scripts-list") }
            link("Ask for a name") {
                val name = readString("Name: ", default = "World")
                message("Hello, $name!")
            }
        }
    }
}
```

- The opening command builds a snapshot. Use `line` for text and `link` for one actionable line. Reopening the same title replaces its contents. Use a short title without slashes or control characters.
- A header key is one lower-case letter or digit. Give each key a distinct name. The editor reserves q, Escape and C-g for quitting. By default n and p move one line. Keys are local to the focused tab.
- The body of a link or key runs later with a fresh `CommandContext`. Its editor is the read-only tab. Capture data you need from the original editor before calling `buffer`. Prefer small values such as file paths. You can prompt, open a file, run another command or rebuild the buffer.
- Closing the tab releases its actions. Ketacs also closes script-built tabs when their command registry is replaced, for example after reloading or disabling scripts. Run the command again to open the current version.

### Menus

A menu shows a group of commands above the minibuffer, each behind one letter. It is a command like any other, so you can bind a key to it.

```kotlin
menu("cue-menu", description = "Walk through the cues") {
    group("Go to") {
        key("n", "Next cue", "cue-next", stay = true)
        key("p", "Previous cue", "cue-previous", stay = true)
    }
    group("Do") {
        key("f", "Follow", "cue-follow")
        key("c", "Count the lines", enabled = { hasEditor }) {
            message("${documentText().lines().size} lines")
        }
    }
}
bind("C-c n", "cue-menu")
```

- `key` takes the name of a command or an `ide:` action, or a block that works as the body of a command. A key is one character, and a capital letter is that letter with Shift.
- The menu closes when an entry runs. With `stay = true` it stays open, so you can press the key again. An entry that asks for something takes the place of the menu until it is done.
- An entry is gray while `enabled` returns `false` or its command does not exist. `enabled` runs on the thread of the user interface, so only look at things such as `file`, `selection` and `hasEditor` there.
- Escape or C-g closes the menu. The arrow keys and Enter choose an entry too, and so does a click. F1 followed by a key shows the `help` of that entry, or the details of its command.

Options change what the entries do. Their keys start with a `-`:

```kotlin
menu("log-menu", description = "Look at the git log") {
    val all = option("-a", "All branches")
    val count = option("-n", "Commits", 10)
    val author = option("-u", "Author", "")
    group("Log") {
        key("l", "Show") {
            val arguments = buildList {
                addAll(listOf("log", "--oneline", "-n", "${count.value}", "--author=${author.value}"))
                if (all.isOn) add("--all")
            }
            output("Git log").println(git(*arguments.toTypedArray()))
        }
    }
}
```

An option without a value turns on and off, and the entries read `isOn`. One that starts with a number or a text asks for it in the minibuffer, and the entries read `value`. Changing an option keeps the menu open. Ketacs remembers the options until the IDE closes.

`repeat` and macros run the same entry with the same options and don't show the menu. In a script, `executeWith("log-menu", "l -a -n=5")` does that. After entries that stay, end the answers with `"close"`.

The block of `menu` runs when the script loads and again each time the menu opens, so put work in the entries and not next to them. To show a menu from the body of a command, use `showMenu(name) { … }`. Copy the example `git-menu` to start with a menu for git.

### Running programs

`git`, `gradle` and `adb` run in the project and wait for the end:

```kotlin
command("test-and-push", description = "Push when the tests pass") {
    if (!gradle("test").succeeded) return@command message("The tests failed")
    git("push")
    message("Pushed ${git("branch", "--show-current")}")
}
```

`gradle` uses the project's wrapper and shows its output live in a tab. `git` and `adb` return what they printed, and end the command with the program's own message when it fails.

| Function | What it does |
|---|---|
| `runProcess(program, arguments…)` | Runs any program and returns its `exitCode`, `output`, `errorOutput` and `lines`. `directory = …` starts it somewhere else than in the project, and `output = output("Title")` shows the text while it runs. |
| `shell(line)` | Runs a line in the system's shell, for pipes and wildcards. Give text from a file or a prompt to `runProcess` instead, as an argument. |
| `result.orAbort()` | Ends the command with the error message when the program failed. |
| `progress(title) { … }` | Shows a progress bar with a cancel button around any slow work. |

Cancelling the command stops the program.

### Aliases

`alias(name, target, description = "")` registers an ordinary script command named `name` whose body runs `target` with the argument of the invocation. A `target` that starts with `ide:` dispatches the native IDE action whose id is the part after the prefix; any other target runs the registered command named by it. The target is resolved when the alias runs, so a missing or unavailable target is reported then, not when the script loads. Aliases appear in the `M-x` view like any other script command.

```kotlin
alias("reformat", "ide:ReformatCode")
```

### Multi-caret editing

`editEachCaret(label) { … }` runs its block once per caret, in document order,
and only records edits: every run sees the document as it was when the call
started, through `documentText`, `caretOffset`, `selection`, `index` and
`caretCount`. `insert(text)` replaces the caret's selection when it has one
and inserts at the caret otherwise; `replaceSelection(text)` needs a
selection. Only when every run returned are the recorded edits applied, from
the last caret to the first, in one write command named `Ketacs: <label>`,
so the whole group is a single undo step. The application is all or nothing:
an exception in any run, a cancellation, or a caret, selection or document
changed since the invocation applies nothing. Each caret takes at most one
edit, and one caret is a valid case, so a command works the same with and
without multiple carets. The single-caret helpers keep rejecting multiple
carets.

```kotlin
command("uppercase-carets", description = "Uppercase every caret's selection") {
    editEachCaret("Uppercase selections") {
        val selected = selection
        if (selected != null) replaceSelection(selected.uppercase())
    }
}
```

### Selecting many places

`selectAll(spans)` selects several pieces of the file, each with a caret of its
own. The user can then type in all of them at once:

```kotlin
command("select-todos", description = "Select every TODO in this file") {
    val todos = Regex("TODO").findAll(documentText())
        .map { TextSpan(it.range.first, it.range.last + 1) }.toList()
    if (todos.isEmpty()) message("No TODO here") else selectAll(todos)
}
```

These functions find code to select, in every language the IDE knows:

| Function | What it finds in this file |
|---|---|
| `comments()` | The comments |
| `strings()` | The texts of the strings, without quotes |
| `usesAtCaret()` | The declaration and the uses of the name at the caret |
| `symbols()` | The [declarations](#the-code-around-the-caret), with the place of their names |

`select-code` in the standard library offers all of these in one list and
shows the places of the selected row. It looks only in the selection when there
is one. Changing the names of functions this way does not change the code that
calls them, and `usesAtCaret()` does not look in other files. To rename
something everywhere, use `rename-symbol`.

`previewEdit` and `editEachCaret` work on all selections. `selectionSpans()`
tells what they are.

### Showing a choice in the editor

A `Choice` can say which text it is about with `preview`. While its row is
selected, the editor scrolls there and highlights the text, so the user sees
where a choice leads before taking it. The caret does not move, and Escape
scrolls the editor back.

```kotlin
command("goto-todo", description = "Jump to a TODO in this file") {
    val text = documentText()
    val todos = Regex("TODO.*").findAll(text).map { match ->
        val line = text.take(match.range.first).count { it == '\n' } + 1
        val span = TextSpan(match.range.first, match.range.last + 1)
        Choice("$line: ${match.value}", span.start, preview = span)
    }.toList()
    if (todos.isEmpty()) message("No TODO here") else moveCaret(readChoice("TODO: ", todos))
}
```

`occur`, `goto-symbol` and `replace-ask` in the standard library use it. A choice
about several places takes them as a list in `previews`, as `select-code` does.

### Previewing a choice

For anything else than text, give `readChoice` a block. It is called with the
value of the selected row while the user moves through the list, and the prompt
opens on the row of `default`. The command puts back what the block changed, in
a `finally` block, so that a cancelled prompt is covered too:

```kotlin
var chosen = current
try {
    chosen = readChoice("Show: ", choices, default = current) { show(it) }
} finally {
    show(chosen)
}
```

The block runs on the IDE's event dispatch thread, so it must return quickly.
The `load-theme` example uses it to change the IDE theme while you browse the
installed ones. Run `copy-example` to get it.

### Previewing an edit

`previewEdit` asks how to change the selected text and shows in the editor what
the selected row would make of it: the old text crossed out, with the new text
next to it. The file does not change until Enter, which makes the change as one
undo step. Escape leaves the text alone.

```kotlin
command("change-case", description = "Change the case of the selection") {
    if (selectionSpans().isEmpty()) {
        message("Nothing is selected")
        return@command
    }
    previewEdit("Change case: ") {
        option("UPPERCASE") { it.uppercase() }
        option("lowercase") { it.lowercase() }
    }
}
```

With several carets it changes every selection. For another part of the file,
give a `span`. The bundled example `change-case` has more cases.

`previewReplace` asks for a line of text instead, and shows the changes while
the user types. Its block gets the typed text and returns a `Replacement` for
every place that changes:

```kotlin
command("replace-tabs", description = "Replace the tabs in this file") {
    val tabs = Regex("\t").findAll(documentText())
        .map { TextSpan(it.range.first, it.range.last + 1) }.toList()
    val changes = previewReplace("Replace tabs with: ") { typed ->
        tabs.map { Replacement(it, typed) }
    }
    message("$changes changes")
}
```

An empty span inserts text and an empty text removes it. Replacements must not
overlap. A line above the prompt says how many places change. The editor shows
the first 1,000 of them, and Enter changes all.

Both blocks run in the background, again for every row or every text, so they
must only compute the new text. When the block of `previewReplace` throws an
exception, the prompt shows its message and Enter does not accept the text.
The command stops when the file changed while the prompt was open.

`repeat`, macros and `apply-to-lines` give the same answer again without
showing a prompt. `replace-regex` in the standard library uses
`previewReplace`.

### Cues in the editor

A cue is something a script shows in the editor without changing the text: a
color, a few words or an icon. `showCues(id, cues)` shows a list of them. The
cues replace the ones shown earlier under the same `id`, and an empty list
removes them. They move along with the text and are gone when the editor closes
or scripts are disabled.

| Cue | What it shows |
|---|---|
| `EditorCue.Highlight(span, tooltip, look)` | The text in color. The tooltip is at its stripe next to the scrollbar. |
| `EditorCue.Inline(offset, text, look, command, argument)` | Text inside the line, in front of the character at the offset |
| `EditorCue.LineHint(offset, text, look, command, argument)` | Text after the end of the line |
| `EditorCue.LineAbove(offset, text, look, command, argument)` | Text on a line of its own above the line |
| `EditorCue.Gutter(offset, tooltip, command, argument)` | An icon in the gutter |

The `look` is `CueLook.MATCH`, `CueLook.WARNING` or `CueLook.ERROR`, which
use the colors of your color scheme, or a look of your own. Text without a look
is gray.

```kotlin
val note = CueLook.of {
    background = "#FFF3B0"
    darkBackground = "#4A4220"
    bold = true
}
```

A click on a cue with a `command` runs that command, and the `argument` of the
cue is the `argument` of the command, as with `execute(name, argument)`. A
clicked command with an argument is not added to the command history or to a
macro, because it is about that one cue.

`cue-next` and `cue-previous` move the caret from cue to cue and show what each
one says. They visit the cues of all your scripts. `cue-follow` does what a
click on the cue at the caret does. When there is no such cue, it takes the
cues on the line of the caret, and it asks which one when there are several.
`repeat` after `cue-follow` follows the cue where the caret is then.

The hooks `onFileOpened`, `onAfterSave` and `onTextChanged` have `showCues` and
`documentText` too. This script shows the color in front of every color code,
in every file you open and while you type:

```kotlin
val colorCode = Regex("#[0-9A-Fa-f]{6}\\b")

fun samples(text: String): List<EditorCue> = colorCode.findAll(text).map { code ->
    EditorCue.Inline(code.range.first, "■ ", CueLook.of { foreground = code.value })
}.toList()

onFileOpened("colors") { showCues("colors", samples(documentText())) }
onTextChanged("colors") { showCues("colors", samples(documentText())) }
```

The `color-samples` example of `copy-example` also copies a code when you click
its sample.

Cues that take long to find are better updated when you save:

```kotlin
fun longLines(text: String): List<EditorCue> {
    var start = 0
    return text.lines().mapNotNull { line ->
        val end = start + line.length
        val hint = EditorCue.LineHint(end, "${line.length} characters")
        start = end + 1
        hint.takeIf { line.length > 120 }
    }
}
onFileOpened("long-lines") { showCues("long-lines", longLines(documentText())) }
onAfterSave("long-lines") { showCues("long-lines", longLines(documentText())) }
```

### The code around the caret

`symbols()` lists the classes, functions and other declarations of the file,
for every language that has a Structure view in the IDE. `symbolAtCaret()` is
the innermost one around the caret, and `symbolsAtCaret()` gives all of them
from the outside in.

```kotlin
command("copy-test-filter", description = "Show the Gradle filter for the test at the caret") {
    val names = symbolsAtCaret().map { it.name }
    if (names.isEmpty()) message("No test here") else message("--tests '*${names.joinToString(".")}'")
}
```

A symbol has a `name`, a `kind` such as `class` or `function`, the `span` of
its text and the `nameOffset`. The words for the kinds differ between
languages. For more than this, use the [native API](#native-ide-api-advanced).

### Prompt completions and argument history

`readString` takes two optional parameters for the prompt. `completions`
are advisory candidate rows: they are matched and ranked like `readChoice`
labels, Tab completes like the palette, and Enter takes the selected row
when the typed text matches it by the ranking rules, otherwise the typed
text as is, so free text that matches no row is always accepted. `history`
names an argument history: M-p and M-n browse earlier answers given
under the same key, newest first, and every accepted non-blank answer is
recorded under it; blank answers and cancelled prompts are not recorded.
Answers are kept per key, at most 50 per key, and a duplicate answer moves
to the front. The `history-clear` command clears the argument histories too.

```kotlin
command("insert-author", description = "Insert an author line") {
    val name = readString("Name: ", completions = listOf("Ada", "Grace"), history = "authors")
    insert("// author: $name\n")
}
```

Every prompt also takes a `help` text. F1 while the prompt is open shows it in the command details dialog, under the prompt text as its title; without a `help` text, F1 shows the details of the command that runs the prompt, so F1 never leaves a prompt without help. The prompt stays open and keeps its input either way.

### Universal argument

`command` takes an optional `acceptsPrefixArgument` flag that opts the command
into the universal argument, and the body reads the argument from
`prefixArgument`:

```kotlin
command("insert-spaces", description = "Insert spaces at the caret", acceptsPrefixArgument = true) {
    insert(" ".repeat(prefixArgument ?: 4))
}
```

`prefixArgument` is the universal argument the command was invoked with, or
`null` when none was given. Only a command that declared
`acceptsPrefixArgument = true` ever runs with one. The `universal-argument`
built-in gives the next command a numeric argument: it switches the minibuffer
to a stroke capture prompt that shows `C-u ` and the argument, which starts at
4. Digits replace the default with an explicit number, a leading `-` negates
it, Backspace removes the last typed character and the `universal-argument`
stroke itself multiplies the argument by 4, so `C-u C-u` is 16. Any other
stroke starts a key sequence, and a complete binding runs its command with the
argument; Enter opens the command palette on the same invocation. A command
that did not declare `acceptsPrefixArgument`, a built-in or an IDE action does
not run and echoes that it takes no prefix argument. Nothing ever repeats.

The built-in has no default key binding. Bind it where you want it, for
example `bind("C-u", "universal-argument")`. While the argument prompt is open
it captures every stroke, so `C-u` builds the argument instead of running the
IDE action your keymap may bind to it.

For signatures, prompt options and editor preconditions, read the KDoc of `ScriptScope` (registration) and `CommandContext` (command bodies) in the IDE: both resolve from any script when the Kotlin plugin is installed.

## Native IDE API (advanced)

For work the portable DSL does not cover, a command body can reach the real
IntelliJ types through `ide`, which is imported by default like the rest of
the authoring API. The surface has two calls, both declared in
`dev.ketacs.nativeapi`:

- `ide.read { … }` runs the block inside a platform read action and returns
  its value. The block sees `project`, `editor`, `virtualFile` and `psiFile`.
- `ide.writeCommand("label") { … }` runs the block on the event dispatch
  thread inside one write command named `Ketacs: label`, which makes the
  whole block a single undo step.

```kotlin
command("document-length") {
    val length = ide.read { editor?.document?.textLength ?: -1 }
    message("Document length: $length")
}
```

**Threading.** Both calls run on the command's background coroutine. A
`read` block never runs on the event dispatch thread and a `writeCommand`
block always does; neither block may suspend. The scope and every native
object it exposes are valid only during the call: touching them after the
block returned or threw, or from another thread, fails with an
`IllegalStateException`. A closed or disposed project aborts the call with a
`CommandAbortException`.

**Restarts.** The platform cancels and restarts a `read` block when a write
action is pending, so a read block may run more than once and must not have
side effects. Return a value from `read` and act on it after the call instead
of editing from inside it.

**No retention.** Do not keep a scope, an `Editor`, a `Document` or any other
native object past the block that produced it. The invocation may finish and
the document may be gone by the next one.

**Interplay with the portable helpers.** A native write changes the document
stamp, so a later portable mutation in the same command, such as `insert`,
aborts with `The document changed since the command started; run it again`
instead of editing an ambiguous position. Use the native surface or the
portable helpers for one command's edits, not both against stale state.

**Compatibility risk.** The core DSL remains the recommended portable
surface. Native API users assume additional compatibility responsibility:
the surface exposes real IntelliJ types and no binary compatibility promise
is made beyond its own signatures, so an IDE upgrade can break a script that
uses it. Such a break shows as a normal compile or run failure on the next
load.

```kotlin
command("upper-document") {
    ide.writeCommand("upper") {
        val document = editor?.document ?: return@writeCommand
        document.setText(document.text.uppercase())
    }
}
```

## Key bindings

Scripts declare key bindings with `bind` and `unbind`, in any script and most naturally in `init.kts`:

```kotlin
bind("M-i h", "insert-heading")
bind("M-i C-s", "format-and-save")
unbind("M-i h")
```

The examples start with `M-i` because the default keymap leaves it free. `C-c` and `C-x` are Copy and Cut there, so a binding on them stays inactive unless you add `shadow = true`, and then the key no longer copies or cuts.

### How keys are written

Ketacs writes its keys the way Emacs does, in scripts, on screen and in this documentation:

| Written | Press |
|---|---|
| `C-g` | Ctrl and G |
| `M-x` | Alt and X (Option and X on macOS) |
| `S-TAB` | Shift and Tab |
| `D-k` | Command and K, on macOS |
| `C-x C-s` | Ctrl and X, then Ctrl and S |

A key written like Ctrl+Z belongs to the IDE, not to Ketacs. A key without a modifier is an ordinary word in a sentence, such as Enter or Escape, and has a short name in a script and in a combination, such as `RET` or `M-RET`.

A sequence is a whitespace-separated list of at most four strokes; named keys include `RET`, `TAB`, `ESC`, `SPC`, `DEL`, the arrow keys and `F1` to `F24`. The first stroke must carry `C`, `M` or `D`, or be `ESC` or a function key, so ordinary typing is never captured.

### When bindings are active

Bindings are published with the reload that loads them, in load plan order: init first, then the files init loads in the order of the `load` calls. A sequence that is already bound to another command keeps that earlier binding, and the conflicting `bind` becomes a warning in the diagnostics view located at its file. `unbind` removes a binding from the script layer and never removes a native IDE shortcut. A binding may precede the command it targets.

Run `list-keybindings` in a file to open **\*Ketacs Bindings\***. The first view shows the keys that work in that file, including its active modes. The columns give the key, command and source. Warnings below the table explain rejected bindings.

- Use n and p or the arrow keys to move. Enter describes the command without running it. Press q in help to come back.
- Press e to open the declaring script. Ketacs looks for the literal key or feature name. For generated bindings it may only find the command or the file.
- Press / to filter any column, ignoring case. Submit an empty filter to clear it.
- Press a to include bindings from other modes. Inactive rows are marked. Unknown commands and ambiguous keys also have markers.
- Reloading scripts updates the open table automatically. Press q, Escape or C-g to return to the original editor.

**The keys are active.** The first stroke of every published binding is installed as a shortcut on the project frame, and your keymap is never written to. Pressing a first stroke runs a single-stroke binding at once, or, for a longer sequence, echoes the pending prefix such as `C-x …` and collects the next strokes in a temporary dispatcher. The prefix ends on the timeout, on `C-g` or `ESC`, or when the frame loses focus. After the hint delay a pending prefix shows its continuations as a list below the pending line: one row per continuation with the stroke, the command name and its description dimmed when it has one, and `…` for the continuations that need more strokes, ordered by stroke. Pressing `C-h` while a prefix is pending shows the list at once, unless the prefix binds `C-h` itself, which then runs as usual. The list never takes focus and disappears with the prefix.

A first stroke that your keymap already binds to an IDE action is reported in the diagnostics view as `C-x is used by IDE action(s) X, Y; the binding is inactive`, and the binding stays inactive so the IDE shortcut keeps working. `bind` takes a per-binding opt in, `shadow`: `bind("M-x", "execute-command", shadow = true)` installs the binding over the keymap action even when the setting is off, so enabling scripts makes the key open Ketacs at once. When a stroke is installed over keymap owners because of `shadow = true`, Ketacs records one INFO diagnostic `C-x now runs execute-command in Ketacs (was: Copy)`, which you can read in the diagnostics view. The IDE keymap itself is not changed: removing the line or setting `shadow = false` gives the key back to the IDE after a reload. Turn on **Allow key bindings to shadow IDE shortcuts** in the Ketacs settings to install every colliding binding anyway; its shortcut then takes precedence over the IDE action. The **Key prefix timeout (ms)** setting, from 500 to 10000, controls how long a pending prefix waits for the next stroke. The **Key prefix hint delay (ms)** setting, from 0 to 10000, controls how long a pending prefix waits before the continuation list appears; 0 shows the list at once.

**The IDE shows the keys that work.** While your bindings are active, the menus and tooltips of the IDE leave out a shortcut that a Ketacs binding took over, and they show your key for an IDE action you bound, such as `C-b` for `ide:EditorLeft`. Settings and other dialogs show your own keymap, because Ketacs keys do not work there, and a change you make in **Settings → Keymap** goes into your own keymap. This covers the global bindings. The bindings of a mode or a project work only in some places, so they do not change what the IDE shows.

Run `describe-key` to learn which command a key sequence runs without running it: the prompt captures your strokes and echoes what the sequence runs. A Ketacs binding echoes `<sequence> runs <command>: <description>`, dropping the description part when the command has none. An IDE shortcut echoes `<sequence> runs <action text> (ide:<actionId>): <action description>`, where the text and description are the ones the palette shows for the action, and dropping the description part when the action has none or its description equals the text. A Ketacs binding on a sequence your keymap also binds echoes its Ketacs line followed by ` (shadows ide:<actionId>)`. A binding that is inactive because the IDE uses its first stroke echoes `<sequence> is bound to <command>, but the binding is inactive: the IDE uses <stroke> for ide:<actionId>`. A sequence that is a prefix, or that starts a two-stroke IDE shortcut of your keymap, waits for more strokes with the key prefix timeout, and a stroke that is both a complete IDE shortcut and the first stroke of another one reports the complete one at once, the shortcut IntelliJ runs. An unbound sequence echoes that it is not bound. The help buffer also shows the binding and links to the command. After the echo, F1 opens the same details popup `describe-command` shows for the described command, Ketacs or `ide:`, and the echo line keeps its usual lifetime. Escape or C-g cancels without a trace, and afterwards it closes the details popup or hides the echo line. In the details popup your key bindings for moving the caret, setting the mark and copying work too, such as `C-n`, `C-SPC` and `M-w`, key sequences included.

## Context-specific bindings

A mode binds keys only where it applies. Declare it with `mode` and one or more selectors, and bind inside its scope:

```kotlin
command("count-words") {
    val words = documentText().split(Regex("\\s+")).count { it.isNotEmpty() }
    message("$words words")
}
mode("txt-mode", whenExtension = "txt") {
    bind("M-i w", "count-words")
}
```

The three selectors match the invocation that starts a key press: `whenLanguage` matches the language id of the file, such as `kotlin` or `JAVA`, ignoring case; `whenExtension` matches the file extension without a leading dot; and `whenEditor` requires or forbids the invocation to start from an editor. Every selector is optional, but at least one must be given, and a mode without a selector never applies. The first stroke of every mode binding is installed as a shortcut just like a global binding, so the mode works wherever the IDE can deliver the press.

**Precedence.** Where a mode applies, its bindings outrank the project and the global layer: mode over project over global. Outside the mode the key is not bound and the IDE keeps its own action for it, so a mode stroke does nothing outside its mode.

**Ambiguity.** When two active modes bind the same sequence to different commands, or when a binding of one mode is a proper prefix of a binding of another mode, the sequence is ambiguous: Ketacs binds neither it nor its conflicting partners, not even the project or global binding, instead of choosing silently. Pressing the first stroke of such a sequence echoes `C-c t is bound differently by mode-one and mode-two`, and the diagnostics view records one warning per publication.

## Styles

Give the minibuffer other colors with one line in `init.kts`:

```kotlin
theme(Themes.ocean)
```

The themes are `Themes.amber`, `Themes.ocean` and `Themes.orchid`. Each has colors for light and for dark IDE themes.

Change the look of one part with `style`. Emacs calls this a face.

```kotlin
style(minibuffer.prompt) {
    foreground = "#3574F0"
    darkForeground = "#6B9BFA"
    bold = true
}
```

| Part | What it is |
|---|---|
| `minibuffer.prompt` | the prompt in front of the text you type, such as `M-x` |
| `minibuffer.candidates` | the names in the list, and the background of the list |
| `minibuffer.selection` | the selected row, which has one text color |
| `minibuffer.match` | the characters of a name that match what you typed |
| `minibuffer.details` | the description behind a name |
| `minibuffer.keys` | the keys of a command, behind its name |

| Property | Sets |
|---|---|
| `foreground` | the text color, written as `#RRGGBB` |
| `darkForeground` | the text color in dark themes; without it, `foreground` applies there too |
| `background` | the color behind the text, for `candidates`, `selection` and `match` |
| `darkBackground` | that color in dark themes; without it, `background` applies there too |
| `bold` | whether the text is bold, except for `selection` |

A theme of your own is a set of `style` calls. A `style` call after `theme` changes a part of it:

```kotlin
val mine = Theme {
    style(minibuffer.prompt) { bold = true }
    style(minibuffer.selection) { background = "#DDEEFF" }
}
theme(mine)
```

Each property is optional, and what you leave out keeps the look of the IDE theme. When several scripts set the same property, the last one loaded wins: init first, then the files it loads. A change shows the next time the prompt opens after a reload, and removing the call brings the theme's look back.

An invalid color becomes a warning in the diagnostics view, and the rest of your scripts load as usual. Project scripts cannot change styles, because the prompt belongs to the whole IDE.

## Minibuffer options

`style` changes how the minibuffer looks, and `minibuffer` changes how it behaves. To hide the line above the status bar while you don't use it, put this in `init.kts`:

```kotlin
minibuffer {
    autoHide = true
}
```

The editor then gets the space of the line. Prompts and messages still appear in the same place and cover the bottom of the editor while they are shown. You can't click a hidden line, so open the minibuffer with its shortcut or with **Tools → Execute Command**.

The change applies as soon as the scripts reload, and removing the call brings the line back. The line also stays visible while scripts are off. When several scripts set `autoHide`, the last one loaded wins, as with styles. Project scripts cannot change these options.

## Hooks

A hook runs your code when something happens in the IDE. Register hooks in a script init loads, for example one under `hooks/` (any script a command can live in works):

```kotlin
onProjectOpened("greet-project") {
    message("Opened $projectName")
}
onFileOpened("note-file") {
    message("Opened $fileName")
}
onAfterSave("note-save") {
    message("Saved $filePath")
}
onFilesChanged("note-change") {
    message("Changed ${fileNames.joinToString()}")
}
```

| Function | Runs | Receiver offers |
|---|---|---|
| `onProjectOpened(id) { }` | after an opened project's scripts are ready | `projectName`, `projectPath`, `message`, `executeAction` |
| `onFileOpened(id) { }` | after the IDE opened a file | `projectName`, `fileName`, `filePath`, `message`, `executeAction` |
| `onAfterSave(id) { }` | after a file is saved in the IDE | `projectName`, `fileName`, `filePath`, `message`, `executeAction` |
| `onTextChanged(id) { }` | shortly after the text of an open file changed | `projectName`, `fileName`, `filePath`, `message`, `executeAction` |
| `onFilesChanged(id) { }` | after project files changed on disk | `projectName`, `fileNames`, `filePaths`, `message`, `executeAction` |
| `onBuildFinished(id) { }` | after a build of the IDE ended, such as Build Project | `projectName`, `succeeded`, `message`, `executeAction` |
| `onRunFinished(id) { }` | after a run configuration ended: a program, tests or a Gradle task | `projectName`, `runName`, `exitCode`, `succeeded`, `message`, `executeAction` |
| `onBranchChanged(id) { }` | after another git branch was checked out, in the IDE or in a terminal | `projectName`, `branch`, `previousBranch`, `message`, `executeAction` |
| `onTimer(id, seconds = 60) { }` | every so many seconds, in every open project | `projectName`, `message`, `executeAction` |

Every hook can also run a program in the project with `runProcess`:

```kotlin
onBranchChanged("update-submodules") {
    runProcess("git", "submodule", "update", "--init")
    message("Now on $branch")
}
```

The `id` follows the command name rules and must be unique for its event within the script. A hook body may suspend but cannot prompt. Hooks run in the background, so a slow hook never blocks the IDE. Saves that arrive in a burst are collapsed into one run within 300 ms. A hook that fails three times in a row is turned off until its script loads again, and every failure is recorded in the diagnostics view. Reloading a script replaces its hooks, so a hook never runs twice for one event, and disabling scripts removes them all. Project scripts can register hooks too. They only see events of their own project.

`onTextChanged` waits until the changes pause for 300 ms, so it does not run for every key you press. When you type on while it runs, its `showCues` does nothing and the hook runs once more for the new text. A hook that changes the text of its own file, for example with `executeAction`, starts itself again.

`onFilesChanged` also sees changes made by other programs, such as a `git checkout`, and the files need not be open. It runs when the IDE notices the change, which is often when you switch back to its window. Changes that arrive together are one run, and `fileNames` and `filePaths` hold all of them. Files outside the project content, such as build output, and deleted files are not reported. Changes made while the hook runs start another run afterwards, so a hook that writes project files on every run keeps starting itself.

`executeAction(actionId)` runs a native IDE action in the project's window and returns the same result as in a command. The action gets the project but no editor or file, so it can't act on the file of the event.

### Example: sync Gradle when a build file changes

```kotlin
// Android Studio can also sync by itself: look for "Project Sync mode" and
// "Auto-Sync Projects" in its settings. Try those first.
onFilesChanged("gradle-auto-sync") {
    val buildFiles = setOf(
        "build.gradle.kts",
        "libs.versions.toml",
    )
    if (fileNames.any { it in buildFiles }) {
        val result = executeAction("Android.SyncProject")
        if (result != ActionDispatchResult.Dispatched) {
            message("Gradle sync did not start: $result")
        }
    }
}
```

Run `copy-example` and pick `gradle-auto-sync` to get this script. It is a hook, so it adds no command to run: it works as soon as it is loaded. A change to both files gives one sync. `Android.SyncProject` is the action of Android Studio, other IDEs need a different action id.

## Troubleshooting

Run `show-diagnostics` to open **\*Ketacs Diagnostics\***, newest first. Move between entries with n and p. Press Enter to visit a reported location, w to copy the full message, or g to reload scripts. New messages arrive without moving you off the entry you are reading. The log includes earlier runs. Press v for the tool window where you can clear it, or q to return to your file.

| Symptom | What to check |
|---|---|
| Command missing after saving | Check the selected root, its approval, and auto-reload. Use `scripts-reload` when auto-reload is off. Loadable files end in `.kts`; only the root's `init.kts` runs by itself, and other files run when init loads them. |
| **Reload failed** and an old command still runs | Open **Ketacs** in the tool-window bar or run `show-diagnostics`. Select the error to open its source and compiler-reported position. Fix the issue and save. A failed edit leaves that file's last working generation active when one exists. |
| **Loaded without the parts that have errors** | `init.kts` has an error and there is no earlier version to keep, as after an IDE start. Everything in it that has no error works. Ketacs leaves out each top-level statement with an error, and the statements that need it. When the code of `init.kts` throws, what comes after that line is missing too. Select the errors in the **Ketacs** tool window to fix them. |
| Command name is reserved | The name belongs to a built-in that scripts cannot replace, see [Replacing a built-in](#replacing-a-built-in). Choose another name. |
| Duplicate command name | Choose a new name or edit the existing command. Check the starter file and other scripts for a second registration. |
| Editor shows unresolved Ketacs functions | Use the Ketacs tool window to confirm whether the runtime compiler accepted the script. Ketacs-aware resolution needs the IDE's bundled Kotlin plugin; see [Editing scripts in the IDE](#editing-scripts-in-the-ide). |
| Editor shows unresolved Java or IDE classes, such as `javax.swing`, but the script runs | The IDE has no JDK registered. Add one in File \| Project Structure \| SDKs. If the errors stay, run File \| Invalidate Caches. |
| Editor command reports unavailable context | Invoke it from the intended editor. Editor DSL operations require a live editor with one caret, and mutations need a writable document. |

To try broken-script recovery, change `insert("TODO: ")` to `insert(missingValue)` and save. Open the diagnostics entry for `missingValue`, then invoke `insert-todo` from a writable editor to confirm the previous definition remains active. Restore the string literal and save again.

## Compatibility

The primary target is IntelliJ IDEA 2026.2 (build IU-262.8665.258). The secondary target is Android Studio Rabbit 3 (build AI-262.10968.63). The plugin targets IntelliJ Platform 262 and the IDE's Java 25 runtime. Writing a command requires no Gradle project. See [Editing scripts in the IDE](#editing-scripts-in-the-ide) for what the Kotlin editor support covers.

**Settings → Tools → Ketacs** also controls the visible candidate count, whether command history persists across restarts (the commands, never their answers), and whether compiler warnings and informational messages appear in diagnostics. Errors remain visible with verbose diagnostics off.

### Keyboard compatibility

Key bindings match the character a key types, so `C-c a` follows the letter
your layout puts on a key, and punctuation keys work the same way. In the minibuffer input, characters typed
with the AltGr combination now reach the input on every platform. Windows
reports AltGr as Ctrl+Alt, and the key handler accepts that combination, so
`@`, `{`, `[`, `\` and `|` type on AltGr layouts. On macOS the Option key
types its characters (`Option+P` is `π`), and `M-p` and `M-n` keep their
prompt-history meaning without inserting the character the same press types.

Key bindings do not work inside modal dialogs, and opening one cancels a
pending prefix.

Ketacs is tested in IntelliJ IDEA and Android Studio on Linux X11, with US and
Belgian AZERTY keys. Windows, macOS, other layouts and IdeaVim are not tested
yet. The [beta page](beta.md) lists what else is not verified.
