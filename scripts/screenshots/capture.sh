#!/bin/bash
# Captures the README screenshots from the example app's showcase scenes.
#
#   scripts/screenshots/capture.sh <out_dir>
#
# Needs Metro running (yarn example start), the debug example app installed on:
#   IOS26  simulator UDID, iPhone 17 Pro on iOS 26
#   IOS18  simulator UDID, iPhone 16 Pro on iOS 18
#   ANDROID adb serial of a Pixel 9 emulator (adb reverse tcp:8081 tcp:8081 done)
# and axe (brew install cameroncooke/axe/axe) for the simulator taps.
# Each shot opens the showcase from the bench, then long-presses the Lisbon album so its
# menu is open. APPEARANCES and PLATFORMS narrow a run, e.g. PLATFORMS=android.
set -euo pipefail

OUT=${1:?usage: capture.sh <out_dir>}
SCENES=${SCENES:-albums}
APPEARANCES=${APPEARANCES:-light dark}
PLATFORMS=${PLATFORMS:-ios26 ios18 android}
BUNDLE=contextmenu.example
mkdir -p "$OUT"

ios_status_bar() {
  xcrun simctl status_bar "$1" override --time 9:41 --dataNetwork wifi --wifiMode active \
    --wifiBars 3 --cellularMode active --cellularBars 4 --operatorName '' \
    --batteryState discharging --batteryLevel 100
}

android_demo() {
  local a=(adb -s "$ANDROID" shell)
  "${a[@]}" settings put global sysui_demo_allowed 1
  demo() { "${a[@]}" am broadcast -a com.android.systemui.demo -e command "$@" >/dev/null; }
  demo enter
  demo clock -e hhmm 0941
  demo battery -e level 100 -e plugged false
  demo network -e mobile hide
  demo network -e wifi show -e level 4 -e fully true
  demo notifications -e visible false
}

ios_shot() { # udid platform scene appearance
  xcrun simctl ui "$1" appearance "$4"
  xcrun simctl terminate "$1" "$BUNDLE" 2>/dev/null || true
  xcrun simctl launch "$1" "$BUNDLE" >/dev/null
  sleep 7
  axe tap --id "showcase-$3" --udid "$1" >/dev/null
  sleep 5 # the Unsplash photos loading
  local frame
  frame=$(axe describe-ui --udid "$1" | python3 -c '
import json, sys
def walk(n):
    if isinstance(n, dict):
        if n.get("AXUniqueId") == "showcase-lisbon":
            f = n["frame"]; print(f["x"] + f["width"] / 2, f["y"] + f["height"] * 0.4); sys.exit()
        for v in n.values(): walk(v)
    elif isinstance(n, list):
        for v in n: walk(v)
walk(json.load(sys.stdin))')
  [ -n "$frame" ] || { echo "showcase-lisbon not found on $2" >&2; exit 1; }
  read -r x y <<<"$frame"
  axe touch -x "$x" -y "$y" --down --up --delay 1.2 --udid "$1" >/dev/null
  sleep 2 # the menu animating in
  xcrun simctl io "$1" screenshot --type=png "$OUT/$2-$3-$4.png" >/dev/null 2>&1
  echo "$OUT/$2-$3-$4.png"
}

android_bounds() { # resource-id -> "x0 y0 x1 y1"
  local bounds='' try
  for try in 1 2 3 4 5; do # the dump fails while the activity is still settling
    adb -s "$ANDROID" shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
    bounds=$(adb -s "$ANDROID" exec-out cat /sdcard/ui.xml | grep -o "resource-id=\"$1\"[^>]*bounds=\"[^\"]*\"" |
      sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\1 \2 \3 \4/' || true)
    [ -n "$bounds" ] && break
    sleep 2
  done
  [ -n "$bounds" ] || { echo "$1 not found on Android" >&2; exit 1; }
  echo "$bounds"
}

android_shot() { # scene appearance
  local a=(adb -s "$ANDROID")
  "${a[@]}" shell cmd uimode night "$([ "$2" = dark ] && echo yes || echo no)" >/dev/null
  sleep 2 # night mode recreates running activities
  "${a[@]}" shell am force-stop "$BUNDLE"
  "${a[@]}" shell am start -n "$BUNDLE/.MainActivity" >/dev/null
  sleep 7
  read -r x0 y0 x1 y1 <<<"$(android_bounds "showcase-$1")"
  "${a[@]}" shell input tap $(((x0 + x1) / 2)) $(((y0 + y1) / 2))
  sleep 5 # the Unsplash photos loading
  read -r x0 y0 x1 y1 <<<"$(android_bounds showcase-lisbon)"
  local x=$(((x0 + x1) / 2)) y=$((y0 + (y1 - y0) * 2 / 5))
  "${a[@]}" shell input swipe $x $y $x $y 1000 # a long press, where the menu opens
  sleep 2
  "${a[@]}" exec-out screencap -p >"$OUT/android-$1-$2.png"
  echo "$OUT/android-$1-$2.png"
}

ios_status_bar "$IOS26"
ios_status_bar "$IOS18"
android_demo
for appearance in $APPEARANCES; do
  for scene in $SCENES; do
    if [[ " $PLATFORMS " == *" ios26 "* ]]; then ios_shot "$IOS26" ios26 "$scene" "$appearance"; fi
    if [[ " $PLATFORMS " == *" ios18 "* ]]; then ios_shot "$IOS18" ios18 "$scene" "$appearance"; fi
    if [[ " $PLATFORMS " == *" android "* ]]; then android_shot "$scene" "$appearance"; fi
  done
done
