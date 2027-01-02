package top.jianpushibie.hymnstudio.nativeqa

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.widget.ImageView
import java.util.concurrent.Executors
import kotlin.math.roundToInt

/** Isolated H37 background layer. All selections occur on the UI thread. The
 * deterministic software bake runs off-thread; obsolete sizes/themes never apply. */
internal class H37WallpaperController(ctx:Context) {
    private val prefs=ctx.getSharedPreferences("h37_lab_ui",0)
    private val selection=H37BackgroundSelection(object:H37BackgroundStore{
        override fun last(theme:String)=prefs.getInt("bgLast.$theme",-1)
        override fun putLast(theme:String,index:Int){prefs.edit().putInt("bgLast.$theme",index).apply()}
        override fun putMode(mode:String){prefs.edit().putString("bgStyle",mode).apply()}
    }).apply{configure(prefs.getString("bgStyle","random"))}
    val layer=ImageView(ctx).apply{
        tag="hymn_theme_bg_layer"
        scaleType=ImageView.ScaleType.CENTER_CROP
        isClickable=false
        isFocusable=false
        importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    private val executor=Executors.newSingleThreadExecutor()
    private val cache=H37WallpaperCache()
    private var generation=0L
    private var previewGeneration=0L
    private var stageGeneration=0L
    private var closed=false
    private var requested=""
    private var mounted=""
    val mode get()=selection.mode
    fun index(theme:String)=selection.resolve(theme)
    fun name(theme:String)=selection.currentName(theme)
    fun commit(theme:String,value:String){
        if(value=="reroll")selection.reroll(theme)
        else{selection.configure(value);prefs.edit().putString("bgStyle",selection.mode).apply()}
        LabJournal.event("p03.wallpaper.mode.${selection.mode}")
        refresh(theme,true)
    }
    fun onSongChanged(theme:String,songId:String){if(selection.onSongChanged(theme,songId))refresh(theme,true)}
    fun refresh(theme:String,fade:Boolean=false){
        if(closed||layer.width<40||layer.height<40)return
        val i=index(theme)
        val sig="$theme|$i|${(layer.width/16.0).roundToInt()}x${(layer.height/16.0).roundToInt()}"
        if(sig==requested)return
        requested=sig
        val seq=++generation
        val bake=H37BackgroundCatalog.bake(theme,i,layer.width.toDouble(),layer.height.toDouble())
        if(mounted!=sig){layer.animate().cancel();layer.alpha=1f;layer.setImageDrawable(null)}
        executor.execute{
            val result=runCatching{cache.get(theme,bake)}
            layer.post{
                if(!closed&&seq==generation){
                    result.onSuccess{bmp->
                        layer.setImageBitmap(bmp);mounted=sig
                        layer.alpha=if(fade).32f else 1f
                        if(fade)layer.animate().alpha(1f).setDuration(360).start()
                        LabJournal.event("p03.wallpaper.rendered.$theme.$i")
                    }.onFailure{
                        requested=""
                        LabJournal.event("p03.wallpaper.error.${it.javaClass.simpleName}")
                    }
                }
            }
        }
    }
    fun preview(theme:String,i:Int,w:Int,h:Int,view:H37WallpaperPreview){
        if(closed||w<1||h<1)return
        val seq=++previewGeneration
        val bake=H37BackgroundCatalog.bake(theme,i,w.toDouble(),h.toDouble())
        executor.execute{
            val result=runCatching{cache.get(theme,bake)}
            view.post{
                if(!closed&&seq==previewGeneration&&view.isAttachedToWindow){
                    result.onSuccess{view.bitmap=it;view.invalidate()}
                        .onFailure{LabJournal.event("p03.wallpaper.preview_error.${it.javaClass.simpleName}")}
                }
            }
        }
    }
    fun stage(theme:String,target:ImageView,w:Int,h:Int){
        if(closed||w<1||h<1)return
        val seq=++stageGeneration
        val index=index(theme)
        val bake=H37BackgroundCatalog.bake(theme,index,w.toDouble(),h.toDouble())
        executor.execute{
            val result=runCatching{cache.get(theme,bake)}
            target.post{
                if(!closed&&seq==stageGeneration&&target.isAttachedToWindow){
                    result.onSuccess{target.setImageBitmap(it);LabJournal.event("p03.stage.wallpaper.$theme.$index")}
                        .onFailure{LabJournal.event("p03.stage.wallpaper_error.${it.javaClass.simpleName}")}
                }
            }
        }
    }
    fun cancelStage(){stageGeneration++}
    fun cancelPreview(){previewGeneration++}
    fun destroy(){closed=true;generation++;previewGeneration++;stageGeneration++;layer.animate().cancel();layer.setImageDrawable(null);executor.shutdownNow()}
}
/** Exact source demo foreground proportions; actual parent modal is still a lab UI. */
internal class H37WallpaperPreview(ctx:Context,private val theme:H37Theme):View(ctx){
    var bitmap:Bitmap?=null
    private val p=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    override fun onDraw(canvas:Canvas){
        val w=width.toFloat();val h=height.toFloat()
        if(w<=0f||h<=0f)return
        p.style=Paint.Style.FILL;p.alpha=255
        bitmap?.let{canvas.drawBitmap(it,null,RectF(0f,0f,w,h),p)}
        val rect=RectF(w*.23f,h*.24f,w*.77f,h*.76f);val r=theme.dp(12.0).toFloat()
        p.color=theme.c("surface");p.alpha=(255*(if(theme.palette.light).58 else .44)).roundToInt()
        canvas.drawRoundRect(rect,r,r,p)
        p.style=Paint.Style.STROKE;p.strokeWidth=theme.dp(.9).coerceAtLeast(1).toFloat()
        p.color=theme.c("textAccent");p.alpha=(255*.55).roundToInt()
        canvas.drawRoundRect(rect,r,r,p)
        p.style=Paint.Style.FILL;p.color=theme.c("textPrimary");p.alpha=(255*.95).roundToInt();p.textSize=maxOf(11f,h*.12f)
        p.textAlign=Paint.Align.CENTER;canvas.drawText("圣诗工坊 · 意境透视",w*.5f,h*.55f,p)
    }
}
