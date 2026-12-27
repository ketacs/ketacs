# Contributing to the Ketacs library

## Reporting a problem

Open an issue and include:

- the IDE name and build (**Help → About**), your OS and window system
- what you did, what you expected and what happened
- the script, reduced to the smallest version that still shows it
- the diagnostics: run `show-diagnostics` and use its **Copy** button. Read
  it before you paste it, because it contains paths from your machine.

## Changing a library command

You can try a change without building anything:

1. Run `copy-std`, choose the command and change your copy. Your copy wins
   over the library version while it exists, see the
   [authoring guide](docs/authoring.md#reading-and-changing-library-commands).
2. Use it for a while, also with an empty file, a read-only file and undo.
3. Make the same change in `std/` here and open a pull request that says
   what it does and why.

Open an issue first for a new command or a change of the API. The standard
library stays small, and a command that suits only some people is better
shared as a script of your own.

Do not copy or translate code from GNU Emacs or its packages. They are under
the GPL, which does not fit the license of this library. Writing a command
that behaves like the one in Emacs is fine.

## Changing the documentation

The pages of [docs.ketacs.dev](https://docs.ketacs.dev) are the Markdown
files in `docs/`. For a small correction, use the edit button on the page.
To see a larger change before you send it:

```
python3 -m venv .venv
.venv/bin/pip install -r requirements-docs.txt
.venv/bin/zensical build --strict
```

Then open `site/index.html` in your browser. While you are writing,
`zensical serve` is handier: it shows every change as soon as you save it.

A new page also needs a line under `nav` in `mkdocs.yml`. Every pull request
is checked with `zensical build --strict`, which refuses broken links.

### Writing about keys

These rules hold for the documentation, the tutorial, the comments in the
API and the texts on screen:

1. Write a key of Ketacs the way Emacs does: `M-x`, `C-g`, `C-x C-s`.
2. Write a key of the IDE the way the IDE does: Ctrl+Z. The notation then
   also tells whose key it is.
3. A key without a modifier is a word in a sentence: Enter, Tab, Escape. Use
   `RET`, `TAB` and `ESC` in code and in a combination: `M-RET`, `S-TAB`.
4. Give both the first time a page uses a combination with `M-`, because few
   people know that one: "press `M-x` (Alt+X)".

The reader finds the notation in the
[authoring guide](docs/authoring.md#how-keys-are-written).

## What happens to a pull request

This repository is where the library is developed. An accepted pull request
is merged here, and the plugin picks it up in one of its next releases. The
engine lives in a private repository that uses this one, so a change that
also needs work in the engine can take longer.

## Sign your work

Contributions come in under the [Apache License 2.0](LICENSE) and ship with
the plugin, whose engine is closed source. You keep your copyright. Confirm
that you may contribute the change, as described in the
[Developer Certificate of Origin](https://developercertificate.org/), by
adding a line with your name and email address to each commit:

```
Signed-off-by: Your Name <you@example.com>
```

`git commit -s` adds it for you.
