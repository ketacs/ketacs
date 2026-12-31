# Ketacs: Kotlin scripting, the Emacs way

Ketacs adds a keyboard-first command line, the minibuffer, to the bottom of
your JetBrains IDE. Run any command by name, and write your own in Kotlin
files that load when you save them, without a restart.

![The minibuffer: an M-x prompt with a list of commands above it, each with its source and a description](assets/minibuffer.png){ .minibuffer }

[Install Ketacs](install.md){ .md-button .md-button--primary }
[Write a command](authoring.md#quickstart){ .md-button }

## Your first minute

[![Watch the video on YouTube: make your IDE your own, the first minute with Ketacs](assets/first-minute.jpg)](https://youtu.be/f44vGZn1zNg)

Run a first command, set up Ketacs with `open-init` and write a command with a
key of its own. You don't need to know Emacs, and its keys are there if you
want them.

## Show it once, keep the command

[![Watch the video on YouTube: record a macro, keep it as a Kotlin command](assets/macro-to-command.jpg)](https://youtu.be/tqh7DB5zQZY)

Do an edit once while Ketacs records it, and keep it as a Kotlin command with a
key of its own. The video shows how in 90 seconds, and
[Recording a macro](authoring.md#recording-a-macro) explains every step.

## A command is a few lines of Kotlin

<video src="assets/demo.mp4" controls muted playsinline preload="metadata" width="100%"
  aria-label="Writing a command in Kotlin, running it with its key, changing one word and running it again"></video>

```kotlin
command("insert-todo", "Insert a TODO marker") {
    insert("TODO: ")
}
bind("M-i", "insert-todo")
```

Save the file, and `insert-todo` is in the minibuffer and on its key. The
insertion is one undo step.

## Find your way

| You want to | Read |
|---|---|
| install or remove the plugin | [Installing Ketacs](install.md) |
| write your first command | [Quickstart](authoring.md#quickstart) |
| see the commands that come with Ketacs | [Standard library](authoring.md#standard-library) |
| turn what you do into a command | [Recording a macro](authoring.md#recording-a-macro) |
| use Emacs keys | [`use(emacsKeys)`](authoring.md#useemacskeys) |
| bind your own keys | [Key bindings](authoring.md#key-bindings) |
| run code when a file opens, is saved or changes on disk | [Hooks](authoring.md#hooks) |
| keep commands with a project | [Project scripts](authoring.md#project-scripts) |
| fix a script that does not load | [Troubleshooting](authoring.md#troubleshooting) |
| test the beta or report a problem | [Ketacs 0.5 beta](beta.md) |

Inside the IDE, run `tutorial-start` for a guided tour. Run `browse-examples` for a [Kotlin cookbook](authoring.md#browse-examples), including how to [build an interactive buffer](authoring.md#interactive-editor-buffers).

## Before you turn scripts on

Scripts run with your own permissions, so they stay off until you approve
them. Read [script trust](authoring.md#script-trust-and-portability) first.
Ketacs has no telemetry and makes no network calls of its own. The command
`install-scripts` runs your git to download scripts, only when you run it.

The script API, the standard library and this documentation are
[open source](https://github.com/ketacs/ketacs).

## Disclaimer

Ketacs is beta software, provided as is and without warranty. Keep your work
under version control or backed up, and review scripts before you approve
them. The license agreement that comes with the plugin has the full terms.

Ketacs is an independent project. It is not affiliated with or endorsed by
JetBrains or Google. JetBrains and IntelliJ IDEA are trademarks of JetBrains
s.r.o. Android Studio is a trademark of Google LLC.
