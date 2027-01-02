#!/usr/bin/env bash
set -euo pipefail
pkg=top.jianpushibie.hymnstudio.nativeqa
out=native-lab/qa-evidence
mkdir -p "$out"
adb_bin=$(command -v adb)
adb(){ timeout -k 5s 45s "$adb_bin" "$@"; }
adb install -r native-lab/app/build/outputs/apk/debug/app-debug.apk
adb install -r native-lab/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# The 48-scene probe is real Android Canvas/Bitmap, not the JVM recording sink.
set +e
timeout -k 5s 100s "$adb_bin" shell am instrument -w -r -e class "$pkg.H37WallpaperRasterTest" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" | tee "$out/raster-instrumentation.txt"
result=${PIPESTATUS[0]}
set -e
adb shell run-as "$pkg" cat files/lab-diagnostics/wallpaper-raster.tsv > "$out/wallpaper-raster.tsv"
test "$result" = 0
grep -Eq 'OK \(1 test\)' "$out/raster-instrumentation.txt"
python3 - "$out/wallpaper-raster.tsv" <<'PY'
import csv,sys
rows=list(csv.DictReader(open(sys.argv[1]),delimiter='\t'))
assert len(rows)==48 and len({(r['theme'],r['variant']) for r in rows})==48
assert len({r['sha256'] for r in rows})==48
assert all(int(r['opaque'])==int(r['w'])*int(r['h']) and int(r['colors'])>32 for r in rows)
print('PASS-E 48 unique opaque nonblank native Android wallpaper rasters; not source pixel equality')
PY
