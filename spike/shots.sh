#!/usr/bin/env bash
set -u

cd "$(dirname "${BASH_SOURCE[0]}")"
mkdir -p shots

adb wait-for-device

waited=0
while [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != "1" ]]; do
  if (( waited >= 120 )); then
    echo "ERROR: emulator did not finish booting within 120s" >&2
    exit 1
  fi
  sleep 2
  waited=$((waited + 2))
done

adb shell wm size 1344x2992
adb shell wm density 480

size_out="$(adb shell wm size | tr -d '\r')"
printf 'wm size:\n%s\n' "$size_out"
density_out="$(adb shell wm density | tr -d '\r')"
printf 'wm density:\n%s\n' "$density_out"

size_wh="$(printf '%s\n' "$size_out" | sed -n 's/.*Override size: *\([0-9][0-9]*\)x\([0-9][0-9]*\).*/\1 \2/p' | head -n1)"
if [[ -z "$size_wh" ]]; then
  size_wh="$(printf '%s\n' "$size_out" | sed -n 's/.*Physical size: *\([0-9][0-9]*\)x\([0-9][0-9]*\).*/\1 \2/p' | head -n1)"
fi
SW=""
SH=""
if [[ -n "$size_wh" ]]; then
  read -r SW SH <<< "$size_wh"
fi
SW="${SW:-1344}"
SH="${SH:-2992}"

dens="$(printf '%s\n' "$density_out" | sed -n 's/.*Override density: *\([0-9][0-9]*\).*/\1/p' | head -n1)"
if [[ -z "$dens" ]]; then
  dens="$(printf '%s\n' "$density_out" | sed -n 's/.*Physical density: *\([0-9][0-9]*\).*/\1/p' | head -n1)"
fi
DENS="${dens:-480}"

printf 'Using SW=%s SH=%s DENS=%s\n' "$SW" "$SH" "$DENS"

ARR_FAIL=0
SC_FAIL=0
ASSERT_FAIL=0

# Screen geometry (all integer math on SW/SH/DENS).
IS=$(( SW * 155 / 1000 ))
CP=$(( SW * 229 / 1000 ))
RP=$(( SW * 247 / 1000 ))
GL=$(( (SW - (3 * CP + IS)) / 2 ))
FT=$(( SW * 214 / 1000 ))
DOCKTOP=$(( SH - SW * 345 / 1000 ))

PY="$(command -v python3 || command -v python)"

dp() { echo $(( $1 * DENS / 160 )); }

place_xy() {
  local p="$1"
  local x=$(( GL + (p % 4) * CP + IS / 2 ))
  local y=$(( FT + (2 + p / 4) * RP + IS / 2 ))
  echo "$x $y"
}

dump_ui() {
  local attempt out
  for attempt in 1 2 3; do
    out="$(adb shell uiautomator dump /sdcard/ui.xml 2>&1 || true)"
    if printf '%s' "$out" | grep -q 'dumped'; then
      break
    fi
    if (( attempt < 3 )); then
      sleep 1
    fi
  done
  adb exec-out cat /sdcard/ui.xml > shots/ui.xml
}

UQ_PY="$(cat <<'PYEOF'
import sys, re
import xml.etree.ElementTree as ET

path = sys.argv[1]
mode = sys.argv[2]
args = sys.argv[3:]

BOUNDS = re.compile(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]')

try:
    nodes = list(ET.parse(path).getroot().iter('node'))
except Exception:
    nodes = []

def bounds(n):
    m = BOUNDS.search(n.get('bounds', ''))
    if not m:
        return None
    return tuple(map(int, m.groups()))

def text_of(n):
    return n.get('text', '') or ''

def desc_of(n):
    return n.get('content-desc', '') or ''

if mode == 'center':
    needle = args[0]
    for n in nodes:
        if text_of(n) == needle or desc_of(n) == needle:
            b = bounds(n)
            if b:
                x1, y1, x2, y2 = b
                print((x1 + x2) // 2, (y1 + y2) // 2)
            break
elif mode == 'has':
    needle = args[0]
    print(1 if any(text_of(n) == needle or desc_of(n) == needle for n in nodes) else 0)
elif mode == 'hasprefix':
    prefix = args[0]
    print(1 if any(text_of(n).startswith(prefix) or desc_of(n).startswith(prefix) for n in nodes) else 0)
elif mode == 'home':
    IS, CP, RP, GL, FT, DOCKTOP, BASE = map(int, args[:7])
    seen = set()
    out = []
    for n in nodes:
        desc = desc_of(n)
        if not desc or desc == 'Buscar en la Biblioteca de apps':
            continue
        b = bounds(n)
        if not b:
            continue
        x1, y1, x2, y2 = b
        w, h = x2 - x1, y2 - y1
        if not (IS <= w <= IS + 200 and IS <= h <= IS + 200):
            continue
        if desc in seen:
            continue
        cx = (x1 + x2) / 2.0
        cy = (y1 + y2) / 2.0
        if cy < DOCKTOP:
            col = round((cx - (GL + IS / 2.0)) / CP)
            row = round((cy - (FT + IS / 2.0)) / RP) - BASE
            if row < 0 or col < 0 or col > 3:
                continue
            tag = str(row * 4 + col)
        else:
            idx = round((cx - (GL + IS / 2.0)) / CP)
            tag = 'dock' + str(idx)
        seen.add(desc)
        out.append((desc, tag))
    out.sort(key=lambda p: (p[1], p[0]))
    for desc, tag in out:
        print(desc + '|' + tag)
elif mode == 'margin':
    IS = int(args[0])
    for n in nodes:
        b = bounds(n)
        if not b or not desc_of(n):
            continue
        x1, y1, x2, y2 = b
        w, h = x2 - x1, y2 - y1
        if IS <= w <= IS + 200 and IS <= h <= IS + 200:
            print((w - IS) // 2)
            break
elif mode == 'dialogbox':
    cancel_c = None
    quit_c = None
    for n in nodes:
        b = bounds(n)
        if not b:
            continue
        t = text_of(n)
        if t == 'Cancelar' and cancel_c is None:
            cancel_c = ((b[0] + b[2]) / 2.0, (b[1] + b[3]) / 2.0)
        if t.startswith('\u00bfQuitar') and quit_c is None:
            quit_c = ((b[0] + b[2]) / 2.0, (b[1] + b[3]) / 2.0)
    if cancel_c is not None and quit_c is not None:
        best = None
        best_area = 0
        for n in nodes:
            if n.get('clickable') != 'true':
                continue
            b = bounds(n)
            if not b:
                continue
            x1, y1, x2, y2 = b
            inside_cancel = x1 <= cancel_c[0] <= x2 and y1 <= cancel_c[1] <= y2
            inside_quit = x1 <= quit_c[0] <= x2 and y1 <= quit_c[1] <= y2
            if inside_cancel and inside_quit:
                area = (x2 - x1) * (y2 - y1)
                if best is None or area < best_area:
                    best = b
                    best_area = area
        if best:
            print(best[0], best[1], best[2], best[3])
PYEOF
)"

uq() {
  "$PY" -c "$UQ_PY" shots/ui.xml "$@"
}

check() {
  local name="$1" cond="$2"
  if [[ "$cond" == "1" ]]; then
    echo "ok $name"
  else
    echo "FAIL $name"
    ASSERT_FAIL=1
  fi
}

hold() {
  adb shell input swipe "$1" "$2" "$1" "$2" 800
  sleep 0.7
}

drag() {
  local x1="$1" y1="$2" x2="$3" y2="$4"
  local cmd="input motionevent DOWN $x1 $y1; sleep 0.4"
  local s mx my
  for ((s = 1; s <= 8; s++)); do
    mx=$(( x1 + (x2 - x1) * s / 8 ))
    my=$(( y1 + (y2 - y1) * s / 8 ))
    cmd+="; input motionevent MOVE $mx $my"
  done
  cmd+="; sleep 0.3; input motionevent UP $x2 $y2"
  adb shell "$cmd"
  sleep 1
}

# $1: rows taken by the widget, 2 on page 1 and 0 on the others.
snap() {
  dump_ui
  uq home "$IS" "$CP" "$RP" "$GL" "$FT" "$DOCKTOP" "${1:-2}"
}

tap_text() {
  local needle="$1" pos cx cy
  pos="$(uq center "$needle")"
  if [[ -z "$pos" ]]; then
    return 1
  fi
  read -r cx cy <<< "$pos"
  adb shell input tap "$cx" "$cy"
  return 0
}

name_at() {
  local p="$1" file="$2"
  awk -F'|' -v p="$p" '$2 == p { print $1; exit }' "$file"
}

find_center() {
  local needle="$1" ui node bounds x1 y1 x2 y2
  dump_ui
  ui="$(tr -d '\r' < shots/ui.xml)"
  node="$(printf '%s\n' "$ui" | grep -o '<node[^>]*>' | grep -F -- "$needle" | head -n1)"
  [[ -z "$node" ]] && return 0
  bounds="$(printf '%s\n' "$node" | sed -n 's/.*bounds="\[\([0-9][0-9]*\),\([0-9][0-9]*\)\]\[\([0-9][0-9]*\),\([0-9][0-9]*\)\]".*/\1 \2 \3 \4/p')"
  [[ -z "$bounds" ]] && return 0
  read -r x1 y1 x2 y2 <<< "$bounds"
  echo "$(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 ))"
}

tap_desc() {
  local needle="$1" pos x y
  pos="$(find_center "$needle")"
  [[ -z "$pos" ]] && return 1
  read -r x y <<< "$pos"
  adb shell input tap "$x" "$y"
}

adb logcat -c

if ! adb install -r out/spike.apk; then
  echo "ERROR: adb install failed" >&2
  exit 1
fi

adb shell settings put global animator_duration_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global window_animation_scale 0

adb shell am start -n dev.vellum.spike/.Look --ez selfcheck true

sleep 8
adb exec-out screencap -p > shots/1.png

# ---- Arrangement sequence (home page 1, not editing) ----
dump_ui
snap > shots/arr0.txt
cat shots/arr0.txt
for p in 0 1 2 3 4 5 6 7; do
  printf -v "N$p" '%s' "$(name_at "$p" shots/arr0.txt)"
done
home_count="$(grep -cE '\|[0-9]+$' shots/arr0.txt || true)"
dock_count="$(grep -cE '\|dock[0-9]+$' shots/arr0.txt || true)"
ok=0
if [[ "$home_count" == "8" && "$dock_count" == "4" ]]; then
  ok=1
fi
check "first arrangement has 8 apps" "$ok"

# 8.png: hold app at place 0 to open its menu.
read -r cx cy <<< "$(place_xy 0)"
hold "$cx" "$cy"
dump_ui
adb exec-out screencap -p > shots/8.png
check "menu has Editar pantalla de inicio" "$(uq has 'Editar pantalla de inicio')"
check "menu has Quitar app" "$(uq has 'Quitar app')"

# Tap "Editar pantalla de inicio".
tap_text 'Editar pantalla de inicio'
sleep 1.5
dump_ui
adb exec-out screencap -p > shots/9.png
check "edit mode shows Listo" "$(uq has 'Listo')"
ok=0
if [[ "$(uq has 'Quitar app')" == "0" ]]; then
  ok=1
fi
check "menu closed after choosing" "$ok"

# Drag app at place 0 onto taken place 5 (RULE-5).
read -r x0 y0 <<< "$(place_xy 0)"
read -r x5 y5 <<< "$(place_xy 5)"
drag "$x0" "$y0" "$x5" "$y5"
dump_ui
snap > shots/arr1.txt
adb exec-out screencap -p > shots/11.png
{
  printf '%s|1\n' "$N1"
  printf '%s|2\n' "$N2"
  printf '%s|3\n' "$N3"
  printf '%s|4\n' "$N4"
  printf '%s|5\n' "$N0"
  printf '%s|6\n' "$N5"
  printf '%s|7\n' "$N6"
  printf '%s|8\n' "$N7"
  grep '|dock' shots/arr0.txt
} | sort > shots/arr1.exp
sort shots/arr1.txt > shots/arr1.sorted
if cmp -s shots/arr1.sorted shots/arr1.exp; then
  ok=1
else
  ok=0
  echo "--- expected (arr1)"
  cat shots/arr1.exp
  echo "--- actual (arr1)"
  cat shots/arr1.sorted
fi
check "drop on a taken place pushes the others (RULE-5)" "$ok"

# Mid-drag over place 3, then return to place 2 (no reorder).
read -r x2 y2 <<< "$(place_xy 2)"
read -r x3 y3 <<< "$(place_xy 3)"
cmd="input motionevent DOWN $x2 $y2; sleep 0.4"
for ((s = 1; s <= 8; s++)); do
  mx=$(( x2 + (x3 - x2) * s / 8 ))
  my=$(( y2 + (y3 - y2) * s / 8 ))
  cmd+="; input motionevent MOVE $mx $my"
done
cmd+="; sleep 0.8"
adb shell "$cmd"
adb exec-out screencap -p > shots/10.png
adb shell "input motionevent MOVE $x2 $y2; sleep 0.3; input motionevent UP $x2 $y2"
sleep 1
dump_ui
snap > shots/arr1b.txt
if cmp -s <(sort shots/arr1b.txt) <(sort shots/arr1.txt); then
  ok=1
else
  ok=0
  echo "--- arr1"
  sort shots/arr1.txt
  echo "--- arr1b"
  sort shots/arr1b.txt
fi
check "a drag dropped on its own place changes nothing" "$ok"

# Badge of app N1 at place 1 -> remove dialog.
read -r x1 y1 <<< "$(place_xy 1)"
M="$(uq margin "$IS")"
boxleft=$(( x1 - (IS / 2 + M) ))
boxtop=$(( y1 - (IS / 2 + M) ))
badge_x=$(( boxleft + M + $(dp 4) ))
badge_y=$(( boxtop + M + $(dp 4) ))
adb shell input tap "$badge_x" "$badge_y"
sleep 1
dump_ui
adb exec-out screencap -p > shots/12.png
check "dialog has Quitar del inicio" "$(uq has 'Quitar del inicio')"
check "dialog has Cancelar" "$(uq has 'Cancelar')"
check "dialog title names the app" "$(uq has "¿Quitar $N1?")"
box="$(uq dialogbox)"
echo "dialog box: [$box]"
ok=0
if [[ -n "$box" ]]; then
  read -r bx1 by1 bx2 by2 <<< "$box"
  if (( by2 - by1 < SH / 2 )); then
    dy=$(( (by1 + by2) / 2 - SH / 2 ))
    (( dy < 0 )) && dy=$(( -dy ))
    dx=$(( (bx1 + bx2) / 2 - SW / 2 ))
    (( dx < 0 )) && dx=$(( -dx ))
    if (( dy < SH / 20 && dx < SW / 50 )); then
      ok=1
    fi
  fi
fi
check "dialog is under half the screen high and centered" "$ok"

# Confirm removal.
tap_text 'Quitar del inicio'
sleep 1
dump_ui
snap > shots/arr2.txt
awk -F'|' -v n="$N1" '$1 != n' shots/arr1.exp | sort > shots/arr2.exp
sort shots/arr2.txt > shots/arr2.sorted
if cmp -s shots/arr2.sorted shots/arr2.exp; then
  ok=1
else
  ok=0
  echo "--- expected (arr2)"
  cat shots/arr2.exp
  echo "--- actual (arr2)"
  cat shots/arr2.sorted
fi
check "removed app is gone and nothing else moved" "$ok"
ok=0
if [[ "$(uq has 'Cancelar')" == "0" ]]; then
  ok=1
fi
check "dialog closed after Quitar del inicio" "$ok"

# Still in edit mode, then Listo ends edit mode.
check "still in edit mode after removing" "$(uq has 'Listo')"
tap_text Listo
sleep 1.5
dump_ui
ok=0
if [[ "$(uq has 'Listo')" == "0" && "$(uq has 'Editar')" == "0" ]]; then
  ok=1
fi
check "Listo ends edit mode" "$ok"
adb exec-out screencap -p > shots/13.png
snap > shots/arr3.txt
ok=1
if cmp -s <(sort shots/arr3.txt) <(sort shots/arr0.txt); then
  ok=0
fi
check "arrangement differs from the first one" "$ok"

# Arrangement must survive a cold restart.
adb shell am force-stop dev.vellum.spike
sleep 2
adb shell am start -n dev.vellum.spike/.Look
sleep 8
dump_ui
snap > shots/arr4.txt
adb exec-out screencap -p > shots/14.png
if cmp -s <(sort shots/arr4.txt) <(sort shots/arr3.txt); then
  echo "arrangement kept"
  check "arrangement survives a restart" 1
else
  echo "arrangement CHANGED"
  echo "--- expected (arr3)"
  sort shots/arr3.txt
  echo "--- actual (arr4)"
  sort shots/arr4.txt
  check "arrangement survives a restart" 0
  ARR_FAIL=1
fi

# ==== ROUND2 ====

# A slow, long drag always turns one page, also on a slow emulator.
turn() {
  adb shell input swipe $((SW*85/100)) $((SH*6/10)) $((SW*10/100)) $((SH*6/10)) 900
  sleep 3
}

turn_back() {
  adb shell input swipe $((SW*10/100)) $((SH*6/10)) $((SW*85/100)) $((SH*6/10)) 900
  sleep 3
}

# A1. Widget menu on the empty widget center: offers edit mode, not Quitar app.
hold $((SW/2)) $((SH*18/100))
dump_ui
check "widget menu has Editar pantalla de inicio" "$(uq has 'Editar pantalla de inicio')"
ok=0
if [[ "$(uq has 'Quitar app')" == "0" ]]; then
  ok=1
fi
check "widget menu has no Quitar app" "$ok"
adb shell input keyevent KEYCODE_BACK
sleep 1

# A2. Hold on an empty place starts edit mode; no photo picker opens.
read -r ex ey <<< "$(place_xy 14)"
hold "$ex" "$ey"
dump_ui
check "hold on empty starts edit mode" "$(uq has Listo)"
focus="$(adb shell dumpsys window | grep -m1 mCurrentFocus)"
ok=0
if [[ "$focus" == *dev.vellum.spike* ]]; then
  ok=1
fi
check "hold on empty does not open the photo picker" "$ok"

# A3. Edge drag to page 2 carries the app at place 4 (or the lowest home place).
E4="$(name_at 4 shots/arr4.txt)"
EP=4
if [[ -z "$E4" ]]; then
  EP="$(awk -F'|' '$2 ~ /^[0-9]+$/ { print $2 }' shots/arr4.txt | sort -n | head -n1)"
  E4="$(name_at "$EP" shots/arr4.txt)"
fi
read -r e4x e4y <<< "$(place_xy "$EP")"
cmd="input motionevent DOWN $e4x $e4y; sleep 0.4"
for ((s = 1; s <= 8; s++)); do
  mx=$(( e4x + (SW - 6 - e4x) * s / 8 ))
  cmd+="; input motionevent MOVE $mx $e4y"
done
cmd+="; sleep 1.6; input motionevent UP $((SW - 6)) $e4y"
adb shell "$cmd"
sleep 1.5
dump_ui
snap 0 > shots/arr5.txt
adb exec-out screencap -p > shots/9c.png
ok=0
if [[ -n "$E4" ]] && grep -qF -- "$E4|" shots/arr5.txt; then
  ok=1
fi
check "edge hover shows page 2 with the dragged app" "$ok"
tap_text Listo
sleep 1.5
turn_back
dump_ui
snap > shots/arr6.txt
ok=0
if ! grep -qF -- "$E4|" shots/arr6.txt; then
  ok=1
fi
check "the dragged app left page 1" "$ok"

# A4. Dock drag out: the first dock app lands on place 12, the dock closes up.
read -r ex ey <<< "$(place_xy 14)"
hold "$ex" "$ey"
dump_ui
DK="$(awk -F'|' '$2 == "dock0" { print $1; exit }' shots/arr6.txt)"
read -r dkx dky <<< "$(uq center "$DK")"
read -r dx12 dy12 <<< "$(place_xy 12)"
drag "$dkx" "$dky" "$dx12" "$dy12"
dump_ui
snap > shots/arr7.txt
dock_n="$(grep -cF '|dock' shots/arr7.txt || true)"
ok=0
if [[ "$dock_n" == "3" ]] && ! grep -qF -- "$DK|dock" shots/arr7.txt; then
  ok=1
fi
check "dock app dragged out leaves 3 in the dock" "$ok"
ok=1
for t in dock0 dock1 dock2; do
  if ! grep -qF -- "|$t" shots/arr7.txt; then
    ok=0
  fi
done
if grep -qF '|dock3' shots/arr7.txt; then
  ok=0
fi
check "the dock closed up" "$ok"
ok=0
if awk -F'|' -v n="$DK" '$1 == n && $2 ~ /^[0-9]+$/ { f = 1 } END { exit !f }' shots/arr7.txt; then
  ok=1
fi
check "the dragged dock app is now on the page" "$ok"
tap_text Listo
sleep 1.5

# A5. Animations back on; 9b.png shows edit mode wiggling, Back ends it.
adb shell settings put global animator_duration_scale 1
adb shell settings put global transition_animation_scale 1
adb shell settings put global window_animation_scale 1
sleep 1
read -r ex ey <<< "$(place_xy 14)"
hold "$ex" "$ey"
sleep 1
adb exec-out screencap -p > shots/9b.png
adb shell input keyevent KEYCODE_BACK
sleep 1.5
dump_ui
ok=0
if [[ "$(uq has Listo)" == "0" ]]; then
  ok=1
fi
check "Back ends edit mode" "$ok"

# A6. First empty place of the last page (needed by the Library Agregar check).
turn
dump_ui
snap 0 > shots/last_before.txt
FIRSTEMPTY="$(awk -F'|' '$2 ~ /^[0-9]+$/ { used[$2 + 0] = 1 } END { i = 0; while (i in used) i++; print i }' shots/last_before.txt)"
echo "FIRSTEMPTY=$FIRSTEMPTY"
turn_back
sleep 1

# The emulator has two home pages: one turn leads to the last one.
turn

# Mid-drag from the last home page into the App Library; capture before UP.
start_x=$(( SW * 85 / 100 ))
end_x=$(( SW * 45 / 100 ))
mid_y=$(( SH / 2 ))
adb shell input motionevent DOWN "$start_x" "$mid_y"
last_x="$start_x"
for ((s=1; s<=8; s++)); do
  x=$(( start_x + (end_x - start_x) * s / 8 ))
  adb shell input motionevent MOVE "$x" "$mid_y"
  last_x="$x"
  sleep 0.2
done
adb exec-out screencap -p > shots/2.png
adb shell input motionevent UP "$last_x" "$mid_y"
sleep 2

# App Library at rest. The drag above ends short of it, so swipe once more.
turn
turn
adb exec-out screencap -p > shots/3.png

# Whole category: scroll down until a small grid shows.
for ((k=0; k<6; k++)); do
  [[ -n "$(find_center "Ver ")" ]] && break
  adb shell input swipe $((SW/2)) $((SH*7/10)) $((SW/2)) $((SH*4/10)) 900
  sleep 3
done
adb exec-out screencap -p > shots/3b.png
if tap_desc "Ver "; then
  sleep 1
  adb exec-out screencap -p > shots/4.png
  adb shell input keyevent KEYCODE_BACK
  sleep 1
else
  echo "no small grid"
fi

# Search field, then type a query.
tap_desc "Buscar en la Biblioteca de apps"
sleep 2
adb exec-out screencap -p > shots/5.png

adb shell input text cal
sleep 1.5
adb exec-out screencap -p > shots/6.png

adb shell input keyevent KEYCODE_BACK
sleep 1
adb shell input keyevent KEYCODE_BACK
sleep 1
sleep 1
adb exec-out screencap -p > shots/7.png

# 15.png: search the removed app by a word of its label, hold it, add it back.
REMOVED_DESC="$N1"
word="$(printf '%s' "$REMOVED_DESC" | grep -o '[A-Za-z0-9]\+' | head -n1 | cut -c1-4 | tr 'A-Z' 'a-z')"
if [[ -n "$word" ]]; then
  tap_desc "Buscar en la Biblioteca de apps"
  sleep 2
  adb shell input text "$word"
  sleep 2
  dump_ui
  pos="$(uq center "$REMOVED_DESC")"
  if [[ -n "$pos" ]]; then
    read -r rx ry <<< "$pos"
    hold "$rx" "$ry"
    dump_ui
    adb exec-out screencap -p > shots/15.png
    check "Library hold on the removed app shows Agregar al inicio" "$(uq has 'Agregar al inicio')"
    tap_text 'Agregar al inicio'
    sleep 1
  else
    check "removed app found in the Library search" 0
  fi
  # A fresh start opens page 1, so the way to the last home page is known.
  adb shell am force-stop dev.vellum.spike
  adb shell am start -n dev.vellum.spike/.Look
  sleep 4
  # Agregar al inicio must fill the first empty place of the last home page.
  # The edge drag above made a third page.
  turn
  turn
  snap 0 > shots/last_after.txt
  got="$(name_at "$FIRSTEMPTY" shots/last_after.txt)"
  ok=0
  if [[ "$got" == "$REMOVED_DESC" ]]; then
    ok=1
  else
    echo "FIRSTEMPTY=$FIRSTEMPTY got=[$got]"
    cat shots/last_after.txt
  fi
  check "Agregar al inicio puts the app in the first empty place of the last page" "$ok"
  # Back to the Library for the 16.png block.
  turn
else
  check "removed app found in the Library search" 0
fi

# 16.png: category mid-opening, screenshot taken right after the tap.
grid_pos="$(find_center "Ver ")"
for ((k=0; k<6; k++)); do
  [[ -n "$grid_pos" ]] && break
  adb shell input swipe $((SW/2)) $((SH*7/10)) $((SW/2)) $((SH*4/10)) 900
  sleep 3
  grid_pos="$(find_center "Ver ")"
done
if [[ -n "$grid_pos" ]]; then
  read -r gx gy <<< "$grid_pos"
  adb shell input tap "$gx" "$gy"
  adb exec-out screencap -p > shots/16.png
  sleep 1
  adb shell input keyevent KEYCODE_BACK
  sleep 1
else
  echo "no small grid for 16"
fi

adb shell settings put global animator_duration_scale 1
adb shell settings put global transition_animation_scale 1
adb shell settings put global window_animation_scale 1

adb logcat -d > shots/logcat.txt

if grep -q "selfcheck ok" shots/logcat.txt; then
  echo "selfcheck ok"
else
  echo "selfcheck FAILED"
  grep -i "vellum" shots/logcat.txt || true
  SC_FAIL=1
fi

block="$(grep -A 30 "FATAL EXCEPTION" shots/logcat.txt || true)"
if printf '%s\n' "$block" | grep -q "Process: dev.vellum.spike"; then
  echo "==> crash detected in dev.vellum.spike" >&2
  printf '%s\n' "$block"
  exit 1
fi

echo "==> no crash in dev.vellum.spike"
if (( SC_FAIL != 0 || ARR_FAIL != 0 || ASSERT_FAIL != 0 )); then
  exit 1
fi
exit 0
