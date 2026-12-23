# Installing Ketacs

Ketacs needs an IDE based on IntelliJ Platform 2026.2 (build 262) or later,
such as IntelliJ IDEA 2026.2. It brings its own Kotlin compiler, so there is
nothing else to install.

## Install

1. In the IDE open **Settings → Plugins**, choose the gear menu, **Install
   Plugin from Disk...**, and select `Ketacs.zip`. Do not unpack it.
   Restart when asked.
2. Open **Tools → Execute Command** to open the minibuffer at the bottom of
   the window.
3. Run `enable-scripts` and approve the script folder if you trust its
   contents. Scripts run with your own permissions, so they stay off until
   you approve them.
4. Run `tutorial` for a guided tour, or continue with the
   [authoring guide](authoring.md).

## Uninstall

Uninstall Ketacs under **Settings → Plugins**. Your scripts stay where they
are. To empty the compiled script cache too, run `clear-script-cache`
before you uninstall.

## Where it is verified

| IDE | Build | Platform |
|---|---|---|
| IntelliJ IDEA 2026.2 | IU-262.8665.258 | Linux, X11, 100% and 200% scale, windowed and fullscreen |
| Android Studio Rabbit 3 | AI-262.10968.63 | Linux, X11 |

The [beta page](beta.md) lists what is not verified yet.
