/* Execute the source-owned, bounded deterministic drawing functions in Node.
 * Canvas/Paint/etc are mock recording objects; absolutely no Android/network APIs.
 * Output a SHA256 of typed float32 Canvas parameters and paint/path state.
 */
const fs=require("fs"),vm=require("vm"),crypto=require("crypto");
const source=fs.readFileSync(process.argv[2],"utf8");
const a=source.indexOf("    function packArgb("), z=source.indexOf("    var Manager =",a);
const code=source.slice(a,z);
const fbuf=new DataView(new ArrayBuffer(4));
function f(n){fbuf.setFloat32(0,n);return fbuf.getInt32(0);}
function vals(a){return a.map(f).join(",");}
class Paint {
  static ANTI_ALIAS_FLAG=1; static DITHER_FLAG=4;
  static Style={FILL:"FILL",STROKE:"STROKE"}; static Cap={BUTT:"BUTT",ROUND:"ROUND"};
  constructor(flags){this.flags=flags;this.ink=0xff000000|0;this.stroke=0;this.style="FILL";this.cap="BUTT";this.shader=null;this.blur=null;}
  setARGB(a,r,g,b){this.ink=((a<<24)|(r<<16)|(g<<8)|b)|0;}
  setStrokeWidth(x){this.stroke=x;}
  setStyle(x){this.style=x;}
  setStrokeCap(x){this.cap=x;}
  setShader(x){this.shader=x;}
  setMaskFilter(x){this.blur=x;}
  trace(){
    const s=this.shader,b=this.blur;
    return [this.flags,this.ink,this.style,this.cap,f(this.stroke),
      s?[s.kind,vals(s.geometry),s.colors.join(","),vals(s.positions)].join(":"):"-",
      b?[b.kind,f(b.radius)].join(":"):"-"].join("|");
  }
}
class BlurMaskFilter {static Blur={NORMAL:"NORMAL"};constructor(radius,kind){this.radius=radius;this.kind=kind;}}
class LinearGradient{constructor(x0,y0,x1,y1,colors,positions,tile){Object.assign(this,{kind:"linear",geometry:[x0,y0,x1,y1],colors,positions});}}
class RadialGradient{constructor(x,y,r,colors,positions,tile){Object.assign(this,{kind:"radial",geometry:[x,y,r],colors,positions});}}
class RectF{constructor(...args){this.v=args;}}
class Path{
  constructor(){this.ops=[];}
  moveTo(...args){this.ops.push(["M",args]);}
  lineTo(...args){this.ops.push(["L",args]);}
  quadTo(...args){this.ops.push(["Q",args]);}
  cubicTo(...args){this.ops.push(["C",args]);}
  close(){this.ops.push(["Z",[]]);}
}
class Canvas{
  constructor(bmp){this.bmp=bmp;}
  emit(k,a=[],p=null,path=null){
    this.bmp.count++;
    let line=[k,vals(a),p?p.trace():"-",path?path.ops.map(([k,v])=>k+":"+vals(v)).join(";"):"-"].join("|")+"\n";
    this.bmp.hash.update(line);
    if(process.env.H37_TRACE==="1")this.bmp.trace.push(line);
  }
  save(){this.emit("save");}
  restore(){this.emit("restore");}
  translate(...a){this.emit("translate",a);}
  scale(...a){this.emit("scale",a);}
  rotate(...a){this.emit("rotate",a);}
  drawRect(x,y,u,v,p){this.emit("rect",[x,y,u,v],p);}
  drawCircle(x,y,r,p){this.emit("circle",[x,y,r],p);}
  drawLine(x,y,u,v,p){this.emit("line",[x,y,u,v],p);}
  drawOval(r,p){this.emit("oval",r.v,p);}
  drawRoundRect(r,rx,ry,p){this.emit("roundRect",[...r.v,rx,ry],p);}
  drawArc(r,start,sweep,center,p){this.emit("arc",[...r.v,start,sweep,center?1:0],p);}
  drawPath(path,p){this.emit("path",[],p,path);}
}
const Bitmap={Config:{ARGB_8888:"ARGB_8888"},createBitmap(w,h){return {w,h,count:0,hash:crypto.createHash("sha256"),trace:[]};}};
const sandbox={Bitmap,Canvas,Paint,Path,RectF,LinearGradient,RadialGradient,BlurMaskFilter,Shader:{TileMode:{CLAMP:"CLAMP"}},
  toIntArray:a=>a.map(v=>v|0),toFloatArray:a=>a.map(Math.fround)};
vm.createContext(sandbox);vm.runInContext(code,sandbox,{timeout:1000});
const themes=["cyber","oled","paper","white","forest","warm"], sizes=[[486,1080],[1080,486],[800,800]];
console.log("theme\tvariant\tw\th\tcommands\tsha256");
for(const theme of themes)for(let v=0;v<8;v++)for(const [w,h] of sizes){
  const bmp=sandbox.paintThemeWallpaper(theme,v,w,h);
  console.log([theme,v,w,h,bmp.count,bmp.hash.digest("hex")].join("\t"));
  if(process.env.H37_TRACE==="1")fs.writeFileSync(`/tmp/h37-trace-${theme}-${v}-${w}x${h}.txt`,bmp.trace.join(""));
}
