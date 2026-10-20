#!/usr/bin/env bash
# Captures README screenshots of the samples on a running emulator.
#
#   bash scripts/screenshots.sh phone   # pixel_7: phone-time, phone-date, phone-number
#   bash scripts/screenshots.sh wear    # wearos_large_round: wear-number, wear-time
#
# Each sample opens one screen from the `scene` extra with fixed, generic demo values (a UI library; no live data)
# and logs SCENE_READY once its wheels are laid out. A scene that does not get ready, a missing title, a sample that
# is not in front or a blank capture fails the run.
set -euo pipefail
DEVICE="${1:-phone}"
export DEVICE
source "$(dirname "$0")/screenshot-lib.sh"

# Text each scene must show; the capture fails without it.
expected_text() {
  case "$1" in
    time) if [ "$DEVICE" = wear ]; then echo "Alarm"; else echo "Wake-up alarm"; fi ;;
    date) echo "Pick a date" ;;
    number) if [ "$DEVICE" = wear ]; then echo "Laps"; else echo "Body weight"; fi ;;
  esac
}

install_sample
if [ "$DEVICE" = wear ]; then
  scenes="number time"
else
  scenes="time date number"
fi
for scene in $scenes; do
  fresh_launch --es scene "$scene"
  wait_for_scene "$scene"
  capture "$DEVICE-$scene" "$(expected_text "$scene")"
done
