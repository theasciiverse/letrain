# LeTrain (Asciiverse packaging)

Antonio Vázquez Araujo's railway simulator (Java, Lanterna, Apache-2.0), its
terminal edition, packaged for the Asciiverse catalog (id and command
`letrain`, kind `game`, genre `simulation`). Not our code: keep our changes
small and separate, and list every one in PATCHES.md.

- `upstream` is github.com/antoniovazquezaraujo/LeTrain; ours is branch
  `asciiverse`, `origin` github.com/theasciiverse/letrain. Never push
  upstream's tags.
- Build: `asciiverse/build.sh jar`, then `asciiverse/build.sh stage`; run
  `stage/letrain`. Needs a JDK 21 or newer, Maven and ffmpeg.
- Test: `mvn -Dexec.skip=true -pl launcher-terminal -am test` (about 80 s).
- Release: tag `v<upstream version>-av.<n>` and push it.
- Saves and `letrain.cfg`: `$XDG_STATE_HOME/letrain`. For scripted runs set
  HOME and XDG_STATE_HOME to a scratch folder in the same command.
- Preview: `asciiverse/record-preview.sh stage`.
- Catalog drafts: `asciiverse/letrain.toml` and `.md`, copied to hub.
- Playing it by script: arrows steer, Shift+Up lays track; wagons are gold
  wagons until you press 2 (coal); loading takes four seconds a wagon, and the
  tight bends want speed 2.
