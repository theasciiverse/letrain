# Changes from upstream

This is the Asciiverse packaging of
[LeTrain](https://github.com/antoniovazquezaraujo/LeTrain) by Antonio Vazquez
Araujo, a railway simulator in letters (Java, Lanterna, Apache License 2.0,
`LICENSE`), in its terminal edition. Upstream is the `upstream` remote; this
build is v1.0.0-beta.7 (7f7ba33f, October 24, 2026).

**Work in progress (December 24, 2026): the changes below are written but have
never been compiled or run.** The machine had no Java compiler and no Maven.

## Code

- **Always in the terminal** (`TerminalView.java`): Lanterna could open a
  Swing window; it is told to use the text terminal, and the window's font and
  close button code is gone.
- **State folder** (`StateFolder.java`, new; `EconomyManager.java`,
  `TerminalView.java`): save and scenario dialogs open in
  `$XDG_STATE_HOME/letrain/saves` (default `~/.local/state/letrain/saves`;
  Windows `%LOCALAPPDATA%\letrain\saves`). `letrain.cfg` is read from beside the
  program, then from the state folder, then from the working directory, later
  ones winning; "save as defaults" writes to the state folder.
- **Session log** (`logback.xml`): nothing by default instead of
  `~/.LeTrain.log`; `LOG_LEVEL=info letrain 2>letrain.log` writes one.

## Packaging

- Upstream's workflows are removed on this branch: its release workflow starts
  on tags like ours and publishes to itch.io.

## The recipe for Java titles (so far)

- Upstream's `launcher-terminal/pom.xml` makes a fat jar and a `jlink` runtime
  with java.base, java.desktop, java.naming, java.prefs, java.sql and
  jdk.unsupported. `java.desktop` stays: `javax.sound.sampled` is part of it.
- The sounds decide the size. All of `core` and `soundscape` as WAV: 186 MB,
  165 MB compressed. As mono at 44.1 kHz: 121 MB compressed. As mono at
  22 kHz: 61 MB compressed. The runtime comes on top.
- Still to measure: runtime size, archive size, startup time.

## Open questions

- Sound licenses: `soundscape/.../CREDITS.md` marks `field/birds-01.wav` and
  `sky/wind-altitude-01.wav` as "license to confirm", and the files in
  `core/src/main/resources/sound` have no credits at all.
- Windows: Lanterna's console support has to be tried in a real console.
