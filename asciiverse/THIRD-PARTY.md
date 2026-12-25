# What is inside

LeTrain is under the Apache License 2.0 (`LICENSE`). `lib/letrain.jar` also
holds these libraries, unchanged:

| Library | License | Source |
|---|---|---|
| Lanterna 3.1.5 | LGPL-3.0 | https://github.com/mabe02/lanterna |
| JOrbis and JOgg 0.0.17 | LGPL-2.0 or later | https://github.com/ymnk/jorbis |
| Jackson 2.22.3 | Apache-2.0 | https://github.com/FasterXML/jackson |
| ANTLR 4.13.2, with ANTLR 3 runtime and StringTemplate | BSD-3-Clause | https://github.com/antlr |
| treelayout | BSD-3-Clause | https://github.com/abego/treelayout |
| ICU4J 72.1 | Unicode License (ICU) | https://github.com/unicode-org/icu |
| Logback 1.6.5 | EPL-2.0 or LGPL-2.1 | https://github.com/qos-ch/logback |
| SLF4J 1.7.36 | MIT | https://github.com/qos-ch/slf4j |

Each class sits in the jar as an ordinary file, so any of the libraries can be
replaced by another version. The sounds are credited in `SOUND-CREDITS.md`.

`lib/runtime` is a small Java runtime made with `jlink` from an OpenJDK 25
build (GPL-2.0 with the Classpath Exception; the texts are in
`lib/runtime/legal`): Amazon Corretto on Linux and macOS, source at
https://github.com/corretto/corretto-25, and the Microsoft Build of OpenJDK on
Windows, source at https://github.com/microsoft/openjdk-jdk25u.
