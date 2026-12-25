#!/bin/sh
# Runs inside a distribution's container: is its headless Java enough for the
# package without a runtime? /work has the package (small), the probe's class,
# asciiverse/ and Python's pyte.
#   check-distribution.sh "command that installs Java and Python"
sh -c "$1" >/tmp/install.log 2>&1 || { tail -20 /tmp/install.log; exit 1; }
java=$(command -v java || ls -d /usr/lib/jvm/*/bin/java | head -n 1)
modules=$("$java" --list-modules)
for m in java.base java.desktop java.naming java.prefs java.sql jdk.unsupported; do
  echo "$modules" | grep "^$m@" || echo "$m: NOT LISTED"
done
# a default device that needs no hardware
printf 'pcm.!default { type null }\nctl.!default { type null }\n' > /etc/asound.conf
"$java" -cp /work JavaProbe
cd /tmp && PATH=$(dirname "$java"):$PATH PYTHONPATH=/work/python LANG=C.UTF-8 \
  python3 -u /work/asciiverse/check.py /work/small/letrain > /tmp/check.log 2>&1
code=$?
grep -aE '^ok|FAILED' /tmp/check.log
exit $code
