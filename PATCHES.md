# Changes from upstream

This is the Asciiverse packaging of
[LeTrain](https://github.com/antoniovazquezaraujo/LeTrain) by Antonio Vazquez
Araujo, a railway simulator in letters (Java, Lanterna, Apache License 2.0,
`LICENSE`), in its terminal edition. Upstream is the `upstream` remote; this
build is v1.0.0-beta.7 (7f7ba33f, October 24, 2026).

## Code

- **Always in the terminal** (`TerminalView.java`): Lanterna could open a
  Swing window; it is told to use the text terminal, and the window's font and
  close button code is gone.
- **State folder** (`StateFolder.java`, new; `EconomyManager.java`,
  `TerminalView.java`): save and scenario dialogs open in
  `$XDG_STATE_HOME/letrain/saves` (default `~/.local/state/letrain/saves`;
  Windows `%LOCALAPPDATA%\letrain\saves`). `letrain.cfg` is read from beside the
  program, then from the state folder, then from the working directory, later
  ones winning; "save as defaults" writes to the state folder. A bare name
  after the console's `save`, `load`, `export` or `import` is a file in `saves`
  too (`PlayerCommandExecutor.java`); it was one in the current folder.
- **Windows** (`LauncherTerminal.java`, new; `TerminalView.java`;
  `asciiverse/letrain.c`, new): Lanterna has no Windows console support, and
  Java cannot set the console up. `letrain.exe` does it: VT mode, keys to the
  game through a pipe, window sizes the same way, and the console restored at
  the end.
- **Sounds as Ogg Vorbis** (`SoundFiles.java`, new; `SampleLoader.java`,
  `AudioSample.java`; JOrbis as a new dependency): the build turns the WAV
  files into Ogg Vorbis, quality 5, under their old names, and the game looks
  at the content. Lengths, sample rates and channels are the same in all 79.
- **Session log** (`logback.xml`): nothing by default instead of
  `~/.LeTrain.log`; `LOG_LEVEL=info letrain 2>letrain.log` writes one.
  "Ambient audio disabled" goes there too (`LeTrainTerminal.java`).

## Packaging

- Upstream's workflows are removed on this branch: its release workflow starts
  on tags like ours and publishes to itch.io.
- `asciiverse/build.sh` (new): one jar for every platform, and per platform a
  folder with the launcher, the jar and a small Java runtime. The jar leaves
  out the fonts of the Swing window, a backup file and the palette lab.
- `asciiverse/letrain.sh` (new): the launcher.
- **A package without Java**, `letrain-java.tar.gz` (`asciiverse/build.sh
  small`, `asciiverse/letrain-java.sh`, new): for Linux and macOS with a Java 17
  or newer, less than half the size of the others, which stay as they are.
- `asciiverse/THIRD-PARTY.md` (new): libraries, their licenses and sources; in
  the archives, with the sound credits.
- `.github/workflows/asciiverse-release.yml` (new): runs upstream's tests,
  builds the jar once and the archives for Linux (glibc), macOS and Windows,
  x86-64 and ARM64, plus SHA256SUMS, on a `*-av.*` tag.
  Java comes from Amazon Corretto 25, and for Windows from Microsoft's build
  (Corretto has none for Windows on ARM64):
  Adoptium's download service (Temurin) was offline on 2026-12-25, so
  v1.0.0-beta.7-av.1 is a tag without a release; av.2 is the first.
- `.github/workflows/asciiverse-smoke.yml`, `asciiverse/smoke-local.py` (new):
  hub's smoke test against this repo's own release.
- `asciiverse/check.py`, `asciiverse/play.py` (new): plays the game for a short
  while in a pseudo-terminal (keys, track, a new window size, saving,
  quitting); the release workflow runs it on both Windows machines.
- `.github/workflows/asciiverse-java.yml`, `asciiverse/check-distribution.sh`,
  `asciiverse/JavaProbe.java` (new): test the package without Java, with
  several Javas, with none, and with the headless ones of Fedora, Arch and
  Debian.
- `asciiverse/record-preview.sh`, `asciiverse/drive.py` (new): the preview.
- `asciiverse/letrain.toml`, `.md`, `.cast` (new): the catalog manifest, store
  page and preview.
- `CLAUDE.md`, `PATCHES.md`, `UPSTREAM.md` (new): notes.

## The recipe for Java titles

- One jar is the same everywhere, so build it once; only the runtime differs.
- `jlink` makes the runtime on the platform it is for: 60 to 70 MB with
  java.base, java.desktop, java.naming, java.prefs, java.sql and
  jdk.unsupported. `java.desktop` stays: `javax.sound.sampled` is part of it.
- Linux runtimes are glibc, so the targets are `*-unknown-linux-gnu`.
- A class archive (`java -Xshare:dump`) and the serial collector keep the start
  short: two and a half seconds to the title here, one of them for the sounds.
- Sounds decide the size: 165 MB as WAV, 17 MB as Ogg Vorbis. The archive is
  78 MB.
- On Windows av starts an `.exe`, and Java has no raw console: a small C launcher
  does both jobs (`asciiverse/letrain.c` with `LauncherTerminal.java`).
- `-Djava.awt.headless=true`, or Java looks for a display.
- Two packages. The full one (`<id>-<target>`) has its own runtime and works
  everywhere. The small one (`<id>-java.tar.gz`) has the same jar and a launcher
  that takes the first Java that runs and is new enough: `$JAVA_HOME`, on macOS
  the one `/usr/libexec/java_home` names, then `java` on `PATH` (on macOS never
  `/usr/bin/java`, which opens a dialog when there is no Java). av picks the
  package once, when it installs or updates; the launcher only checks the
  version. A save made with one loads in the other.
- `--list-modules` does not say everything: Arch's headless Java names
  `java.desktop` but has no `lib/libjsound.so`, so there is no sound. Look for
  that file in `java.home` too.
