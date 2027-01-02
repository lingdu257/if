/* Run only the pure source manager in a restricted VM with fake store/bitmap. */
const fs=require("fs"),vm=require("vm");
const src=fs.readFileSync("work37/hotfix/apk_theme_backgrounds.js","utf8");
const catalog=src.slice(src.indexOf("var THEME_BG_CATALOG ="),src.indexOf("// ==================== Rhino"));
const manager=src.slice(src.indexOf("var Manager ="),src.indexOf('    if (typeof module !== "undefined"'));
const rnd=[0,.99,.4,.1,.7,.65,.25,.33,.8,.03,.5,.56];let pos=0;
const sandbox={Math:Object.assign(Object.create(Math),{random:()=>rnd[pos++%rnd.length]}),
 paintThemeWallpaper:(key,index,width,height)=>({key,index,width,height,isRecycled:()=>false})};
vm.createContext(sandbox);vm.runInContext(catalog+"\n"+manager,sandbox);
const m=sandbox.Manager;const settings={"v53.bgLast.cyber":0,"v53.bgLast.warm":7};const store={get:(k,d)=>settings[k]??d,put:(k,v)=>settings[k]=v};
const rows=[];
function run(action,args,fn){rows.push([action,...args,String(fn()),m.mode,JSON.stringify(settings)]);}
run("resolve",["cyber"],()=>m.resolveVariantIndex("cyber",store));
run("resolve",["cyber"],()=>m.resolveVariantIndex("cyber",store));
run("resolve",["unknown"],()=>m.resolveVariantIndex("unknown",store));
run("resolve",["warm"],()=>m.resolveVariantIndex("warm",store));
run("configure",["3"],()=>{m.configure("3");return "-";});
run("resolve",["cyber"],()=>m.resolveVariantIndex("cyber",store));
run("reroll",["cyber"],()=>m.reroll("cyber",store).index);
run("resolve",["cyber"],()=>m.resolveVariantIndex("cyber",store));
run("configure",["song"],()=>{m.configure("song");return "-";});
run("song",["cyber","song1"],()=>m.onSongChanged("cyber","song1",store));
run("song",["warm","song1"],()=>m.onSongChanged("warm","song1",store));
run("song",["warm","song2"],()=>m.onSongChanged("warm","song2",store));
run("reroll",["warm"],()=>m.reroll("warm",store).index);
run("song",["warm",""],()=>m.onSongChanged("warm","",store));
run("configure",["invalid"],()=>{m.configure("invalid");return "-";});
run("name",["warm"],()=>m.getCurrentName("warm",store));
console.log(JSON.stringify({rnd,rows,bake:[[-1,1080,2400],[9,2400,1080],[3,0,0],[2,100,80],[0,719,1279],[7,300,5000]].map(([i,w,h])=>{const b=m.getWallpaperBitmapByIndex("cyber",i,w,h);return [i,w,h,b.index,b.width,b.height];})},null,2));
