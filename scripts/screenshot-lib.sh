#!/usr/bin/env bash
# Shared helpers for scripts/screenshots.sh. The caller sets DEVICE to "phone" or "wear"; the sample module, its
# application id and the screen checks follow from it.
DEVICE="${DEVICE:-phone}"
if [ "$DEVICE" = wear ]; then MODULE="sample-wear"; else MODULE="sample"; fi
PKG="${PKG:-$(grep -oE 'applicationId = "[^"]+"' "$MODULE/build.gradle.kts" | cut -d'"' -f2)}"
APK="$MODULE/build/outputs/apk/debug/$MODULE-debug.apk"
OUT="docs/screenshots"
mkdir -p "$OUT"

# Scenes log "SCENE_READY <scene>" under this tag once their wheels are laid out and settled.
SCENE_TAG="${SCENE_TAG:-PickerScene}"

install_sample() {
  adb install -r "$APK"
  # A freshly booted emulator often shows "System UI isn't responding" or a launcher ANR.
  adb shell settings put global hide_error_dialogs 1
  adb shell settings put global anr_show_background 0
  if [ "$DEVICE" = wear ]; then
    # Keep the watch awake: no screen timeout and no ambient (always on) mode during captures.
    adb shell svc power stayon true
    adb shell settings put system screen_off_timeout 1800000
    adb shell settings put global ambient_enabled 0 || true
    # The emulator reports a charger, and Wear OS then covers every app with its charging screen.
    adb shell dumpsys battery unplug
    adb shell dumpsys battery set ac 0
    adb shell dumpsys battery set usb 0
    adb shell dumpsys battery set wireless 0 || true
    adb shell dumpsys battery set level 80
    adb shell input keyevent KEYCODE_WAKEUP
  fi
  sleep 20
  dismiss_system_dialogs
  if [ "$DEVICE" = phone ]; then
    # Clean status bar via System UI demo mode, light theme.
    adb shell settings put global sysui_demo_allowed 1
    adb shell am broadcast -a com.android.systemui.demo -e command enter
    adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
    adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
    adb shell am broadcast -a com.android.systemui.demo -e command network -e wifi show -e level 4 -e mobile show -e level 4
    adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
    adb shell cmd uimode night no
  fi
}

sample_in_front() {
  adb shell dumpsys activity activities | grep -E "ResumedActivity" | grep -q "$PKG"
}

fresh_launch() {
  adb shell pm clear "$PKG" > /dev/null
  adb logcat -c || true
  adb shell input keyevent KEYCODE_WAKEUP
  for _ in 1 2 3; do
    adb shell am start -W -n "$PKG/.MainActivity" "$@" > /dev/null
    sleep 3
    sample_in_front && return 0
    # Something system-side (charging screen, watch face) came up on top: go back and launch again.
    adb shell input keyevent KEYCODE_BACK
    adb shell input keyevent KEYCODE_WAKEUP
    sleep 3
  done
}

# Waits until the scene reports that it is laid out. Fails on SCENE_FAILED or after a timeout.
wait_for_scene() {
  local scene="$1" timeout="${2:-90}" log=""
  for _ in $(seq 1 "$timeout"); do
    log="$(adb logcat -d -s "$SCENE_TAG:*" 2> /dev/null || true)"
    if printf '%s' "$log" | grep -q "SCENE_FAILED"; then
      echo "The $scene scene failed:" >&2
      printf '%s\n' "$log" | grep "SCENE_" >&2
      exit 1
    fi
    if printf '%s' "$log" | grep -q "SCENE_READY $scene"; then
      echo "Scene $scene is ready"
      sleep 1
      return 0
    fi
    sleep 1
  done
  echo "The $scene scene did not get ready within ${timeout}s." >&2
  adb logcat -d -t 200 >&2 || true
  exit 1
}

dismiss_system_dialogs() {
  for _ in 1 2 3; do
    if adb shell dumpsys window | grep -qiE "Application Not Responding|isn't responding"; then
      adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS > /dev/null
      adb shell input keyevent KEYCODE_ENTER
      sleep 2
    else
      return 0
    fi
  done
  if adb shell dumpsys window | grep -qiE "Application Not Responding|isn't responding"; then
    echo "A system dialog is still on screen; refusing to capture a broken screenshot." >&2
    exit 1
  fi
}

require_sample_in_front() {
  if ! sample_in_front; then
    echo "The sample is not in front; refusing to capture a broken screenshot." >&2
    adb shell dumpsys activity activities | grep -E "ResumedActivity" >&2 || true
    exit 1
  fi
}

# Fails when the expected text is missing from the screen. A failing UI dump (it happens on busy emulators) only
# warns; the resumed activity and image checks still run.
expect_on_screen() {
  local text="$1" xml=""
  for _ in 1 2 3; do
    if adb shell uiautomator dump /sdcard/window.xml > /dev/null 2>&1; then
      xml="$(adb exec-out cat /sdcard/window.xml)"
      break
    fi
    sleep 2
  done
  if [ -z "$xml" ]; then
    echo "Warning: could not dump the UI to look for \"$text\"." >&2
  elif ! printf '%s' "$xml" | grep -qF "$text"; then
    echo "\"$text\" is not on screen; the scene did not appear." >&2
    exit 1
  fi
}

# Fails on blank, tiny or nearly single colored captures. Watch captures must also be square (round screen).
verify_png() {
  python3 - "$1" "$DEVICE" <<'PY'
import struct, sys, zlib

path, device = sys.argv[1], sys.argv[2]
data = open(path, "rb").read()
if len(data) < 8_000 or data[:8] != b"\x89PNG\r\n\x1a\n":
    sys.exit(f"{path}: not a real screenshot ({len(data)} bytes)")
pos, idat, width, height, color_type = 8, b"", 0, 0, 0
while pos < len(data):
    length, kind = struct.unpack(">I4s", data[pos:pos + 8])
    body = data[pos + 8:pos + 8 + length]
    if kind == b"IHDR":
        width, height, depth, color_type = struct.unpack(">IIBB", body[:10])
        if depth != 8 or color_type not in (2, 6):
            sys.exit(f"{path}: unexpected PNG format (depth {depth}, color type {color_type})")
    elif kind == b"IDAT":
        idat += body
    pos += 12 + length
if width < 300 or height < 300:
    sys.exit(f"{path}: {width}x{height} is too small")
if device == "wear" and abs(width - height) > 2:
    sys.exit(f"{path}: {width}x{height} is not a round watch sized screenshot")
bpp = 4 if color_type == 6 else 3
raw = zlib.decompress(idat)
stride = width * bpp
prev = bytearray(stride)
colors = set()
dark = samples = offset = 0
for y in range(height):
    filter_type = raw[offset]
    line = bytearray(raw[offset + 1:offset + 1 + stride])
    offset += 1 + stride
    if filter_type == 1:
        for i in range(bpp, stride):
            line[i] = (line[i] + line[i - bpp]) & 0xFF
    elif filter_type == 2:
        for i in range(stride):
            line[i] = (line[i] + prev[i]) & 0xFF
    elif filter_type == 3:
        for i in range(stride):
            left = line[i - bpp] if i >= bpp else 0
            line[i] = (line[i] + ((left + prev[i]) >> 1)) & 0xFF
    elif filter_type == 4:
        for i in range(stride):
            a = line[i - bpp] if i >= bpp else 0
            b = prev[i]
            c = prev[i - bpp] if i >= bpp else 0
            p = a + b - c
            pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
            predictor = a if pa <= pb and pa <= pc else (b if pb <= pc else c)
            line[i] = (line[i] + predictor) & 0xFF
    if y % 4 == 0:
        for x in range(0, width, 4):
            r, g, b = line[x * bpp], line[x * bpp + 1], line[x * bpp + 2]
            colors.add((r >> 3, g >> 3, b >> 3))
            samples += 1
            if r + g + b < 30:
                dark += 1
    prev = line
if len(colors) < 24:
    sys.exit(f"{path}: only {len(colors)} distinct colors, the screen looks blank")
if dark / samples > 0.6:
    sys.exit(f"{path}: {dark * 100 // samples}% of the screen is black")
print(f"{path}: {width}x{height}, {len(colors)} colors, looks fine")
PY
}

# capture <name> <text that must be on screen>
capture() {
  local name="$1" expected="$2"
  dismiss_system_dialogs
  require_sample_in_front
  expect_on_screen "$expected"
  adb exec-out screencap -p > "${OUT:?}/${name:?}.png"
  if ! verify_png "${OUT:?}/${name:?}.png"; then
    rm -f "${OUT:?}/${name:?}.png"
    exit 1
  fi
  echo "Captured $name"
}
