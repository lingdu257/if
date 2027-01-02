package top.jianpushibie.hymnstudio.nativeqa

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** Source core_05_library_stage.js stageGeometry. H37 always presents the
 * 960×420 logical landscape scene; portrait rotates the panel by 90°. */
internal data class H37StageGeometry(val rotated:Boolean,val width:Int,val height:Int,val scale:Double,val logicalH:Int,val x:Int,val y:Int){
    fun px(n:Double)=floor(n*scale+.5).toInt()
    companion object {
        fun calculate(rw:Int,rh:Int,density:Double):H37StageGeometry{
            require(rw>0&&rh>0&&density>0&&density.isFinite())
            fun round(n:Double)=floor(n+.5).toInt()
            val rotated=rh>rw;val width=if(rotated)rh else rw;val height=if(rotated)rw else rh
            val side=round((if(rotated)30 else 14)*density)
            val top=round((if(rotated)10 else 24)*density)
            val bottom=round(12*density)
            val scale=max(.01,min((width-2*side)/960.0,(height-top-bottom)/420.0))
            return H37StageGeometry(rotated,width,height,scale,420,round((width-960*scale)/2),round(top+(height-top-bottom-420*scale)/2))
        }
    }
}
/** Same H37 mode cycle; obsolete branches 3/5 are not reachable from %3. */
internal enum class H37StageMode(val title:String,val nextLabel:String,val lyricX:Double,val lyricWidth:Double,
                                 val previousY:Double,val nowY:Double,val nowHeight:Double,val nextY:Double,val nowSp:Double){
    VINYL("黑胶控制台","画报词",212.0,462.0,36.0,88.0,92.0,190.0,31.0),
    POSTER("画报沉浸剧场","纯净屏",266.0,694.0,36.0,88.0,82.0,174.0,35.0),
    WORSHIP("纯净敬拜大屏","黑胶台",0.0,960.0,74.0,114.0,102.0,222.0,40.0);
    fun next()=entries[(ordinal+1)%3]
}
