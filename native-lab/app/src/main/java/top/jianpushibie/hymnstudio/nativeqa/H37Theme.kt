package top.jianpushibie.hymnstudio.nativeqa

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import kotlin.math.*

/** H37 palette and material rendering. Art background compositing/cover-driven tint
 * remains a separately tracked P03 integration, not replaced by invented art. */
internal class H37Theme(private val context:Context,var palette:H37Palette,var material:String) {
    fun dp(n:Double)=floor(n*context.resources.displayMetrics.density+.5).toInt()
    fun c(name:String)=Color.parseColor(palette[name])
    private fun alpha(col:Int,a:Double)=(col and 0xffffff) or ((a.coerceIn(0.0,1.0)*255).roundToInt() shl 24)
    fun blend(a:Int,b:Int,t:Double):Int {
        val x=t.coerceIn(0.0,1.0)
        fun mix(a:Int,b:Int)=(a+(b-a)*x).roundToInt()
        return Color.rgb(mix(Color.red(a),Color.red(b)),mix(Color.green(a),Color.green(b)),mix(Color.blue(a),Color.blue(b)))
    }
    fun radius(base:Double)=dp(when(material){"hardware"->max(5.0,round(base*.52));"vinyl"->max(8.0,round(base*.86));else->base})
    fun solid(fill:Int,r:Double,stroke:Int?=null,width:Double=1.0,useMaterial:Boolean=false)=GradientDrawable().apply{
        setColor(fill);cornerRadius=(if(useMaterial)radius(r)else dp(r)).toFloat()
        if(stroke!=null)setStroke(dp(width).coerceAtLeast(1),stroke)
    }
    fun gradient(top:Int,bottom:Int,r:Double,stroke:Int?=null,width:Double=1.0)=GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,intArrayOf(top,bottom)).apply{
        cornerRadius=dp(r).toFloat()
        if(stroke!=null)setStroke(dp(width).coerceAtLeast(1),stroke)
    }
    fun shell():GradientDrawable {
        val light=palette.light
        var base=c("swatch")
        if(material=="vinyl")base=blend(base,Color.parseColor(if(light)"#F5ECD8" else "#1C1410"),if(light).22 else .18)
        val top=if(light)blend(base,Color.WHITE,if(material=="hardware").22 else .46)else blend(base,c(if(material=="vinyl")"accentBeatBg" else "textAccent"),when(material){"hardware"->.04;"vinyl"->.10;else->.08})
        return gradient(top,base,0.0)
    }
    fun chip(on:Boolean)=solid(if(on)blend(if(palette.light)Color.WHITE else c("surface"),c("textAccent"),if(palette.light).16 else .28)else c("btnBg"),14.0,
        if(on)if(palette.light)blend(Color.WHITE,c("textAccent"),.48)else c("textAccent")else c("btnStroke"),if(material=="hardware")1.4 else 1.1,true)
    fun chipText(on:Boolean)=if(on)c(if(palette.light)"textAccent" else "textPrimary")else c("btnText")
    // Source art engine was present in H37, hence source alpha compositing is retained.
    fun card(baseRadius:Double,coverTint:Boolean=false):LayerDrawable{
        val light=palette.light;val surf=if(coverTint)blend(c("surface"),c("textAccent"),if(light).075 else .15)else c("surface")
        var top=surf;var bot=surf
        when(material){
            "velvet"->{top=blend(surf,if(light)Color.WHITE else c("textAccent"),if(light).44 else .08);bot=if(light)blend(surf,c("swatch"),.16)else surf}
            "vinyl"->{top=blend(surf,Color.parseColor(if(light)"#F8EFE0" else "#261B15"),if(light).28 else .22);bot=blend(c("rowBg"),Color.parseColor(if(light)"#EFE4CE" else "#140F0C"),if(light).18 else .14)}
            else->{top=blend(surf,Color.WHITE,if(light).16 else .04)}
        }
        val st=if(material=="vinyl")blend(c("surfaceStroke"),c("accentBeatBg"),.30)else c("surfaceStroke")
        val rad=radius(baseRadius)
        val base=GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,intArrayOf(alpha(top,if(light).64 else .52),alpha(bot,if(light).74 else .62))).apply{
            cornerRadius=rad.toFloat();setStroke(dp(if(material=="hardware")1.35 else 1.0).coerceAtLeast(1),alpha(st,if(light).70 else .66))
        }
        val edge=alpha(if(light)c("textAccent") else Color.WHITE,0.0)
        val mid=if(light)alpha(c("textAccent"),.32) else alpha(blend(c("textAccent"),Color.WHITE,.45),.72)
        val rim=GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,intArrayOf(edge,alpha(c("textAccent"),.28),mid,alpha(c("textAccent"),.22),edge)).apply{cornerRadius=dp(1.0).toFloat()}
        return LayerDrawable(arrayOf(base,rim)).apply{
            val inset=max(dp(10.0),(rad*.75).roundToInt());setLayerGravity(1,Gravity.TOP or Gravity.FILL_HORIZONTAL);setLayerHeight(1,max(2,dp(1.5)));setLayerInset(1,inset,max(1,dp(.8)),inset,0)
        }
    }
}
