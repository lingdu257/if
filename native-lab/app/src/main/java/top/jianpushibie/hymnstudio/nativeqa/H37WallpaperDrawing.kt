package top.jianpushibie.hymnstudio.nativeqa

import kotlin.math.floor
import kotlin.math.max

/** Pure drawing contract. Native Canvas and source-reference test sink consume the
 * same generated program; no Android dependency in its geometry or state machine. */
internal fun truthy(x: Any?): Boolean = when(x) {
    null -> false
    is Boolean -> x
    is Number -> x.toDouble() != 0.0 && !x.toDouble().isNaN()
    is String -> x.isNotEmpty()
    else -> true
}
internal fun jsRound(x:Double):Double = floor(x + 0.5)
internal fun jsPow(a:Double,b:Double):Double = Math.pow(a,b)
internal fun seededRng(seed:Double):()->Double {
    var state=(seed.toLong() and 0xffffffffL).let{if(it==0L)1337L else it}
    return {state=(state*1664525L+1013904223L) and 0xffffffffL;(state and 0x0fffffffL).toDouble()/0x10000000L}
}
internal data class Stalk(val x0:Double,val y0:Double,val x1:Double,val y1:Double,val sw:Double)
internal data class BgRect(val x0:Double,val y0:Double,val x1:Double,val y1:Double) {
    fun values()=doubleArrayOf(x0,y0,x1,y1)
}
internal data class BgBlur(val radius:Double,val kind:Blur) { enum class Blur { NORMAL } }
internal data class BgShader(val kind:String,val geometry:DoubleArray,val colors:IntArray,val positions:DoubleArray)
internal class BgPaint(val flags:Int) {
    enum class Style { FILL, STROKE }
    enum class Cap { BUTT, ROUND }
    companion object { const val ANTI_ALIAS_FLAG=1; const val DITHER_FLAG=4 }
    var ink:Int=0xff000000.toInt(); private set
    var stroke:Double=0.0; private set
    var styleValue:Style=Style.FILL; private set
    var capValue:Cap=Cap.BUTT; private set
    var shaderValue:BgShader?=null; private set
    var blur:BgBlur?=null; private set
    fun setARGB(a:Int,r:Int,g:Int,b:Int){ink=(a shl 24) or (r shl 16) or (g shl 8) or b}
    fun setStrokeWidth(width:Double){stroke=width}
    fun setStyle(value:Style){styleValue=value}
    fun setStrokeCap(value:Cap){capValue=value}
    fun setShader(value:BgShader?){shaderValue=value}
    fun setMaskFilter(value:BgBlur?){blur=value}
}
internal fun argbHex(hex:String?,a:Double=255.0):Int {
    var s=(hex?.takeIf{it.isNotEmpty()}?:"#0D1928").replaceFirst("#","").trim()
    if(s.length==8)s=s.substring(2)
    if(s.length==3)s=s.map{"$it$it"}.joinToString("")
    val c=(s.toLongOrNull(16)?:0x0D1928L).toInt() and 0xffffff
    return (jsRound(a.coerceIn(0.0,255.0)).toInt() shl 24) or c
}
internal fun setHex(p:BgPaint,hex:String?,a:Double=255.0){
    val c=argbHex(hex,a);p.setARGB(c ushr 24,c ushr 16 and 255,c ushr 8 and 255,c and 255)
}
internal fun makeLinear(x0:Double,y0:Double,x1:Double,y1:Double,colors:List<String?>,alphas:List<Double>?,pos:List<Double>)=
    BgShader("linear",doubleArrayOf(x0,y0,x1,y1),IntArray(colors.size){argbHex(colors[it],alphas?.get(it)?:255.0)},pos.toDoubleArray())
internal fun makeRadial(cx:Double,cy:Double,r:Double,colors:List<String?>,alphas:List<Double>?,pos:List<Double>)=
    BgShader("radial",doubleArrayOf(cx,cy,max(1.0,r)),IntArray(colors.size){argbHex(colors[it],alphas?.get(it)?:255.0)},pos.toDoubleArray())
internal data class BgPathOp(val kind:String,val geometry:DoubleArray)
internal class BgPath {
    val ops=ArrayList<BgPathOp>()
    fun moveTo(x:Double,y:Double){ops.add(BgPathOp("M",doubleArrayOf(x,y)))}
    fun lineTo(x:Double,y:Double){ops.add(BgPathOp("L",doubleArrayOf(x,y)))}
    fun quadTo(x:Double,y:Double,ex:Double,ey:Double){ops.add(BgPathOp("Q",doubleArrayOf(x,y,ex,ey)))}
    fun cubicTo(x:Double,y:Double,x2:Double,y2:Double,ex:Double,ey:Double){ops.add(BgPathOp("C",doubleArrayOf(x,y,x2,y2,ex,ey)))}
    fun close(){ops.add(BgPathOp("Z",doubleArrayOf()))}
}
internal abstract class BgCanvas {
    abstract fun emit(kind:String,values:DoubleArray,paint:BgPaint?=null,path:BgPath?=null)
    fun save()=emit("save",doubleArrayOf())
    fun restore()=emit("restore",doubleArrayOf())
    fun translate(x:Double,y:Double)=emit("translate",doubleArrayOf(x,y))
    fun scale(x:Double,y:Double)=emit("scale",doubleArrayOf(x,y))
    fun rotate(a:Double,x:Double,y:Double)=emit("rotate",doubleArrayOf(a,x,y))
    fun drawRect(x0:Double,y0:Double,x1:Double,y1:Double,p:BgPaint)=emit("rect",doubleArrayOf(x0,y0,x1,y1),p)
    fun drawCircle(x:Double,y:Double,r:Double,p:BgPaint)=emit("circle",doubleArrayOf(x,y,r),p)
    fun drawLine(x0:Double,y0:Double,x1:Double,y1:Double,p:BgPaint)=emit("line",doubleArrayOf(x0,y0,x1,y1),p)
    fun drawOval(r:BgRect,p:BgPaint)=emit("oval",r.values(),p)
    fun drawRoundRect(r:BgRect,rx:Double,ry:Double,p:BgPaint)=emit("roundRect",r.values()+doubleArrayOf(rx,ry),p)
    fun drawArc(r:BgRect,start:Double,sweep:Double,center:Boolean,p:BgPaint)=emit("arc",r.values()+doubleArrayOf(start,sweep,if(center)1.0 else 0.0),p)
    fun drawPath(path:BgPath,p:BgPaint)=emit("path",doubleArrayOf(),p,path)
}
