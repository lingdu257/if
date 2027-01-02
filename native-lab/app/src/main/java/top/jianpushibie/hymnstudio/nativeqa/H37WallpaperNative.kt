package top.jianpushibie.hymnstudio.nativeqa

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.BlurMaskFilter

/** Native software Canvas for one static background bake, matching H37's Bitmap
 * target and Android's Float conversion. The result is composited by RenderThread. */
internal object H37WallpaperNative {
    private class Target(private val canvas:Canvas):BgCanvas(){
        private fun androidPaint(p:BgPaint)=Paint(p.flags).apply{
            color=p.ink
            strokeWidth=p.stroke.toFloat()
            style=Paint.Style.valueOf(p.styleValue.name)
            strokeCap=Paint.Cap.valueOf(p.capValue.name)
            p.blur?.let{maskFilter=BlurMaskFilter(it.radius.toFloat(),BlurMaskFilter.Blur.valueOf(it.kind.name))}
            p.shaderValue?.let {
                val n=it.geometry.map(Double::toFloat)
                val pos=FloatArray(it.positions.size){i->it.positions[i].toFloat()}
                shader=when(it.kind){
                    "linear"->LinearGradient(n[0],n[1],n[2],n[3],it.colors,pos,Shader.TileMode.CLAMP)
                    "radial"->RadialGradient(n[0],n[1],n[2],it.colors,pos,Shader.TileMode.CLAMP)
                    else->error("Unexpected wallpaper shader")
                }
            }
        }
        private fun androidPath(p:BgPath)=Path().apply{
            for(op in p.ops){
                val f=op.geometry.map(Double::toFloat)
                when(op.kind){
                    "M"->moveTo(f[0],f[1]);"L"->lineTo(f[0],f[1])
                    "Q"->quadTo(f[0],f[1],f[2],f[3])
                    "C"->cubicTo(f[0],f[1],f[2],f[3],f[4],f[5])
                    "Z"->close();else->error("Unexpected wallpaper path command")
                }
            }
        }
        override fun emit(kind:String,values:DoubleArray,paint:BgPaint?,path:BgPath?){
            val f=FloatArray(values.size){values[it].toFloat()}
            when(kind){
                "save"->{canvas.save();return}
                "restore"->{canvas.restore();return}
                "translate"->{canvas.translate(f[0],f[1]);return}
                "scale"->{canvas.scale(f[0],f[1]);return}
                "rotate"->{canvas.rotate(f[0],f[1],f[2]);return}
            }
            val p=androidPaint(requireNotNull(paint))
            when(kind){
                "rect"->canvas.drawRect(f[0],f[1],f[2],f[3],p)
                "circle"->canvas.drawCircle(f[0],f[1],f[2],p)
                "line"->canvas.drawLine(f[0],f[1],f[2],f[3],p)
                "oval"->canvas.drawOval(f[0],f[1],f[2],f[3],p)
                "roundRect"->canvas.drawRoundRect(f[0],f[1],f[2],f[3],f[4],f[5],p)
                "arc"->canvas.drawArc(RectF(f[0],f[1],f[2],f[3]),f[4],f[5],f[6]!=0f,p)
                "path"->canvas.drawPath(androidPath(requireNotNull(path)),p)
                else->error("Unexpected wallpaper command")
            }
        }
    }
    fun render(theme:String,bake:H37BackgroundCatalog.Bake):Bitmap {
        require(bake.width in 160..1080 && bake.height in 110..1080 && bake.variant in 0..7)
        val bmp=Bitmap.createBitmap(bake.width,bake.height,Bitmap.Config.ARGB_8888)
        try{
            H37WallpaperProgram.paintThemeWallpaper(H37BackgroundCatalog.key(theme),bake.variant.toDouble(),bake.width.toDouble(),bake.height.toDouble(),Target(Canvas(bmp)))
            return bmp
        }catch(t:Throwable){
            bmp.recycle()
            throw t
        }
    }
}

/** FIFO on insertion, exactly as actual H37 code (despite the source comment
 * calling it LRU). Do not recycle evicted bitmaps still referenced by renderer. */
internal class H37WallpaperCache {
    private data class Key(val theme:String,val bake:H37BackgroundCatalog.Bake)
    private val cache=LinkedHashMap<Key,Bitmap>()
    @Synchronized fun get(theme:String,bake:H37BackgroundCatalog.Bake):Bitmap {
        val k=Key(H37BackgroundCatalog.key(theme),bake)
        cache[k]?.takeUnless{it.isRecycled}?.let{return it}
        val bitmap=H37WallpaperNative.render(k.theme,bake)
        cache.remove(k);cache[k]=bitmap
        while(cache.size>6)cache.remove(cache.keys.first())
        return bitmap
    }
    @Synchronized fun clear(){cache.clear()}
}
