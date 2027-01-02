#!/usr/bin/env bash
set -euo pipefail
pkg=top.jianpushibie.hymnstudio.nativeqa
apk=native-lab/app/build/outputs/apk/debug/app-debug.apk
out=native-lab/qa-evidence
mkdir -p "$out"
# The emulator transport or UIAutomator may hang. Bound each actual command so
# an unresponsive test records evidence, rather than blocking CI indefinitely.
adb_bin=$(command -v adb)
adb(){ timeout -k 5s 45s "$adb_bin" "$@"; }
phase(){ printf '[%s] %s\n' "$(date -u +%FT%TZ)" "$*" | tee -a "$out/steps.txt"; }
trap 'exit 124' TERM INT
# Preserve diagnostic evidence even when the app dies before its first UI dump.
# Test-only emulator with no live accounts or user data.
capture_exit(){
  local result=$?
  trap - EXIT
  set +e
  phase "capture_exit status=$result"
  timeout -k 2s 8s "$adb_bin" logcat -d -b crash > "$out/crashes.txt" 2>&1
  timeout -k 2s 8s "$adb_bin" logcat -d -v threadtime -s AndroidRuntime:E ActivityTaskManager:I ActivityManager:I > "$out/android-runtime.txt" 2>&1
  timeout -k 2s 8s "$adb_bin" shell run-as "$pkg" cat files/lab-diagnostics/active.jsonl > "$out/diagnostics-final.jsonl" 2>&1
  timeout -k 2s 8s "$adb_bin" shell pidof "$pkg" > "$out/pid-final.txt" 2>&1
  if (( result != 0 )); then
    timeout -k 2s 8s "$adb_bin" exec-out screencap -p > "$out/failure.png" 2>/dev/null
    echo "Smoke failed, exit=$result. Crash evidence:"
    tail -100 "$out/crashes.txt"
    tail -30 "$out/diagnostics-final.jsonl"
  fi
  exit "$result"
}
trap capture_exit EXIT
phase "verify emulator transport"
adb shell getprop ro.build.version.sdk | tr -d '\r' | tee "$out/api.txt" | grep -x 36
adb logcat -c
phase "install debug package"
adb install -r "$apk" | tee "$out/install.txt" | grep -x Success
phase "cold launch"
adb shell am start -W -n "$pkg/.LabActivity" | tee "$out/start.txt"
grep -F 'Status: ok' "$out/start.txt"
sleep 2
adb shell pidof "$pkg" | tee "$out/pid.txt"
test -s "$out/pid.txt"
dump(){
  phase "UI dump $1"
  adb shell rm -f /sdcard/nativeqa-smoke.xml
  adb shell uiautomator dump /sdcard/nativeqa-smoke.xml | tee "$out/$1-dump.txt"
  adb shell cat /sdcard/nativeqa-smoke.xml > "$out/$1.xml"
  test -s "$out/$1.xml"
}
journal(){
  phase "checkpoint journal $1"
  adb shell run-as "$pkg" cat files/lab-diagnostics/active.jsonl > "$out/$1-journal.jsonl"
  test -s "$out/$1-journal.jsonl"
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
  phase "tap $2 at $coords"
  adb shell input tap $coords
  sleep 0.7
}
tap_text(){
  local coords
  coords=$(python3 - "$out/$1.xml" "$2" <<'PY2'
import sys,re,xml.etree.ElementTree as E
for n in E.parse(sys.argv[1]).iter('node'):
 if n.get('text')==sys.argv[2]:
  a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds','')))
  if c>a and d>b:print((a+c)//2,(b+d)//2);break
else:raise SystemExit("missing text "+sys.argv[2])
PY2
)
  phase "tap text $2 at $coords"
  adb shell input tap $coords
  sleep .7
}
scenario=${1:?core, theme or help}
dump score
grep -Fq "$pkg:id/musicTitle" "$out/score.xml"
grep -Fq "$pkg:id/tabBtnScore" "$out/score.xml"
grep -Fq '未选择诗歌' "$out/score.xml"
adb exec-out screencap -p > "$out/score.png"
journal score
grep -Fq 'p03.wallpaper.rendered.cyber.' "$out/score-journal.jsonl"

case "$scenario" in
core)
  tap score tabBtnMetro
  dump metro
  grep -Fq "$pkg:id/tvBigBpm" "$out/metro.xml"
  adb exec-out screencap -p > "$out/metro.png"
  tap metro btnPlus5
  dump bpm
  python3 - "$out/bpm.xml" "$pkg:id/tvBigBpm" <<'PY2'
import sys,xml.etree.ElementTree as E
assert any(n.get('resource-id')==sys.argv[2] and n.get('text')=='105' for n in E.parse(sys.argv[1]).iter('node'))
PY2
  adb shell input keyevent KEYCODE_BACK
  sleep .8
  journal back_score
  grep -Fq 'activity.back_invoked' "$out/back_score-journal.jsonl"
  grep -Fq 'p03.tab.score' "$out/back_score-journal.jsonl"
  adb shell input keyevent KEYCODE_HOME
  sleep .8
  adb shell am start -W -n "$pkg/.LabActivity" > "$out/resume.txt"
  grep -F 'Status: ok' "$out/resume.txt"
  sleep .8
  ;;
theme)
  tap score tabBtnMetro
  dump metro
  for i in 1 2 3 4; do
    if grep -Fq "$pkg:id/chipThWarm" "$out/metro.xml";then break;fi
    coords=$(python3 - "$out/metro.xml" "$pkg:id/pageScroll" <<'PY2'
import sys,re,xml.etree.ElementTree as E
n=next(n for n in E.parse(sys.argv[1]).iter('node') if n.get('resource-id')==sys.argv[2])
a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds')))
print((a+c)//2,int(b+(d-b)*.8),(a+c)//2,int(b+(d-b)*.27))
PY2
)
    phase "scroll to theme row attempt $i"
    adb shell input swipe $coords 450
    sleep .45
    dump metro
  done
  tap metro chipThWarm
  dump warm
  adb exec-out screencap -p > "$out/warm.png"
  journal warm
  grep -Fq 'p03.wallpaper.rendered.warm.' "$out/warm-journal.jsonl"
  tap warm tabBtnScore
  dump score_warm
  grep -Fq "$pkg:id/musicTitle" "$out/score_warm.xml"
  adb exec-out screencap -p > "$out/score-warm.png"
  ;;
help)
  tap score btnHelp
  dump help_overview
  grep -Fq '帮助与教程' "$out/help_overview.xml"
  grep -Fq '六大核心功能' "$out/help_overview.xml"
  adb exec-out screencap -p > "$out/help-overview.png"
  tap_text help_overview 图文教程
  dump help_tutorial
  grep -Fq '7 步上手圣诗工坊' "$out/help_tutorial.xml"
  tap_text help_overview 版本更新
  journal help_versions
  grep -Fq 'p03.help.tab.1' "$out/help_versions-journal.jsonl"
  adb exec-out screencap -p > "$out/help-versions.png"
  adb shell input keyevent KEYCODE_BACK
  sleep .7
  ;;
*) echo "Unknown scenario $scenario";exit 1;;
esac
journal diagnostics
mv "$out/diagnostics-journal.jsonl" "$out/diagnostics.jsonl"
python3 - "$out/diagnostics.jsonl" "$scenario" <<'PY2'
import json,sys
r=[json.loads(l) for l in open(sys.argv[1])]
e={x['event'] for x in r}
assert {'process.start','activity.create','activity.content_ready','activity.resume','p03.native.root.attached','p03.native.render.end'} <= e,e
assert any(x.startswith('p03.wallpaper.rendered.cyber.') for x in e),e
assert not any(x.startswith('p03.wallpaper.error.') for x in e),e
assert all(x['package']=='top.jianpushibie.hymnstudio.nativeqa' and x['sdk']==36 for x in r)
assert 'process.uncaught' not in e
if sys.argv[2]=='core':
 assert {'p03.tab.metro','p03.tab.score','activity.back_invoked','activity.pause'} <= e,e
 assert sum(x['event']=='activity.resume' for x in r)>=2
 assert any(x.startswith('p03.motion.family.') for x in e),e
elif sys.argv[2]=='theme':
 assert {'p03.tab.metro','p03.tab.score','p03.theme.warm'} <= e,e
 assert any(x.startswith('p03.wallpaper.rendered.warm.') for x in e),e
else:
 assert {'p03.help.tab.0','p03.help.tab.1','p03.help.tab.2','activity.back_invoked'} <= e,e
print('PASS-E P03C scenario',sys.argv[2],'; not full visual parity')
PY2
adb shell pidof "$pkg" | tee "$out/pid-verified.txt"
test -s "$out/pid-verified.txt"
adb logcat -d -b crash > "$out/crashes.txt"
if grep -F "Process: $pkg" "$out/crashes.txt"; then exit 1; fi
