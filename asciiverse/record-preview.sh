#!/bin/sh
# Records the 100x30 catalog preview, asciiverse/letrain.cast
# (hub/RECORDING.md): a coal line on seed 1984, played by asciiverse/drive.py.
# asciinema records a tmux pane (own socket, no status line, no user config)
# that drive.py types into. Needs asciinema 3 and tmux.
#   asciiverse/record-preview.sh stage [out.cast]
set -eu
stage=$(cd "$1" && pwd)
here=$(cd "$(dirname "$0")" && pwd)
out=${2:-$here/letrain.cast}
home=$(mktemp -d)
sock=avrec$$
trap 'tmux -L $sock kill-server 2>/dev/null; rm -rf "$home"' EXIT
mkdir "$home/bin" && ln -s "$stage/letrain" "$home/bin/letrain"
cd "$home"  # nothing in the recording names a local path
export HOME="$home" XDG_STATE_HOME="$home/state" PATH="$home/bin:$PATH" \
  USER=player LOGNAME=player TERM=xterm-256color COLORTERM=truecolor LANG=C.UTF-8
tmux -L "$sock" -f /dev/null new-session -d -s rec -x 100 -y 30 letrain \; \
  set -g status off \; set -g escape-time 0 \; set -ga terminal-overrides ",*:Tc"
until tmux -L "$sock" capture-pane -p -t rec | grep -q beta; do sleep 0.2; done
(python3 -I "$here/drive.py" "$sock" rec
 tmux -L "$sock" kill-server) &
drive=$!
asciinema rec --headless --overwrite -q --window-size 100x30 --idle-time-limit 2 \
  --capture-env "TERM,COLORTERM,LANG" --title "LeTrain" \
  --command "tmux -L $sock attach -t rec" "$out" || true
wait "$drive" || true
