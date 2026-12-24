#!/bin/sh
# Starts LeTrain with the Java runtime beside it. Extra Java options go in
# LETRAIN_JAVA_OPTS.
self=$0
while [ -L "$self" ]; do
  link=$(readlink "$self")
  case $link in
    /*) self=$link ;;
    *) self=$(dirname "$self")/$link ;;
  esac
done
lib=$(cd "$(dirname "$self")" && pwd)/lib
exec "$lib/runtime/bin/java" -Djava.awt.headless=true -XX:+UseSerialGC $LETRAIN_JAVA_OPTS -jar "$lib/letrain.jar" "$@"
