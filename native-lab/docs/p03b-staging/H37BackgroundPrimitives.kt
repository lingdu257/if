package top.jianpushibie.hymnstudio.nativeqa

import android.graphics.*
import kotlin.math.*

/** Direct Canvas translation of H37 apk_theme_backgrounds.js, first six drawing helpers.
 * All geometry is calculated in Double like JS then converted at the native Canvas boundary.
 * No runtime JavaScript, no network, no approximated substitute wallpaper.
 */
internal class H37BackgroundPrimitives(private val cv:Canvas, private val w:Double, private val h:Double) {
    private fun jsRound(v:Double)=floor(v+.5).toInt()
    private fun color(hex:String,alpha:Int=255):Int {
        val raw=hex.removePrefix("#").takeLast(6).let{if(it.length==3)it.map{c->"$c$c"}.joinToString("")else it}
        val rgb=raw.toIntOrNull(16)?:0x0D1928
        return (alpha.coerceIn(0,255) shl 24) or rgb
    }
    private fun paint(dither:Boolean=false)=Paint(Paint.ANTI_ALIAS_FLAG or if(dither) Paint.DITHER_FLAG else 0)
    private fun linear(x0:Double,y0:Double,x1:Double,y1:Double,hex:List<String>,a:List<Int>?,pos:List<Double>)=
        LinearGradient(x0.toFloat(),y0.toFloat(),x1.toFloat(),y1.toFloat(),IntArray(hex.size){color(hex[it],a?.get(it)?:255)},FloatArray(pos.size){pos[it].toFloat()},Shader.TileMode.CLAMP)
    private fun radial(cx:Double,cy:Double,r:Double,hex:List<String>,a:List<Int>?,pos:List<Double>)=
        RadialGradient(cx.toFloat(),cy.toFloat(),max(1.0,r).toFloat(),IntArray(hex.size){color(hex[it],a?.get(it)?:255)},FloatArray(pos.size){pos[it].toFloat()},Shader.TileMode.CLAMP)
    private fun blur(radius:Double)=BlurMaskFilter(radius.toFloat(),BlurMaskFilter.Blur.NORMAL)
    private fun rng(seed:Int):()->Double {
        var s=if(seed==0)1337L else seed.toLong() and 0xffffffffL
        return {s=(s*1664525L+1013904223L) and 0xffffffffL;(s and 0x0fffffffL).toDouble()/0x10000000L}
    }
    private fun rect(x0:Double,y0:Double,x1:Double,y1:Double,p:Paint)=cv.drawRect(x0.toFloat(),y0.toFloat(),x1.toFloat(),y1.toFloat(),p)
    private fun circle(x:Double,y:Double,r:Double,p:Paint)=cv.drawCircle(x.toFloat(),y.toFloat(),r.toFloat(),p)
    private fun line(x0:Double,y0:Double,x1:Double,y1:Double,p:Paint)=cv.drawLine(x0.toFloat(),y0.toFloat(),x1.toFloat(),y1.toFloat(),p)
    private fun Path.m(x:Double,y:Double)=moveTo(x.toFloat(),y.toFloat())
    private fun Path.l(x:Double,y:Double)=lineTo(x.toFloat(),y.toFloat())
    fun fillSkyGradient(hex:List<String>,pos:List<Double>,slantX:Double=0.0){
        val p=paint(true);p.shader=linear(w*slantX,0.0,w*(1-slantX)*.25,h,hex,null,pos)
        rect(0.0,0.0,w,h,p)
    }
    fun drawGlow(cx:Double,cy:Double,rx:Double,ry:Double,hex:String,alphaMax:Int,midStop:Double=.48){
        val p=paint(true)
        p.shader=radial(0.0,0.0,1.0,List(3){hex},listOf(alphaMax,jsRound(alphaMax*.42),0),listOf(0.0,if(midStop==0.0).48 else midStop,1.0))
        val saved=cv.save()
        try{cv.translate(cx.toFloat(),cy.toFloat());cv.scale(max(1.0,rx).toFloat(),max(1.0,ry).toFloat());circle(0.0,0.0,1.0,p)}finally{cv.restoreToCount(saved)}
    }
    fun drawGodRays(ox:Double,oy:Double,angleDeg:Double,rayCount:Int,spreadDeg:Double,length:Double,widthBase:Double,hex:String,alpha:Int,seed:Int){
        val r=rng(seed);val p=paint(true);p.maskFilter=blur(max(8.0,widthBase*.32))
        for(i in 0 until rayCount){
            val frac=if(rayCount>1)i.toDouble()/(rayCount-1)-.5 else 0.0
            val ang=(angleDeg+frac*spreadDeg+(r()-.5)*4)*PI/180
            val len=length*(.76+r()*.32);val rw=widthBase*(.65+r()*.70)
            val ex=ox+cos(ang)*len;val ey=oy+sin(ang)*len;val nx=-sin(ang);val ny=cos(ang)
            val path=Path().apply{m(ox-nx*rw*.22,oy-ny*rw*.22);l(ox+nx*rw*.22,oy+ny*rw*.22);l(ex+nx*rw*1.15,ey+ny*rw*1.15);l(ex-nx*rw*1.15,ey-ny*rw*1.15);close()}
            val aRay=jsRound(alpha*(.55+r()*.45))
            p.shader=linear(ox,oy,ex,ey,List(3){hex},listOf(aRay,jsRound(aRay*.46),0),listOf(0.0,.42,1.0))
            cv.drawPath(path,p)
        }
        p.maskFilter=null;p.shader=null
        val dp=paint();val unit=min(w,h)/420
        repeat(26){
            val angD=(angleDeg+(r()-.5)*spreadDeg*1.1)*PI/180
            val dist=length*(.12+r()*.72)
            val px=ox+cos(angD)*dist+(r()-.5)*widthBase*1.2
            val py=oy+sin(angD)*dist+(r()-.5)*widthBase*.8
            dp.color=color(hex,jsRound(alpha*(.5+r()*.7)));circle(px,py,(.8+r()*1.6)*unit,dp)
        }
    }
    fun drawStarField(count:Int,seed:Int,hexA:String,hexB:String?,maxAlpha:Int,yMaxRatio:Double=.78){
        val r=rng(seed);val p=paint();val yLim=h*(if(yMaxRatio==0.0).78 else yMaxRatio);val unit=min(w,h)/420
        for(i in 0 until count){
            val x=r()*w;val y=r().pow(.85)*yLim;val radius=(.55+r().pow(2.2)*2.1)*unit
            val a=jsRound(maxAlpha*(.30+.70*r())*(1-y/yLim*.28));val col=if(i%4==0&&!hexB.isNullOrEmpty())hexB else hexA
            p.color=color(col,a);circle(x,y,radius,p)
            if(i%9==0){
                val gl=radius*5.2;p.style=Paint.Style.STROKE;p.strokeWidth=max(.7,.75*unit).toFloat();p.color=color(col,jsRound(a*.75))
                line(x-gl,y,x+gl,y,p);line(x,y-gl,x,y+gl,p);p.style=Paint.Style.FILL;p.color=color(col,jsRound(a*.25));circle(x,y,radius*3,p)
            }
        }
    }
    fun drawAuroraCurtain(yBase:Double,amp:Double,thickness:Double,hexBottom:String,hexTop:String,alpha:Int,seed:Int){
        val r=rng(seed);val phase=r()*6.28;val steps=42
        val xs=DoubleArray(steps+1){it.toDouble()/steps*w}
        val ys=DoubleArray(steps+1){val u=it.toDouble()/steps;yBase+sin(u*PI*2+phase)*amp+cos(u*PI*3.9-phase*.7)*(amp*.34)}
        val body=Path().apply{m(xs[0],ys[0]);for(k in 1..steps)l(xs[k],ys[k]);for(j in steps downTo 0){val env=.36+.64*sin(j.toDouble()/steps*PI);l(xs[j],ys[j]-thickness*env)};close()}
        val p=paint(true)
        p.shader=linear(0.0,yBase+amp,0.0,yBase-thickness-amp,listOf(hexBottom,hexTop,hexTop),listOf(alpha,jsRound(alpha*.55),0),listOf(0.0,.45,1.0));p.maskFilter=blur(max(6.0,thickness*.16));cv.drawPath(body,p)
        val rp=paint();rp.style=Paint.Style.STROKE;rp.strokeCap=Paint.Cap.ROUND
        for(s in 2 until steps-1 step 2){
            val u2=s.toDouble()/steps;val rayH=thickness*(.55+.55*sin(u2*PI))*(.65+r()*.45)
            rp.strokeWidth=max(1.2,w/steps*.65).toFloat();rp.shader=linear(xs[s],ys[s],xs[s],ys[s]-rayH,listOf(hexBottom,hexTop),listOf(jsRound(alpha*.52),0),listOf(0.0,1.0))
            line(xs[s],ys[s],xs[s],ys[s]-rayH,rp)
        }
        val ridge=Path().apply{m(xs[0],ys[0]);for(i in 1..steps)l(xs[i],ys[i])}
        val lp=paint();lp.style=Paint.Style.STROKE;lp.strokeWidth=max(1.4,thickness*.055).toFloat()
        lp.shader=linear(0.0,yBase,w,yBase,listOf(hexBottom,"#FFFFFF",hexTop),listOf(0,min(230,jsRound(alpha*.95)),0),listOf(0.0,.5,1.0));lp.maskFilter=blur(max(2.0,thickness*.05));cv.drawPath(ridge,lp)
    }
    fun drawWaterSurface(waterY:Double,topHex:String,botHex:String,highlightHex:String,alpha:Int,seed:Int){
        val r=rng(seed);val p=paint(true)
        p.shader=linear(0.0,waterY,0.0,h,listOf(topHex,botHex),listOf(alpha,min(255,alpha+30)),listOf(0.0,1.0));rect(0.0,waterY,w,h,p)
        val hp=paint();hp.style=Paint.Style.STROKE;hp.strokeWidth=max(1.0,h*.0018).toFloat()
        hp.shader=linear(0.0,waterY,w,waterY,List(3){highlightHex},listOf(0,jsRound(alpha*.45),0),listOf(0.0,.5,1.0));line(0.0,waterY,w,waterY,hp)
        val wp=paint();wp.style=Paint.Style.STROKE;wp.strokeCap=Paint.Cap.ROUND;val wh=max(1.0,h-waterY)
        repeat(28){
            val depth=r().pow(1.4);val ry=waterY+depth*wh*.92;val rLen=w*(.04+depth*.22)*(.6+r()*.8);val rx=w*(.12+r()*.76)
            wp.strokeWidth=max(.8,(.9+depth*2.2)*w/540).toFloat();wp.color=color(highlightHex,jsRound((24+(1-depth)*76)*(.5+r()*.5)))
            line(rx-rLen*.5,ry,rx+rLen*.5,ry,wp)
        }
    }
}
