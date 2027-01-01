#!/usr/bin/env bash
set -euo pipefail
pkg=top.jianpushibie.hymnstudio.nativeqa
apk=native-lab/app/build/outputs/apk/debug/app-debug.apk
out=native-lab/qa-evidence
mkdir -p "$out"
adb shell getprop ro.build.version.sdk | tr -d '\r' | tee "$out/api.txt" | grep -x 36
adb logcat -c
adb install -r "$apk" | tee "$out/install.txt" | grep -x Success
adb shell am start -W -n "$pkg/.LabActivity" | tee "$out/start.txt"
grep -F 'Status: ok' "$out/start.txt"
sleep 2
adb shell pidof "$pkg" | tee "$out/pid.txt"
test -s "$out/pid.txt"
adb shell uiautomator dump /sdcard/nativeqa-smoke.xml
adb shell cat /sdcard/nativeqa-smoke.xml > "$out/ui.xml"
grep -F 'P02 隔离启动验证' "$out/ui.xml"
adb exec-out screencap -p > "$out/screenshot.png"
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
assert {'process.start','activity.create','activity.content_ready','activity.resume','activity.pause'} <= e,e
assert all(x['package']=='top.jianpushibie.hymnstudio.nativeqa' and x['sdk']==36 for x in r)
assert 'process.uncaught' not in e
print('PASS emulator launch, background and resume diagnostics')
PY
adb logcat -d -b crash > "$out/crashes.txt"
if grep -F "Process: $pkg" "$out/crashes.txt"; then exit 1; fi
