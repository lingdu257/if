// Hymn Studio Task20 V52 business-only local signer for AutoX.js V7.2.5.
// Frozen business candidate only. Not the integrated remote-assistance APK; no OTA.
// No network, no root, no new keys, no password persistence or logging.
(function () {
    var apkName = 'HymnStudio_V52_Task20_业务候选_UNSIGNED.apk';
    var expectedHash = '8e1581aa1aa33dbc4ca2386f9bacf628a17c8a4e150fd45b41bb6f16beaf2fe4';
    var expectedCert = '0a020777699375475be2499ded262ffef1a06f3106cee82a6acf981d67db5075';
    var download = '/sdcard/Download/';
    var keyPath = '/sdcard/脚本/.keyStore/HymnStudioOTA.bks';
    var output = new java.io.File(download + 'HymnStudio_V52_Task20_业务测试_SIGNED.apk');
    var temp = new java.io.File(download + 'HymnStudio_V52_Task20_业务测试.signing.tmp.apk');
    var ownTemp = false;
    var stage = '检查文件';
    var storeChars = null, keyChars = null, stream = null;
    function hex(bytes) {
        var s = '';
        for (var i=0; i<bytes.length; i++) {
            var v=Number(bytes[i])&255; s+=(v<16?'0':'')+v.toString(16);
        }
        return s;
    }
    function certHash(c) {
        return hex(java.security.MessageDigest.getInstance('SHA-256').digest(c.getEncoded()));
    }
    function fileHash(file) {
        var input=new java.io.FileInputStream(file);
        try {
            var md=java.security.MessageDigest.getInstance('SHA-256');
            var buf=java.lang.reflect.Array.newInstance(java.lang.Byte.TYPE,65536);
            var n; while((n=input.read(buf))!==-1) md.update(buf,0,n);
            return hex(md.digest());
        } finally {input.close();}
    }
    var expectedPackage='top.jianpushibie.hymnstudio.autox', expectedVersion=2;
    function archiveInfo(file, flags) {
        var p=context.getPackageManager().getPackageArchiveInfo(String(file.getAbsolutePath()),flags);
        if(!p || String(p.packageName)!==expectedPackage || Number(p.versionCode)!==expectedVersion) throw Error('候选包名或版本不一致');
        return p;
    }
    function checkInstalled() {
        var p=null;
        try {p=context.getPackageManager().getPackageInfo(expectedPackage,64);}
        catch(e) {
            // A missing app is not a reason to use another signing key.
            // Other query failures must fail closed.
            var ex=e.javaException || e;
            if(String(ex.getClass && ex.getClass().getName())!=='android.content.pm.PackageManager$NameNotFoundException') throw e;
        }
        if(!p) return;
        if(Number(p.versionCode)>expectedVersion) throw Error('当前已安装版本高于候选，禁止降级');
        var sig=p.signatures;
        if(!sig || Number(sig.length)!==1 || hex(java.security.MessageDigest.getInstance('SHA-256').digest(sig[0].toByteArray()))!==expectedCert) throw Error('当前安装签名不一致');
    }
    function clearChars(chars) {
        if(chars) for(var i=0;i<chars.length;i++) chars[i]='\u0000';
    }
    try {
        var path=download+apkName;
        if(!files.exists(path)) {
            path=dialogs.rawInput('修复版 APK 完整路径',path);
            if(path===null || path===undefined || !String(path).trim()) return;
        }
        var input=new java.io.File(String(path));
        if(!input.isFile() || fileHash(input)!==expectedHash) throw Error('修复版 APK 不存在或 SHA-256 不一致');
        stage='核对业务候选及已安装版本';
        archiveInfo(input,0); checkInstalled();
        if(!dialogs.confirm('仅生成业务测试签名包','本次仅签名已锁定的V52业务候选（版本代码2），不是正式统一APK，不自动安装、不发布、不OTA。若在主手机安装同包名测试包可能覆盖现有应用；建议先备份并使用备用机。继续签名？')) return;
        if(!files.exists(keyPath)) {
            var found=dialogs.rawInput('原 BKS 签名文件完整路径',keyPath);
            if(found===null || found===undefined || !String(found).trim()) return;
            keyPath=String(found);
        }
        var keyFile=new java.io.File(keyPath);
        if(!keyFile.isFile()) throw Error('找不到原 BKS 文件');
        if(output.exists()||temp.exists()) throw Error('下载目录已有同名输出或临时文件；请先移走旧文件，避免覆盖');
        stage='确认 AutoX 内置签名组件';
        var cl=context.getClassLoader();
        cl.loadClass('com.android.apksig.ApkSigner$Builder');
        cl.loadClass('com.android.apksig.ApkSigner$SignerConfig$Builder');
        cl.loadClass('com.android.apksig.ApkVerifier$Builder');
        stage='读取原 BKS 密钥库';
        var pw=dialogs.rawInput('输入原密钥库密码（仅本机使用，不要截图）','');
        if(pw===null || pw===undefined) return;
        storeChars=new java.lang.String(String(pw)).toCharArray(); pw=null;
        var ks=java.security.KeyStore.getInstance('BKS');
        stream=new java.io.FileInputStream(keyFile);
        try {ks.load(stream,storeChars);} finally {stream.close();stream=null;}
        stage='比对原证书 SHA-256';
        var it=ks.aliases(),alias=null,cert=null;
        while(it.hasMoreElements()) {
            var candidate=String(it.nextElement());
            if(!ks.isKeyEntry(candidate)) continue;
            var c=ks.getCertificate(candidate);
            if(c && certHash(c)===expectedCert) {alias=candidate;cert=c;break;}
        }
        if(alias===null) throw Error('该签名文件不包含原 APK 证书，已停止，不能更换签名');
        stage='解锁原私钥';
        var key=null;
        try {key=ks.getKey(alias,storeChars);} catch(ignore) {}
        if(!key) {
            var kp=dialogs.rawInput('输入原别名密码（仅本机使用，不要截图）','');
            if(kp===null || kp===undefined) return;
            keyChars=new java.lang.String(String(kp)).toCharArray();kp=null;
            key=ks.getKey(alias,keyChars);
        }
        if(!key || !cl.loadClass('java.security.PrivateKey').isInstance(key)) throw Error('无法读取原私钥');
        stage='原证书重新签名';
        if(!temp.createNewFile()) throw Error('无法安全建立临时输出文件');
        ownTemp=true;
        var certs=new java.util.ArrayList();certs.add(cert);
        var sc=new Packages.com.android.apksig.ApkSigner$SignerConfig$Builder('CERT',key,certs).build();
        var signers=new java.util.ArrayList();signers.add(sc);
        var builder=new Packages.com.android.apksig.ApkSigner$Builder(signers);
        builder.setInputApk(input);builder.setOutputApk(temp);
        builder.setMinSdkVersion(27);
        builder.setV1SigningEnabled(true);builder.setV2SigningEnabled(true);
        builder.setV3SigningEnabled(false);builder.setV4SigningEnabled(false);
        builder.build().sign();
        stage='验证签名与证书';
        var result=new Packages.com.android.apksig.ApkVerifier$Builder(temp).build().verify();
        var cs=result.getSignerCertificates();
        if(!result.isVerified() || !result.isVerifiedUsingV2Scheme() || cs.size()!==1 || certHash(cs.get(0))!==expectedCert) throw Error('签名或原证书验证失败');
        archiveInfo(temp,0);
        if(fileHash(input)!==expectedHash) throw Error('输入APK在签名时变化');
        if(output.exists() || !temp.renameTo(output)) throw Error('不能安全保存最终 APK');
        ownTemp=false;
        dialogs.alert('业务测试包签名验证成功','文件：\n'+output.getAbsolutePath()+'\nSHA-256：'+fileHash(output)+'\n\n仅业务测试包，未自动安装或发布。');
    } catch(e) {
        // Avoid printing exception data or anything that could expose a password.
        var msg='请核对 APK、原签名文件、密码、存储权限或 AutoX 签名组件。';
        if(stage==='核对业务候选及已安装版本') msg='包名、版本或已安装签名不匹配，或者版本查询失败；已停止。不要卸载旧应用或强制降级。';
        if(stage==='比对原证书 SHA-256') msg='原证书不匹配或无法读取；请勿创建新签名。';
        dialogs.alert('签名未完成','失败阶段：'+stage+'\n'+msg+'\n未覆盖原 APK 或原签名文件。');
    } finally {
        if(stream) try{stream.close();}catch(ignore2){}
        try{clearChars(storeChars);clearChars(keyChars);}catch(ignore3){}
        if(ownTemp) try{temp.delete();}catch(ignore4){}
    }
})();
