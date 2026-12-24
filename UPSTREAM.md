# For upstream

What could go back to
[antoniovazquezaraujo/LeTrain](https://github.com/antoniovazquezaraujo/LeTrain).
Nothing has been sent; David decides.

1. The sounds as Ogg Vorbis (`SoundFiles.java`): 165 MB of WAV becomes 17 MB
   in the download, with the same lengths, rates and channels.
2. Console `save`, `load`, `export` and `import` with a bare name use one fixed
   folder instead of wherever the game was started.
3. "Ambient audio disabled" goes to the log; on stderr it lands on the screen.
4. A question: who made the train sounds in `core/src/main/resources/sound`,
   and `field/birds-01.wav` and `sky/wind-altitude-01.wav`, which `CREDITS.md`
   marks "license to confirm"?
