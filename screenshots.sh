#!/bin/bash
# Takes the screenshots in public/img from the gallery app, in the MP02 layout.
# Needs one device or emulator with a 320x240 screen (e.g. an AVD with hw.lcd.width=320, hw.lcd.height=240,
# hw.lcd.density=240) and the mp02-ui gallery installed (in mp02-ui: ./build.sh && adb install -r build/mp02-ui-demo.apk)
# Usage: ./screenshots.sh [name …]   (only the shots named, e.g. ./screenshots.sh chat player)
set -euo pipefail
cd "$(dirname "$0")"
OUT=public/img
APP=de.quorploop.mp02.ui.demo/.Galerie
mkdir -p "$OUT"

[ "$(adb shell wm size | tr -d '\r' | awk '{print $NF}')" = 320x240 ] || { echo "the screen is not 320x240" >&2; exit 1; }
adb shell touch /data/local/tmp/mp02_satz   # the MP02 layout on any device

# shot <name> <index in the gallery menu (R.array.demos)> [key codes after opening it; sN waits N seconds]
# or: shot <name> <index> now   (at once, before a long selected title starts to scroll)
ONLY=" $* "
shot() {
  local name=$1 index=$2; shift 2
  [ "$ONLY" = "  " ] || [[ $ONLY == *" $name "* ]] || return 0
  adb shell am start -S -W -n "$APP" >/dev/null
  sleep 1.5
  for _ in $(seq 1 "$index"); do adb shell input keyevent DPAD_DOWN; done
  sleep 0.6
  adb shell input keyevent DPAD_CENTER
  if [ "${1:-}" = now ]; then sleep 0.7; adb exec-out screencap -p > "$OUT/$name.png"; echo "$OUT/$name.png"; return; fi
  sleep 1.2
  for k in "$@"; do
    case $k in s*) sleep "${k#s}" ;; *) adb shell input keyevent "$k"; sleep 0.5 ;; esac
  done
  sleep 0.8
  adb exec-out screencap -p > "$OUT/$name.png"
  echo "$OUT/$name.png"
}

shot calls 1
shot title 3
shot separator 6
shot values 5
shot form 21 DPAD_CENTER DPAD_UP
shot text 7
shot question 8
shot status 9 DPAD_CENTER
shot busy 10
shot big 11
shot event 12
shot idle 13
shot headsup 14
shot progress 15
shot dots 16
shot badges 19
shot colors 20
shot digits 22
shot code 23
shot chat 24
shot map 25 s3
shot volume 26
shot reply 27
shot playlist 28
shot player 28 DPAD_CENTER
shot guidance 30 s3
shot heading 30 s3 DPAD_CENTER s2
shot crosshair 30 s3 DPAD_CENTER DPAD_CENTER s2
shot steps 31 now
shot signals 32
adb shell am force-stop "${APP%/*}"
