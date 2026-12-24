#!/usr/bin/env python3
"""Plays LeTrain in a tmux pane, for the catalog preview.

  python3 -I asciiverse/drive.py SOCKET SESSION

A new world from seed 1984: lays a loop between a coal field and a town, puts
a train on it, loads, delivers, and lets the evening fall on the way back.
"""
import subprocess
import sys
import time

SOCKET, SESSION = sys.argv[1:3]

def tmux(*args):
    return subprocess.run(["tmux", "-L", SOCKET, *args], capture_output=True, text=True).stdout

def key(name, pause=0.2):
    tmux("send-keys", "-t", SESSION, name)
    time.sleep(pause)

def text(line, delay=0.03):
    step = 1 if delay > 0.1 else 3
    for i in range(0, len(line), step):  # as hex: tmux would keep a plain ;
        tmux("send-keys", "-t", SESSION, "-H", *(f"{ord(c):x}" for c in line[i:i + step]))
        time.sleep(delay)

def order(line, pause=0.4, delay=0.04):
    key(":", 0.2)
    text(line, delay)
    key("Enter", pause)

def main():
    time.sleep(1.5)
    key("Enter", 0.5)
    key("Enter", 0.5)
    text("1984", 0.11)
    key("Enter", 0.7)
    key("M-s", 1.2)
    order("go -7,7; write 43,l,1,l,2,l,1,l,43,l,1,l,2,l,1,l,1;", 0.8)
    order("go -3,7; new st; go 34,7; new st; go -4,7; face e;", 0.6)
    key("t", 0.3)
    for c in "2cL3":  # 2: a coal wagon; 3: the engine's color
        text(c, 0.2)
    key("Enter", 0.4)
    order("train 1 couple backward 1; go 14,7;", 0.3)
    order("train 1 set engine on; train 1 load;", 0.2)
    key("d", 3.8)  # a wagon takes four seconds
    order("train 1 stop at station 2 speed 10; time set 18:50;", 0.2)
    key("d", 8)
    for _ in range(150):  # until it stands at the town
        if "Speed: □□□□□□□□□□ 0 " in tmux("capture-pane", "-p", "-t", SESSION):
            break
        time.sleep(0.2)
    order("train 1 unload;", 0.2)
    key("d", 4)


main()
