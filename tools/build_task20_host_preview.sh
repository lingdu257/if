#!/usr/bin/env bash
# Build a single-process, local-only host preview from the already patched QA source.
# No V52 business APK, remote transport, audio, production key, or release is used.
set -euo pipefail
src="${1:?usage: build_task20_host_preview.sh ANDROID_LOCAL_ROOT OUTPUT_DIR}"
out="${2:?usage: build_task20_host_preview.sh ANDROID_LOCAL_ROOT OUTPUT_DIR}"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[[ -n "$sdk" && -s "$sdk/platforms/android-34/android.jar" ]] || { echo "ANDROID_SDK_34_REQUIRED" >&2; exit 2; }
bt="$sdk/build-tools/34.0.0"
platform="$sdk/platforms/android-34/android.jar"
lambda="$bt/core-lambda-stubs.jar"
for f in "$bt/aapt2" "$bt/d8" "$bt/zipalign" "$bt/apksigner" "$lambda"; do test -s "$f"; done
for f in "$src/safety/src/main/java/top/jianpushibie/hymnstudio/safety/LocalEmergencyStop.java" "$src/safety/src/main/java/top/jianpushibie/hymnstudio/safety/SessionStopBridge.java" "$src/orb/src/main/java/top/jianpushibie/hymnstudio/orb/AndroidEmergencyOrb.kt" "$src/orb-preview/src/main/java/top/jianpushibie/hymnstudio/orb/DemoActivity.kt" "$src/orb-preview/src/main/java/top/jianpushibie/hymnstudio/orb/PreviewStopFactory.java" "$src/capture/src/main/java/top/jianpushibie/hymnstudio/capture/LocalCaptureService.java"; do
  if [[ ! -s "$f" ]]; then echo "TASK20_HOSTPREVIEW_SOURCE_MISSING: $f" >&2; exit 2; fi
done
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/tool" "$work/merged" "$work/generated" "$work/classes" "$work/dex" "$out"
cd "$work/tool"
curl --fail --location --proto '=https' --tlsv1.2 --connect-timeout 20 --max-time 240 --retry 1 -o compiler.zip https://github.com/JetBrains/kotlin/releases/download/v1.9.25/kotlin-compiler-1.9.25.zip
printf '%s  %s\n' 6ab72d6144e71cbbc380b770c2ad380972548c63ab6ed4c79f11c88f2967332e compiler.zip | sha256sum -c -
unzip -q compiler.zip
khome="$work/tool/kotlinc"
"$khome/bin/kotlinc" -version 2>&1 | tee "$work/kotlin-version.txt"
grep -E 'kotlinc-jvm 1\.9\.25([[:space:]]|$)' "$work/kotlin-version.txt"
stdlib="$khome/lib/kotlin-stdlib.jar"
test -s "$stdlib"

python3 - "$src" "$work/merged/AndroidManifest.xml" <<'PY'
import sys,xml.etree.ElementTree as E
from pathlib import Path
src=Path(sys.argv[1]); out=Path(sys.argv[2])
ns="http://schemas.android.com/apk/res/android"
E.register_namespace("android",ns)
a=lambda key:"{"+ns+"}"+key
pkg="top.jianpushibie.hymnstudio.hostpreview"
orb=E.parse(src/"orb/src/main/AndroidManifest.xml").getroot()
cap=E.parse(src/"capture/src/main/AndroidManifest.xml").getroot()
root=E.Element("manifest",{"package":pkg})
allowed={"android.permission.SYSTEM_ALERT_WINDOW","android.permission.POST_NOTIFICATIONS","android.permission.FOREGROUND_SERVICE","android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION"}
perms={x.get(a("name")) for m in (orb,cap) for x in m.findall("uses-permission") if (x.get(a("name")) or "").startswith("android.permission.")}
assert perms==allowed,(perms,allowed)
for name in sorted(perms): E.SubElement(root,"uses-permission",{a("name"):name})
local=pkg+".permission.LOCAL_STOP"
E.SubElement(root,"permission",{a("name"):local,a("protectionLevel"):"signature"})
E.SubElement(root,"uses-permission",{a("name"):local})
app=E.SubElement(root,"application",{a("label"):"Hymn 本地联合演练",a("allowBackup"):"false",a("theme"):"@android:style/Theme.Material.Light.NoActionBar"})
# Declare the preview components explicitly. This avoids depending on the
# presence/shape of an <application> node in reconstructed library manifests.
# Only these allow-listed components are packaged; no module launcher filters
# or exported component surfaces are inherited.
component_specs = [
    ("activity", "top.jianpushibie.hymnstudio.orb.DemoActivity",
     {"configChanges": "orientation|screenSize|keyboardHidden"}),
    ("activity", "top.jianpushibie.hymnstudio.capture.CaptureDemoActivity",
     {"configChanges": "orientation|screenSize|keyboardHidden"}),
    ("service", "top.jianpushibie.hymnstudio.capture.LocalCaptureService",
     {"foregroundServiceType": "mediaProjection"}),
]
for kind, name, extra in component_specs:
    attrs = {a("name"): name, a("exported"): "false"}
    for key, value in extra.items():
        attrs[a(key)] = value
    E.SubElement(app, kind, attrs)
entry=E.SubElement(app,"activity",{a("name"):"top.jianpushibie.hymnstudio.hostpreview.HostPreviewActivity",a("exported"):"true"})
f=E.SubElement(entry,"intent-filter")
E.SubElement(f,"action",{a("name"):"android.intent.action.MAIN"})
E.SubElement(f,"category",{a("name"):"android.intent.category.LAUNCHER"})
expected_activities = {
    "top.jianpushibie.hymnstudio.orb.DemoActivity",
    "top.jianpushibie.hymnstudio.capture.CaptureDemoActivity",
    "top.jianpushibie.hymnstudio.hostpreview.HostPreviewActivity",
}
expected_services = {"top.jianpushibie.hymnstudio.capture.LocalCaptureService"}
actual_activities = {x.get(a("name")) for x in app.findall("activity")}
actual_services = {x.get(a("name")) for x in app.findall("service")}
assert actual_activities == expected_activities, (actual_activities, expected_activities)
assert actual_services == expected_services, (actual_services, expected_services)
assert all(x.get(a("exported")) == "false" for x in app.findall("activity") if x.get(a("name")) != "top.jianpushibie.hymnstudio.hostpreview.HostPreviewActivity")
assert all(x.get(a("exported")) == "false" for x in app.findall("service"))
out.parent.mkdir(parents=True,exist_ok=True)
E.ElementTree(root).write(out,encoding="utf-8",xml_declaration=True)
print("TASK20_HOSTPREVIEW_MANIFEST_OK",len(app.findall("activity")),len(app.findall("service")))
PY

cat > "$work/merged/HostPreviewActivity.java" <<'JAVA'
package top.jianpushibie.hymnstudio.hostpreview;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import java.util.concurrent.atomic.AtomicBoolean;
import top.jianpushibie.hymnstudio.safety.LocalEmergencyStop;
/**
 * Local-only integration harness. One exercise choice per process.
 * No network, remote input, audio, or actual remote-session grant.
 */
public final class HostPreviewActivity extends Activity {
    private static final AtomicBoolean occupied = new AtomicBoolean(false);
    private TextView status;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(24,32,24,24);
        status=new TextView(this);
        status.setText("本地联合演练：每次进程只允许选择一种演练。无联网、无远控。");
        panel.addView(status);
        Button orb=new Button(this); orb.setText("安全球本地演练");
        orb.setOnClickListener(v->open("top.jianpushibie.hymnstudio.orb.DemoActivity")); panel.addView(orb);
        Button capture=new Button(this); capture.setText("屏幕本地编码演练");
        capture.setOnClickListener(v->open("top.jianpushibie.hymnstudio.capture.CaptureDemoActivity")); panel.addView(capture);
        Button diagnostic=new Button(this); diagnostic.setText("共享停止核心（无媒体）");
        diagnostic.setOnClickListener(v->diagnose()); panel.addView(diagnostic);
        setContentView(panel);
    }
    private boolean reserve() {
        if(occupied.compareAndSet(false,true))return true;
        status.setText("本进程已选择演练，禁止切换或重叠启动。");return false;
    }
    private void open(String className) {
        if(!reserve())return;
        try { startActivity(new Intent().setClassName(getPackageName(),className)); }
        catch(RuntimeException e) { status.setText("启动失败，保留锁定；请停止应用进程。"); }
    }
    private void diagnose() {
        if(!reserve())return;
        LocalEmergencyStop fence=null;
        try {
            fence=new LocalEmergencyStop(()->{},()->{},()->{});
            LocalEmergencyStop a=fence,b=fence;
            LocalEmergencyStop.Marker m=a.registerMarker(),n=b.registerMarker();
            boolean before=a==b&&m!=null&&n!=null&&a.pendingCount()==2;
            a.stop();
            boolean pass=before&&b.stopped()&&b.pendingCount()==0&&!b.claimMarker(n)&&b.registerMarker()==null;
            status.setText(pass?"同一停止核心的两个本地标记客户端已锁定；不涉及真实媒体。":"共享核心诊断失败，已锁定。");
        } catch(RuntimeException e) { status.setText("诊断失败，已锁定。"); }
        finally { if(fence!=null)fence.close(); }
    }
}
JAVA

"$bt/aapt2" compile --dir "$src/orb/src/main/res" -o "$work/merged/res.zip"
"$bt/aapt2" link -I "$platform" --manifest "$work/merged/AndroidManifest.xml" --java "$work/generated" --custom-package top.jianpushibie.hymnstudio.orb --min-sdk-version 34 --target-sdk-version 34 --version-code 1 --version-name 'r15-r12-local-hostpreview' -o "$work/merged/resources.apk" "$work/merged/res.zip"

# Compile order matters: Java stop contracts first, Kotlin orb second, Java capture service last.
mapfile -d '' safety_sources < <(find "$src/safety/src/main/java" -name '*.java' -print0)
mapfile -d '' generated_sources < <(find "$work/generated" -name '*.java' -print0)
javac -source 8 -target 8 -bootclasspath "$lambda:$platform" -d "$work/classes" "${safety_sources[@]}" "${generated_sources[@]}"

mapfile -d '' preview_java_sources < <(find "$src/orb-preview/src/main/java" -name '*.java' -print0)
if (("${#preview_java_sources[@]}" == 0)); then echo "TASK20_HOSTPREVIEW_ORB_PREVIEW_JAVA_SOURCES_MISSING" >&2; exit 2; fi
javac -source 8 -target 8 -bootclasspath "$lambda:$platform" -classpath "$work/classes" -d "$work/classes" "${preview_java_sources[@]}"

mapfile -d '' kotlin_sources < <(find "$src/orb/src/main/java" -name '*.kt' ! -path '*/DemoActivity.kt' -print0)
mapfile -d '' preview_sources < <(find "$src/orb-preview/src/main/java" -name '*.kt' -print0)
if (("${#preview_sources[@]}" == 0)); then echo "TASK20_HOSTPREVIEW_ORB_PREVIEW_SOURCES_MISSING" >&2; exit 2; fi
"$khome/bin/kotlinc" -jvm-target 1.8 -no-stdlib -no-reflect -classpath "$platform:$stdlib:$work/classes" -d "$work/classes" "${kotlin_sources[@]}" "${preview_sources[@]}"

mapfile -d '' capture_sources < <(find "$src/capture/src/main/java" -name '*.java' -print0)
javac -source 8 -target 8 -bootclasspath "$lambda:$platform" -classpath "$work/classes:$stdlib" -d "$work/classes" "${capture_sources[@]}" "$work/merged/HostPreviewActivity.java"

jar cf "$work/merged/app.jar" -C "$work/classes" .
"$bt/d8" --release --min-api 34 --lib "$platform" --output "$work/dex" "$work/merged/app.jar" "$stdlib"
cp "$work/merged/resources.apk" "$work/merged/unaligned.apk"
(cd "$work/dex" && zip -q -0 "$work/merged/unaligned.apk" classes*.dex)
"$bt/zipalign" -f 4 "$work/merged/unaligned.apk" "$out/hostpreview.UNSIGNED.apk"
"$bt/zipalign" -c 4 "$out/hostpreview.UNSIGNED.apk"

keytool -genkeypair -noprompt -keystore "$work/qa-debug.keystore" -storepass android -keypass android -alias androiddebugkey -dname "CN=Android Debug,O=Android,C=US" -keyalg RSA -keysize 2048 -validity 10000
"$bt/apksigner" sign --ks "$work/qa-debug.keystore" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out "$out/hostpreview-debug.apk" "$out/hostpreview.UNSIGNED.apk"
"$bt/apksigner" verify --verbose "$out/hostpreview-debug.apk"
"$bt/aapt2" dump badging "$out/hostpreview-debug.apk" > "$out/hostpreview.badging.txt"
"$bt/aapt2" dump xmltree "$out/hostpreview-debug.apk" --file AndroidManifest.xml > "$out/hostpreview.manifest.txt"
"$bt/aapt2" dump resources "$out/hostpreview-debug.apk" > "$out/hostpreview.resources.txt"
grep -F "package: name='top.jianpushibie.hymnstudio.hostpreview'" "$out/hostpreview.badging.txt"
grep -F "targetSdkVersion:'34'" "$out/hostpreview.badging.txt"
grep -F "sdkVersion:'34'" "$out/hostpreview.badging.txt"
if grep -Eq 'android.permission.(INTERNET|RECORD_AUDIO|BIND_ACCESSIBILITY_SERVICE)' "$out/hostpreview.manifest.txt"; then echo HOSTPREVIEW_FORBIDDEN_PERMISSION; exit 1; fi

python3 - "$out" <<'PY'
import sys,zipfile,struct,pathlib,json,re
out=pathlib.Path(sys.argv[1]); apk=out/"hostpreview-debug.apk"
classes=[]
with zipfile.ZipFile(apk) as z:
    assert z.testzip() is None
    names=z.namelist(); assert len(names)==len(set(names))
    assert {"AndroidManifest.xml","resources.arsc","classes.dex"}<=set(names)
    assert not any(n.startswith("lib/") for n in names)
    for name in names:
        if not re.fullmatch(r"classes(?:[0-9]+)?\.dex",name): continue
        d=z.read(name)
        u=lambda i:struct.unpack_from("<I",d,i)[0]
        so,to,cn,co=[u(i) for i in (60,68,96,100)]
        def st(i):
            o=u(so+4*i)
            while d[o]&128:o+=1
            o+=1
            return d[o:d.index(b"\0",o)].decode("ascii","replace")
        classes.extend(st(u(to+4*u(co+32*i))) for i in range(cn))
assert len(classes)==len(set(classes)), "duplicate DEX class definitions"
pre="Ltop/jianpushibie/hymnstudio/"
required=["safety/LocalEmergencyStop;","safety/SessionStopBridge;","orb/AndroidEmergencyOrb;","orb/DemoActivity;","orb/PreviewStopFactory;","capture/CaptureDemoActivity;","capture/LocalCaptureService;","hostpreview/HostPreviewActivity;"]
for c in required: assert classes.count(pre+c)==1,(c,classes.count(pre+c))
assert any(x.startswith("Lkotlin/") for x in classes)
res=(out/"hostpreview.resources.txt").read_text()
assert "drawable/emergency_orb" in res and "drawable/ic_stop_notification" in res
report={"package":"top.jianpushibie.hymnstudio.hostpreview","defined_classes":len(classes),"duplicate_classes":0,"local_emergency_stop_definitions":classes.count(pre+"safety/LocalEmergencyStop;"),"kotlin_classes":sum(x.startswith("Lkotlin/") for x in classes),"runtime_tested":False,"production_signed":False}
(out/"hostpreview.class_inventory.json").write_text(json.dumps(report,indent=2)+"\n")
print("TASK20_SINGLE_PROCESS_HOSTPREVIEW_DEX_OK",report["defined_classes"],report["local_emergency_stop_definitions"],report["kotlin_classes"])
PY
(
  cd "$out"
  sha256sum hostpreview.UNSIGNED.apk hostpreview-debug.apk hostpreview.class_inventory.json > hostpreview.SHA256SUMS.txt
  sha256sum -c hostpreview.SHA256SUMS.txt
)
echo TASK20_R15_R12_SINGLE_PROCESS_HOSTPREVIEW_BUILD_OK
