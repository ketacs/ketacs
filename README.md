# Ketacs library

*Kotlin scripting, the Emacs way.* [Ketacs](https://ketacs.dev) is a plugin
for JetBrains IDEs that adds a keyboard-first command line, the minibuffer,
and runs commands you write in Kotlin.

This repository holds the open part of Ketacs, and its issue tracker.

| Folder | Contents |
|---|---|
| `api/` | The script API: everything a script can call |
| `std/` | The standard library, the commands that come with Ketacs |
| `examples/` | The example scripts of `copy-example` |
| `tutorial/` | The text of the `help-with-tutorial` command |
| `docs/` | The user documentation of [docs.ketacs.dev](https://docs.ketacs.dev) |

Start with [installing Ketacs](docs/install.md) or the
[authoring guide](docs/authoring.md).

## What is open and what is not

Everything in this repository is open source. The engine of the plugin,
which draws the minibuffer and loads the scripts, is closed source and has
its own license. The beta of Ketacs is free.

Scripts you write are yours, whatever they use from the API.

## Taking part

Bug reports and ideas are welcome for the whole plugin, also for the closed
part. Changes to the files here are welcome as pull requests, see
[CONTRIBUTING.md](CONTRIBUTING.md).

## License

Copyright 2026 Pieter Pareit and contributors. Licensed under the
[Apache License 2.0](LICENSE). The license does not cover the name Ketacs:
a changed version needs a name of its own.

Ketacs is an independent project. It is not affiliated with or endorsed by
JetBrains or Google. JetBrains and IntelliJ IDEA are trademarks of JetBrains
s.r.o. Android Studio is a trademark of Google LLC.
