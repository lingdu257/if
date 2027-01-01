from pathlib import Path
import re, xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]
manifest=ET.parse(root/'app/src/main/AndroidManifest.xml').getroot()
ns='{http://schemas.android.com/apk/res/android}'
assert not list(manifest.findall('uses-permission')) and not list(manifest.findall('uses-permission-sdk-23'))
assert not manifest.get(ns+'sharedUserId')
app=manifest.find('application')
assert app.get(ns+'allowBackup')=='false' and app.get(ns+'usesCleartextTraffic')=='false'
for c in app:
    assert c.tag=='activity' and c.get(ns+'name')=='.LabActivity' and c.get(ns+'exported')=='true'
assert 'applicationId = "top.jianpushibie.hymnstudio.nativeqa"' in (root/'app/build.gradle.kts').read_text()
for name in (root/'app/src/main').rglob('*'):
    if name.is_file():
        s=name.read_text(encoding='utf-8')
        assert not re.search(r'https?://(?!schemas\.android\.com)|getExternalStorage|/sdcard|Runtime\.getRuntime|java\.net\.|android\.permission\.INTERNET',s),name
print('PASS static manifest/source isolation (not assembled APK or runtime proof)')
