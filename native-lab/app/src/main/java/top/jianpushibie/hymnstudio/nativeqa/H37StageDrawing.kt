package top.jianpushibie.hymnstudio.nativeqa

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.*

/** Exact H37 stageGetWaveProfile (core_05:752), an ornamental progress
 * contour, not PCM or a fabricated spectrum. The audio clock remains P04. */
internal object H37StageDrawingMath {
    fun hash(s:String):Long {
        var h=2166136261L
        for(ch in s)h=((h xor ch.code.toLong())*16777619L) and 0xffffffffL
        return h
    }
    fun profile(songKey:String="idle"):DoubleArray {
        var h=hash(songKey.ifEmpty{"default"})
        return DoubleArray(48){i->
            h=(h*1664525L+1013904223L) and 0xffffffffL
            val rnd=(h%1000)/1000.0
            val arch=.35+.65*sin((i+1)/49.0*PI)
            val phrase=.62+.38*abs(sin(i*.42+(h%7)))
            ((.28+.72*rnd)*arch*phrase).coerceIn(.20,1.0)
        }
    }
}
internal class H37StageDrawing(ctx:Context,private val theme:H37Theme,private val kind:String,private val px:Double):View(ctx){
    private val p=Paint(Paint.ANTI_ALIAS_FLAG)
    private val profile=H37StageDrawingMath.profile()
    private fun c(k:String)=theme.c(k)
    private fun rgb(s:String)=Color.parseColor(s)
    private fun set(col:Int,a:Double=1.0,stroke:Float=0f){
        p.shader=null;p.color=col;p.alpha=(a*255).roundToInt().coerceIn(0,255)
        p.style=if(stroke>0)Paint.Style.STROKE else Paint.Style.FILL;p.strokeWidth=stroke
        p.strokeCap=Paint.Cap.ROUND;p.strokeJoin=Paint.Join.ROUND
    }
    private fun contrast(col:Int,bg:Int,min:Double=3.5):Int {
        fun lum(arg:Int):Double {
            fun lin(n:Int):Double {val v=n/255.0;return if(v<=.04045)v/12.92 else ((v+.055)/1.055).pow(2.4)}
            return .2126*lin(Color.red(arg))+.7152*lin(Color.green(arg))+.0722*lin(Color.blue(arg))
        }
        fun rat(a:Int,b:Int):Double{val x=lum(a);val y=lum(b);return (max(x,y)+.05)/(min(x,y)+.05)}
        if(rat(col,bg)>=min)return col
        val anchor=rgb(if(lum(bg)>.40)"#182039" else "#FFF6E8")
        var out=col
        for(j in 1..12){
            val t=j/12.0
            fun f(a:Int,b:Int)=(a+(b-a)*t).roundToInt()
            out=Color.rgb(f(Color.red(col),Color.red(anchor)),f(Color.green(col),Color.green(anchor)),f(Color.blue(col),Color.blue(anchor)))
            if(rat(out,bg)>=min)break
        }
        return out
    }
    private fun visual(k:String)=contrast(c(k),c("rowBg"))
    override fun onDraw(canvas:Canvas){
        super.onDraw(canvas)
        val w=width.toFloat();val h=height.toFloat();if(w<=0||h<=0)return
        when(kind){
            "vinyl"->vinyl(canvas,w,h)
            "wave"->wave(canvas,w,h)
            "cross"->cross(canvas,w,h)
        }
    }
    // studioRC4DrawVinyl: the real paused state has angle 0, arm 26°, drive 0.
    private fun vinyl(cv:Canvas,w:Float,h:Float){
        val cx=w*.5f;val cy=h*.5f;val r=min(w,h)*.39f;val sc=min(w,h)/176f
        val accent=visual("textAccent");val sec=visual("badgeEnd");val cov=contrast(accent,c("surface"))
        set(cov,.07);cv.drawCircle(cx,cy,r+10*sc,p)
        set(c("surfaceStroke"),.68,max(1.2f,1.3f*sc));cv.drawCircle(cx,cy,r+3*sc,p)
        for(k in 0 until 24){val ang=k/24.0*2*PI;val inner=r+4*sc;val outer=inner+13*sc*.10f
            set(when(k%3){0->accent;1->sec;else->cov},.35,max(1.5f,2*sc))
            cv.drawLine(cx+cos(ang).toFloat()*inner,cy+sin(ang).toFloat()*inner,cx+cos(ang).toFloat()*outer,cy+sin(ang).toFloat()*outer,p)
        }
        set(rgb("#0A0D14"));cv.drawCircle(cx,cy,r,p)
        for(i in 0..3){set(c("surfaceStroke"),.44,max(1f,.85f*sc));cv.drawCircle(cx,cy,r*(.56f+i*.095f),p)}
        val s=r*.74f;val rf=RectF(cx-s,cy-s,cx+s,cy+s)
        set(Color.WHITE,.16,5*sc);cv.drawArc(rf,-32f,38f,false,p);cv.drawArc(rf,148f,38f,false,p)
        set(accent,.82,1.6f*sc);cv.drawCircle(cx,cy,r,p)
        val ax=w-14*sc;val ay=14*sc
        cv.save();cv.rotate(26f,ax,ay)
        set(c("surfaceStroke"));cv.drawCircle(ax,ay,7*sc,p)
        set(accent);cv.drawCircle(ax,ay,3.2f*sc,p)
        set(c("textSecondary"),.96,2.3f*sc);cv.drawLine(ax,ay,ax-12*sc,ay+50*sc,p);cv.drawLine(ax-12*sc,ay+50*sc,ax-25*sc,ay+64*sc,p)
        set(accent);cv.drawCircle(ax-25*sc,ay+64*sc,3.6f*sc,p);cv.restore()
    }
    // stageDrawWaveformBarPixels, idle ratio zero; 48 exact seeded bars.
    private fun wave(cv:Canvas,w:Float,h:Float){
        fun u(n:Double)=floor(n*px+.5).toFloat()
        val pad=max(4f,u(6.0));val gap=max(1.2f,u(2.2));val bw=max(2f,(w-pad*2-gap*47)/48)
        for(i in 0 until 48){
            val bx=pad+i*(bw+gap);val bh=max(u(4.0),min(h-u(4.0),h*.80f*profile[i].toFloat()));val by=(h-bh)/2
            if(i==0)set(visual("textAccent"),.96)else set(c("surfaceStroke"),if(theme.palette.light).68 else .55)
            cv.drawRoundRect(bx,by,bx+bw,by+bh,bw*.5f,bw*.5f,p)
        }
        set(visual("textAccent"),.28);cv.drawCircle(pad,h*.5f,u(6.5),p)
        val spark=when(theme.palette.key){"oled"->"#FFF0FA";"paper"->"#843918";"white"->"#3B46A8";"forest"->"#EBFFF2";"warm"->"#FFF1D2";else->"#E4FFF9"}
        set(rgb(spark),.98);cv.drawCircle(pad,h*.5f,u(2.8),p)
        set(visual("textAccent"),.32);cv.drawRoundRect(pad,h-2,w-pad,h-1,1f,1f,p)
    }
    // Static ruby asset silhouette and bevel from studioGetRubyCrossAssets.
    // Directional beams, breathing and hit response belong to P05, not claimed here.
    private fun cross(cv:Canvas,w:Float,h:Float){
        val s=min(w,h)*.76f
        set(Color.WHITE);p.shader=RadialGradient(w/2,h/2,min(w,h)/2,intArrayOf(Color.argb(58,235,58,76),Color.argb(46,215,32,54),Color.argb(22,185,20,40),Color.argb(0,150,14,30)),floatArrayOf(0f,.38f,.72f,1f),Shader.TileMode.CLAMP)
        cv.drawCircle(w/2,h/2,min(w,h)/2,p);p.shader=null
        cv.save();cv.translate((w-s)/2,(h-s)/2);cv.scale(s,s)
        val cx=.5f;val t=.09f;val b=.91f;val y=.355f;val v=.068f;val e=.104f;val q=.064f;val eh=.094f;val l=cx-.345f;val r=cx+.345f;val cr=.036f
        val path=Path().apply{
            moveTo(cx-e,t+cr);quadTo(cx,t-.015f,cx+e,t+cr);quadTo(cx+v,y-q*1.35f,cx+v,y-q)
            quadTo(cx+v*1.45f,y-q,r-cr,y-eh);quadTo(r+.015f,y,r-cr,y+eh);quadTo(cx+v*1.45f,y+q,cx+v,y+q)
            quadTo(cx+v,y+q*1.65f,cx+e*1.04f,b-cr);quadTo(cx,b+.018f,cx-e*1.04f,b-cr)
            quadTo(cx-v,y+q*1.65f,cx-v,y+q);quadTo(cx-v*1.45f,y+q,l+cr,y+eh);quadTo(l-.015f,y,l+cr,y-eh)
            quadTo(cx-v*1.45f,y-q,cx-v,y-q);quadTo(cx-v,y-q*1.35f,cx-e,t+cr);close()
        }
        fun grad(colors:Array<String>,stops:FloatArray)=LinearGradient(l,t,r,b,colors.map(::rgb).toIntArray(),stops,Shader.TileMode.CLAMP)
        set(rgb("#2A030B"),.34);cv.save();cv.translate(.016f,.026f);cv.drawPath(path,p);cv.restore()
        for(i in 5 downTo 1){set(rgb(if(i>2)"#650518" else "#A20B27"));cv.save();cv.translate(.008f*i,.011f*i);cv.drawPath(path,p);cv.restore()}
        set(rgb("#FFB982"),1.0,max(1f/s,.060f));cv.drawPath(path,p)
        set(Color.WHITE);p.shader=grad(arrayOf("#FFF0E6","#FF526B","#D20C35","#850522"),floatArrayOf(0f,.32f,.72f,1f));cv.drawPath(path,p);p.shader=null
        cv.save();cv.clipPath(path)
        p.shader=RadialGradient(cx-.04f,y-.04f,.36f,intArrayOf(Color.argb(135,255,196,204),Color.argb(58,255,108,125),Color.argb(0,185,18,40)),floatArrayOf(0f,.48f,1f),Shader.TileMode.CLAMP)
        cv.drawCircle(cx-.04f,y-.04f,.38f,p)
        p.shader=LinearGradient(cx-e,0f,cx+e,0f,intArrayOf(Color.argb(190,255,218,210),Color.argb(0,255,80,90),Color.argb(0,255,80,90),Color.argb(175,84,0,24)),floatArrayOf(0f,.24f,.62f,1f),Shader.TileMode.CLAMP);cv.drawPath(path,p)
        set(rgb("#FFF6ED"),.88,max(1f/s,.024f));cv.drawLine(cx-v*.36f,t+.08f,cx-v*.36f,b-.14f,p);cv.drawLine(l+.07f,y-q*.36f,r-.10f,y-q*.36f,p)
        set(Color.WHITE);p.shader=RadialGradient(cx,y,.16f,intArrayOf(Color.argb(125,255,238,215),Color.argb(0,255,140,150)),floatArrayOf(0f,1f),Shader.TileMode.CLAMP);cv.drawCircle(cx,y,.16f,p)
        cv.restore();set(Color.WHITE,1.0,max(1f/s,.025f));p.shader=grad(arrayOf("#FFF3D4","#E6A94B","#F9DF9F","#9C5B1A"),floatArrayOf(0f,.35f,.70f,1f));cv.drawPath(path,p);p.shader=null;cv.restore()
    }
}
