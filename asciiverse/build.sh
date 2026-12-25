#!/bin/sh
# Builds LeTrain's terminal edition for the Asciiverse catalog.
#   asciiverse/build.sh jar      out/letrain.jar, the same for every platform:
#                                Maven, then the sounds become Ogg Vorbis.
#                                Needs a JDK (17 or newer), Maven and ffmpeg.
#   asciiverse/build.sh stage    stage/: the launcher, the jar and a small Java
#                                runtime for the machine this runs on. Needs a
#                                JDK 21 or newer (jlink) and out/letrain.jar;
#                                on Windows also clang, for letrain.exe.
#   asciiverse/build.sh small    stage-java/: the same without the runtime, for
#                                Linux and macOS with a Java 17 or newer of
#                                their own. Needs only out/letrain.jar.
set -eu
cd "$(dirname "$0")/.."
root=$PWD

build_jar() {
  mvn -q -B -DskipTests -Dexec.skip=true -pl launcher-terminal -am package
  rm -rf out && mkdir -p out/jar
  (cd out/jar && "${JAVA_HOME:+$JAVA_HOME/bin/}jar" xf \
    "$root"/launcher-terminal/target/*-jar-with-dependencies.jar)
  cd out/jar
  # the names stay .wav: SoundFiles.java looks at the content
  find sound sounds -name '*.wav' | xargs -P "$(getconf _NPROCESSORS_ONLN)" -I{} sh -c '
    ffmpeg -v error -y -i "$1" -map_metadata -1 -c:a libvorbis -q:a 5 "$1.ogg" &&
    mv "$1.ogg" "$1"' sh {}
  # only the Swing window and the lab used these
  rm -rf fonts sound/*.bak letrain/lab
  "${JAVA_HOME:+$JAVA_HOME/bin/}jar" cfe ../letrain.jar letrain.LeTrainTerminal .
  cd "$root" && rm -rf out/jar
  ls -l out/letrain.jar
}

copy_texts() {
  cp LICENSE README.md PATCHES.md asciiverse/THIRD-PARTY.md "$1/"
  cp soundscape/src/main/resources/sounds/CREDITS.md "$1/SOUND-CREDITS.md"
}

build_stage() {
  rm -rf stage && mkdir -p stage/lib
  # java.desktop has javax.sound.sampled; the rest is upstream's list
  "${JAVA_HOME:+$JAVA_HOME/bin/}jlink" \
    --add-modules java.base,java.desktop,java.naming,java.prefs,java.sql,jdk.unsupported \
    --strip-debug --no-man-pages --no-header-files --compress zip-6 \
    --output stage/lib/runtime
  cp out/letrain.jar letrain.cfg stage/lib/
  case $(uname -s) in
    MINGW* | MSYS*)  # the C library linked in: nothing to install
      clang -O2 -Wall -D_CRT_SECURE_NO_WARNINGS -fms-runtime-lib=static \
        -o stage/letrain.exe asciiverse/letrain.c ;;
    *) cp asciiverse/letrain.sh stage/letrain && chmod 755 stage/letrain ;;
  esac
  copy_texts stage
  # a class archive halves the startup; without it everything still works
  stage/lib/runtime/bin/java -Xshare:dump >/dev/null 2>&1 || true
  du -sh stage stage/lib/runtime
}

build_small() {
  rm -rf stage-java && mkdir -p stage-java/lib
  cp out/letrain.jar letrain.cfg stage-java/lib/
  cp asciiverse/letrain-java.sh stage-java/letrain && chmod 755 stage-java/letrain
  copy_texts stage-java
  # its copy has no paragraph about a runtime
  awk 'BEGIN { RS = ""; ORS = "\n\n" } !/^`lib\/runtime`/' \
    asciiverse/THIRD-PARTY.md | sed '$d' > stage-java/THIRD-PARTY.md
  du -sh stage-java
}

"build_$1"
