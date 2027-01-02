package top.jianpushibie.hymnstudio.nativeqa

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.util.LruCache
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

/** Offline Android Canvas replay of the user-owned H37 icon drawing commands.
 * No script runtime or network. 24-unit coordinates retain source geometry. */
internal class H37Icons(private val context:Context) {
    private val catalog=JSONObject(context.assets.open("h37_icons.json").bufferedReader().use{it.readText()})
    private val cache=LruCache<String,Bitmap>(160)
    private fun arr(a:JSONArray)=FloatArray(a.length()){a.getDouble(it).toFloat()}
    private fun rect(a:JSONArray):RectF {val p=arr(a);return RectF(p[0],p[1],p[2],p[3])}
    private fun path(a:JSONArray):Path=Path().apply{
        for(i in 0 until a.length()){
            val p=a.getJSONArray(i)
            fun f(n:Int)=p.getDouble(n).toFloat()
            when(p.getString(0)){
                "M"->moveTo(f(1),f(2))
                "L"->lineTo(f(1),f(2))
                "C"->cubicTo(f(1),f(2),f(3),f(4),f(5),f(6))
                "Z"->close()
                else->error("Unknown icon path")
            }
        }
    }
    fun get(name:String,color:Int,requestedPx:Int):BitmapDrawable {
        val colored=name.startsWith("cg:")
        val id=if(colored)name.substring(3)else name
        val size=max(if(colored)24 else 14,requestedPx)
        val key="$name:$color:$size"
        val bitmap=cache.get(key)?:Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888).also{ b->
            val c=Canvas(b);c.scale(size/24f,size/24f)
            val ops=catalog.getJSONObject(if(colored)"color" else "mono").getJSONArray(id)
            val p=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            for(i in 0 until ops.length()){
                val a=ops.getJSONArray(i);fun f(n:Int)=a.getDouble(n).toFloat()
                when(a.getString(0)){
                    "save"->{c.save();continue}
                    "restore"->{c.restore();continue}
                    "rotate"->{c.rotate(f(1),f(2),f(3));continue}
                    "scale"->{c.scale(f(1),f(2));continue}
                }
                val style=a.getJSONObject(a.length()-1)
                p.reset();p.isAntiAlias=true;p.isFilterBitmap=true
                p.color=if(colored)style.getInt("color") else color
                p.style=Paint.Style.valueOf(style.getString("style"))
                p.strokeWidth=style.getDouble("strokeWidth").toFloat()
                p.strokeCap=Paint.Cap.valueOf(style.getString("cap"));p.strokeJoin=Paint.Join.valueOf(style.getString("join"))
                style.optJSONObject("shader")?.let { sh->
                    val coords=arr(sh.getJSONArray("args"));val colors=sh.getJSONArray("colors").let{q->IntArray(q.length()){q.getInt(it)}}
                    val positions=sh.optJSONArray("pos")?.let(::arr)
                    p.shader=if(sh.getString("kind")=="linear")LinearGradient(coords[0],coords[1],coords[2],coords[3],colors,positions,Shader.TileMode.CLAMP)
                        else RadialGradient(coords[0],coords[1],coords[2],colors,positions,Shader.TileMode.CLAMP)
                }
                when(a.getString(0)){
                    "Line"->c.drawLine(f(1),f(2),f(3),f(4),p)
                    "Circle"->c.drawCircle(f(1),f(2),f(3),p)
                    "RoundRect"->c.drawRoundRect(rect(a.getJSONArray(1)),f(2),f(3),p)
                    "Rect"->c.drawRect(f(1),f(2),f(3),f(4),p)
                    "Oval"->c.drawOval(rect(a.getJSONArray(1)),p)
                    "Arc"->c.drawArc(rect(a.getJSONArray(1)),f(2),f(3),a.getBoolean(4),p)
                    "Path"->c.drawPath(path(a.getJSONArray(1)),p)
                    else->error("Unknown icon operation")
                }
            }
            cache.put(key,b)
        }
        return BitmapDrawable(context.resources,bitmap).apply{setBounds(0,0,size,size)}
    }
}
