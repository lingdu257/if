#!/usr/bin/env bash
set -euo pipefail
pkg=top.jianpushibie.hymnstudio.nativeqa
apk=native-lab/app/build/outputs/apk/debug/app-debug.apk
out=native-lab/qa-evidence
mkdir -p "$out"
# Preserve diagnostic evidence even when the app dies before its first UI dump.
# Test-only emulator with no live accounts or user data.
capture_exit(){
  local result=$?
  trap - EXIT
  set +e
  adb logcat -d -b crash > "$out/crashes.txt" 2>&1
  adb logcat -d -v threadtime -s AndroidRuntime:E ActivityTaskManager:I ActivityManager:I > "$out/android-runtime.txt" 2>&1
  adb shell run-as "$pkg" cat files/lab-diagnostics/active.jsonl > "$out/diagnostics-final.jsonl" 2>&1
  adb shell pidof "$pkg" > "$out/pid-final.txt" 2>&1
  if (( result != 0 )); then
    adb exec-out screencap -p > "$out/failure.png" 2>/dev/null
    echo "Smoke failed, exit=$result. Crash evidence:"
    tail -100 "$out/crashes.txt"
    tail -30 "$out/diagnostics-final.jsonl"
  fi
  exit "$result"
}
trap capture_exit EXIT
adb shell getprop ro.build.version.sdk | tr -d '\r' | tee "$out/api.txt" | grep -x 36
adb logcat -c
adb install -r "$apk" | tee "$out/install.txt" | grep -x Success
adb shell am start -W -n "$pkg/.LabActivity" | tee "$out/start.txt"
grep -F 'Status: ok' "$out/start.txt"
sleep 2
adb shell pidof "$pkg" | tee "$out/pid.txt"
test -s "$out/pid.txt"
dump(){
  adb shell uiautomator dump /sdcard/nativeqa-smoke.xml >/dev/null
  adb shell cat /sdcard/nativeqa-smoke.xml > "$out/$1.xml"
}
tap(){
  local coords
  coords=$(python3 - "$out/$1.xml" "$pkg:id/$2" <<'PY'
import sys,re,xml.etree.ElementTree as E
for n in E.parse(sys.argv[1]).iter('node'):
 if n.get('resource-id')==sys.argv[2]:
  a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds','')))
  if c>a and d>b:print((a+c)//2,(b+d)//2);break
else:raise SystemExit("missing target "+sys.argv[2])
PY
)
  adb shell input tap $coords
  sleep 0.7
}
dump score
grep -Fq "$pkg:id/musicTitle" "$out/score.xml"
grep -Fq "$pkg:id/tabBtnScore" "$out/score.xml"
grep -Fq '未选择诗歌' "$out/score.xml"
adb exec-out screencap -p > "$out/score.png"
tap score tabBtnMetro
dump metro
grep -Fq "$pkg:id/tvBigBpm" "$out/metro.xml"
adb exec-out screencap -p > "$out/metro.png"
tap metro btnPlus5
dump bpm
python3 - "$out/bpm.xml" "$pkg:id/tvBigBpm" <<'PY'
import sys,xml.etree.ElementTree as E
assert any(n.get('resource-id')==sys.argv[2] and n.get('text')=='105' for n in E.parse(sys.argv[1]).iter('node'))
PY
# Scroll within the actual UI tree bounds, not guessed coordinates.
for i in 1 2 3 4; do
  if grep -Fq "$pkg:id/chipThWarm" "$out/bpm.xml";then break;fi
  coords=$(python3 - "$out/bpm.xml" "$pkg:id/pageScroll" <<'PY'
import sys,re,xml.etree.ElementTree as E
n=next(n for n in E.parse(sys.argv[1]).iter('node') if n.get('resource-id')==sys.argv[2])
a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds')))
print((a+c)//2,int(b+(d-b)*.8),(a+c)//2,int(b+(d-b)*.27))
PY
)
  adb shell input swipe $coords 450
  sleep .45
  dump bpm
done
tap bpm chipThWarm
dump warm
adb exec-out screencap -p > "$out/warm.png"
tap warm tabBtnScore
dump score_warm
grep -Fq "$pkg:id/musicTitle" "$out/score_warm.xml"
adb exec-out screencap -p > "$out/score-warm.png"
tap score_warm tabBtnMetro
dump metro_warm
grep -Fq "$pkg:id/tvBigBpm" "$out/metro_warm.xml" >/dev/null
adb shell input keyevent KEYCODE_BACK
sleep 1
dump back_score
grep -Fq "$pkg:id/musicTitle" "$out/back_score.xml" >/dev/null
adb shell input keyevent KEYCODE_HOME
sleep 1
adb shell am start -W -n "$pkg/.LabActivity" > "$out/resume.txt"
grep -F 'Status: ok' "$out/resume.txt"
sleep 1
adb shell run-as "$pkg" cat files/lab-diagnostics/active.jsonl > "$out/diagnostics.jsonl"
python3 - "$out/diagnostics.jsonl" <<'PY'
import json,sys
r=[json.loads(l) for l in open(sys.argv[1])]
e={x['event'] for x in r}
assert {'process.start','activity.create','activity.content_ready','activity.resume','activity.pause','p03.native.root.attached','p03.native.render.end','p03.tab.metro','p03.tab.score','p03.theme.warm'} <= e,e
assert any(x.startswith('p03.motion.family.') for x in e),e
assert all(x['package']=='top.jianpushibie.hymnstudio.nativeqa' and x['sdk']==36 for x in r)
assert 'process.uncaught' not in e
print('PASS P03A emulator launch, tabs, BPM, warm theme, motion entry and lifecycle; not full visual parity')
PY
adb logcat -d -b crash > "$out/crashes.txt"
if grep -F "Process: $pkg" "$out/crashes.txt"; then exit 1; fi
