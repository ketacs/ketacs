# Ketacs 0.6 beta

Ketacs adds a keyboard-first command line to JetBrains IDEs and lets you
write your own commands in Kotlin script files that load without a
restart. This page is for beta testers: what to try, what is known not to
work yet, and how to report what you find. [Install Ketacs](install.md)
first.

## What to try

Start with the [authoring guide](authoring.md). A good first hour:

1. **The palette.** Open it, type part of a name, use the arrows, Enter,
   Tab completion and F1 on a row. The palette opens on `M-x` and lists
   Ketacs commands plus the IDE actions you ran recently. Pressing the
   shortcut that opened the palette again cycles the view through `M-x`,
   `M-x ide` (every IDE action) and `M-x all`, and typing `ide:` jumps
   straight to the IDE view.
   When your query matches IDE actions the view hides, one dim line above
   the list tells you how many match and which key shows them.
2. **Your first command.** Run `scripts-enable`, approve the script root,
   then `create-command`. Only the root's `init.kts` runs by itself, the
   generated init explains the model in comments and turns on the features,
   whose folders load with them, so save the file and run the command; edit
   it and run it again without a restart.
3. **A macro as Kotlin.** Put `use(standardCommands)` in `init.kts` and run
   `macro-start`. Edit a line, watch the Macro tab write the code, make
   a text interactive and save the macro with a key. Then select some lines
   and try `apply-to-lines` with the new command.
4. **What you did before.** M-RET (Alt+Enter) in `history-list` changes,
   saves or binds an earlier command, `explain-last-action` shows the Kotlin for a
   click in the IDE, and `save-last-command` keeps what you tried with
   `eval-expression`.
5. **Prompts.** Write a command that calls `readString`, `readChoice`,
   `readInt` or `confirm`. Try `completions`, `history` (M-p and M-n)
   and `help` (F1 in the prompt).
6. **Key bindings.** `bind("M-i h", "hello")` in a script. Press `M-i` and
   wait for the list of continuations. Use `describe-key` and
   `list-keybindings`.
7. **Modes.** Bind keys only for one language or file extension with
   `mode(...)`.
8. **Hooks.** `onFileOpened`, `onAfterSave`, `onFilesChanged` and
   `onProjectOpened`.
9. **Multiple carets and the universal argument.** `editEachCaret` edits at
   every caret as one undo step. Bind `C-u` to `universal-argument` and
   give a command declared with `acceptsPrefixArgument = true` a number.
10. **Project scripts.** Put commands in `.ketacs/` of a project and
   approve them with `scripts-approve-project`.
11. **The native API.** `ide.read { }` and `ide.writeCommand { }` give a
   command the real IntelliJ objects when the portable API is not enough.
12. **See an edit first.** Run `replace-regex` in a file you know and watch
   the changes while you type. Run `select-code`, choose the function names
   and type.
13. **A menu of your own.** Run `copy-example`, choose `git-menu` and run the
   new command. Then add an entry to it, see
   [Menus](authoring.md#menus).
14. **Cues.** Copy the example `color-samples`, type a color code such as
   `#3574F0` and click the sample in front of it.

## Known limitations

- **Platforms.** Windows, macOS and Wayland are not verified yet. Nothing
  is meant to be Linux only, but no check has run there.
- **Keyboards.** Keys are matched by the character they type, checked with
  Belgian AZERTY key events on Linux (X11 and Wayland). Other layouts and
  IdeaVim are not verified. On macOS, Option hides the typed character, so
  punctuation keys with M- follow the us layout there.
  The minibuffer types AltGr characters on Windows and Option characters on
  macOS, and M-p and M-n keep their history meaning on macOS; unit tests
  simulate both platforms, but no Windows or macOS machine has run the checks.
- **Android projects.** Android Studio is verified with a plain project;
  a project that needs a Gradle sync is not.
- **Closed projects.** After a project closes, the IDE's shared indexes
  keep the `Project` object reachable. Ketacs releases its own
  commands and script classes.
- **Scripts run with your permissions.** Approve only script roots and
  project scripts you have read. Approval is local to your IDE profile.
- **The API can still change** before 1.0. Commands written for the beta
  may need small edits later; the changes will be listed.

## Reporting problems and ideas

Ketacs sends nothing by itself: no telemetry, no automatic crash reports, no
network calls of its own. (`install-scripts` and `update-scripts` run your
git to download scripts, only when you run them.) Feedback comes only from
what you choose to send.

When the IDE shows an error in Ketacs, **Report to the Ketacs Team** in the
error dialog opens a new GitHub issue in your browser, with the versions and
the stack trace filled in. Read it before you submit it: issues are public.

Write to [support@ketacs.dev](mailto:support@ketacs.dev) and include:

- the IDE name and build (**Help → About**), your OS and window system;
- what you did, what you expected and what happened;
- the script, reduced to the smallest version that still shows it;
- the diagnostics: run `show-diagnostics` and use its **Copy** button. Read
  it before you send it, because it contains paths from your machine.

Ideas are welcome too. Describe the task you want to do, not only the
feature you imagine.
