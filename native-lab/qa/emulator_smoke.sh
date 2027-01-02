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
# Only accept the exact Android first-use immersive education prompt on
# the disposable test emulator. Do not dismiss unrelated permission or app UI.
dismiss_immersive_hint(){
  local coords
  coords=$(python3 - "$1" <<'PYD'
import sys,re,xml.etree.ElementTree as E
nodes=list(E.parse(sys.argv[1]).iter('node'))
sysui=[n for n in nodes if n.get('package')=='com.android.systemui']
if not any(n.get('text')=='Viewing full screen' for n in sysui):raise SystemExit(1)
for n in sysui:
 if n.get('text')=='Got it' and n.get('enabled')=='true':
  a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds','')))
  if c>a and d>b:print((a+c)//2,(b+d)//2);break
else:raise SystemExit(1)
PYD
) || return 1
  phase "dismiss Android first-use fullscreen hint at $coords"
  adb exec-out screencap -p > "$out/immersive-hint.png"
  cp "$1" "$out/immersive-hint.xml"
  adb shell input tap $coords
  sleep 1
}
dump(){
  local attempt
  phase "UI dump $1"
  # Each attempt requires a fresh parseable current app hierarchy. Store
  # every foreign/failed window for diagnostics. No stale screenshots or XML.
  for attempt in 1 2 3 4 5; do
    phase "UI dump $1 attempt $attempt"
    if adb shell rm -f /sdcard/nativeqa-smoke.xml &&
       adb shell uiautomator dump /sdcard/nativeqa-smoke.xml > "$out/$1-dump-$attempt.txt" 2>&1 &&
       adb shell cat /sdcard/nativeqa-smoke.xml > "$out/$1-window-$attempt.xml" 2>>"$out/$1-dump-$attempt.txt"
    then
      if python3 - "$out/$1-window-$attempt.xml" "$pkg" <<'PYD'
import sys,xml.etree.ElementTree as E
r=E.parse(sys.argv[1]).getroot()
assert r.tag=='hierarchy' and any(n.get('package')==sys.argv[2] for n in r.iter('node')), 'missing app hierarchy'
PYD
      then
        cp "$out/$1-window-$attempt.xml" "$out/$1.xml"
        cp "$out/$1-dump-$attempt.txt" "$out/$1-dump.txt"
        return 0
      fi
      if [ "$scenario" = stage ];then
        dismiss_immersive_hint "$out/$1-window-$attempt.xml" || true
      fi
    fi
    # Once the disconnected emulator itself is absent, retries cannot
    # validate app behavior. Keep a distinct infrastructure error record.
    if ! adb get-state > "$out/$1-adb-state-$attempt.txt" 2>&1;then
      phase "ADB transport unavailable; retry current emulator only"
      sleep 2
    else
      sleep 1
    fi
  done
  return 1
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
tap_desc(){
  local coords
  coords=$(python3 - "$out/$1.xml" "$2" <<'PYD'
import sys,re,xml.etree.ElementTree as E
for n in E.parse(sys.argv[1]).iter('node'):
 if n.get('content-desc')==sys.argv[2] and n.get('clickable')=='true':
  a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds','')))
  if c>a and d>b:print((a+c)//2,(b+d)//2);break
else:raise SystemExit("missing description "+sys.argv[2])
PYD
)
  phase "tap $2 at $coords"
  adb shell input tap $coords
  sleep .8
}
scenario=${1:?core, theme, help or stage}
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
stage)
  tap score musicWide
  dump vinyl
  grep -Fq '黑胶剧场' "$out/vinyl.xml"
  grep -Fq '双轨混音' "$out/vinyl.xml"
  grep -Fq '暂无同步歌词' "$out/vinyl.xml"
  adb exec-out screencap -p > "$out/stage-vinyl.png"
  tap_desc vinyl 跟唱
  dump gain
  grep -Fq '人声音量  20%' "$out/gain.xml"
  tap_desc gain 画报词
  dump poster
  grep -Fq '典藏画报' "$out/poster.xml"
  grep -Fq '人声 20%' "$out/poster.xml"
  adb exec-out screencap -p > "$out/stage-poster.png"
  tap_desc poster 纯净屏
  dump worship
  grep -Fq '暂无同步歌词' "$out/worship.xml"
  grep -Fq 'content-desc="黑胶台"' "$out/worship.xml"
  adb exec-out screencap -p > "$out/stage-worship.png"
  tap_desc worship 顺序
  dump loop
  grep -Fq 'content-desc="循环播放"' "$out/loop.xml"
  adb shell input keyevent KEYCODE_BACK
  sleep .8
  dump restored
  grep -Fq "$pkg:id/musicTitle" "$out/restored.xml"
  tap restored musicWide
  dump reopened
  grep -Fq 'content-desc="黑胶台"' "$out/reopened.xml"
  grep -Fq 'content-desc="循环播放"' "$out/reopened.xml"
  tap_desc reopened 黑胶台
  dump back_vinyl
  grep -Fq '人声音量  20%' "$out/back_vinyl.xml"
  tap_desc back_vinyl 退出全屏
  dump exited
  grep -Fq "$pkg:id/musicTitle" "$out/exited.xml"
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
elif sys.argv[2]=='stage':
 assert {'p03.stage.open','p03.stage.layout.0','p03.stage.layout.1','p03.stage.layout.2','p03.stage.mix.100.20','p03.stage.loop.1','p03.stage.close','activity.back_invoked'} <= e,e
 assert sum(x['event']=='p03.stage.open' for x in r)==2
 assert sum(x['event']=='p03.stage.close' for x in r)==2
 assert any(x.startswith('p03.stage.wallpaper.cyber.') for x in e),e
 assert not any(x.startswith('p03.stage.wallpaper_error.') for x in e),e
else:
 assert {'p03.help.tab.0','p03.help.tab.1','p03.help.tab.2','activity.back_invoked'} <= e,e
print('PASS-E P03D scenario',sys.argv[2],'; not full visual parity')
PY2
adb shell pidof "$pkg" | tee "$out/pid-verified.txt"
test -s "$out/pid-verified.txt"
adb logcat -d -b crash > "$out/crashes.txt"
if grep -F "Process: $pkg" "$out/crashes.txt"; then exit 1; fi
