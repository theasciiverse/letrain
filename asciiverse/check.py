"""Plays a minute of LeTrain: a new world, keys, laying track, a new window size,
saving, quitting.

    python3 check.py PATH/TO/letrain [ANOTHER/letrain]

With two, the second loads what the first saved.
The saves go to a scratch folder. Needs what play.py needs.
"""
import os
import pathlib
import re
import sys
import tempfile
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from play import WINDOWS, Play

home = tempfile.mkdtemp()
env = {"HOME": home, "LOCALAPPDATA": home, "XDG_STATE_HOME": "" if WINDOWS else home}
begin = time.time()
g = Play([os.path.abspath(sys.argv[1])], env=env)
g.wait(r"v1\.0\.0", 60)
print(f"ok: title after {time.time() - begin:.1f} s")
g.send("\r")
g.wait(r"< New >")
g.send("\r")
g.wait(r"Seed:")
g.send("1984")
g.wait(r"Seed: +1984 ")
g.send("\x1bs")                    # Alt+S: Start
g.wait(r"Pos:0,0")
g.send("\x1b[1;2A")                # Shift+Up lays track, after a turn if need be
g.send("\x1b[1;2A")
g.send("\x1b[1;2A")
position = g.wait(r"Pos:(?!0,0)-?\d+,-?\d+")[0]
g.resize(120, 36)
g.wait(r"\[X\]")
if not any(len(line) > 110 for line in g.text().splitlines()):
    g.fail("the new size is not in use")
print("ok: size")
g.send(":")
g.send("save first")
g.send("\r", 1.5)
if not (pathlib.Path(home) / "letrain" / "saves" / "first.json").is_file():
    g.fail("no saves/first.json")
print("ok: saved")
g.send("\x1b", 1)                  # Escape alone: the menu
g.wait(r"< Quit >")
for _ in range(4):
    g.send("\x1b[B")
g.send("\r", 1)
if code := g.exit(15):
    g.fail(f"exit code {code}")
print("ok: quit", flush=True)

if len(sys.argv) > 2:
    g = Play([os.path.abspath(sys.argv[2])], env=env)
    g.wait(r"v1\.0\.0", 60)
    g.send("\r")
    g.wait(r"< New >")
    g.send("\r")
    g.wait(r"Seed:")
    g.send("\x1bs")                # any world, to have the console
    g.wait(r"Pos:0,0")
    g.send(":")
    g.send("load first")
    g.send("\r", 1.5)
    g.wait(re.escape(position))
    print("ok: loaded by the other", flush=True)
    g.stop()
os._exit(0)
