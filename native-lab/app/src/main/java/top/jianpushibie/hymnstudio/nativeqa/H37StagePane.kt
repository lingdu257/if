package top.jianpushibie.hymnstudio.nativeqa

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Build
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.ImageView
import android.content.Context

/**
 * P03-D stage layout draft, native Views. Source coordinates and hierarchy
 * mapped from stageBuild; genuine audio/lyrics/spectrum are future stage hooks,
 * not simulated. Does not assert that dynamic drawing parity is done.
 */
internal class H37StagePane(
    ctx:Context,private val theme:H37Theme,
    private var mode:H37StageMode,
    private val getGain:()->Pair<Int,Int>,
    private val setGain:(Int,Int)->Unit,
    private val getLoop:()->Int,
    private val cycleLoop:()->Unit,
    private val onMode:(H37StageMode)->Unit,
    private val exit:()->Unit,
    private val loadWallpaper:(ImageView,Int,Int)->Unit,
    private val openLibrary:()->Unit,
    private val unavailable:(String)->Unit
):FrameLayout(ctx){
    private lateinit var g:H37StageGeometry
    private var lastKey=""
    private var panel:FrameLayout?=null
    private val motion=H37Motion()
    private var animateNext=false
        private var lyricNow:TextView?=null
    private var mixSummary:TextView?=null
    private val icons=H37Icons(ctx)
    init { isClickable=true; importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_YES }
    private fun c(k:String)=theme.c(k)
    private fun x(n:Double)=g.px(n)
    private fun place(p:FrameLayout,v:View,a:Double,b:Double,w:Double,h:Double){
        p.addView(v,LayoutParams(x(w).coerceAtLeast(1),x(h).coerceAtLeast(1),Gravity.TOP or Gravity.LEFT).apply{leftMargin=x(a);topMargin=x(b)})
    }
    private fun place(p:FrameLayout,v:View,a:Int,b:Int,w:Int,h:Int)=place(p,v,a.toDouble(),b.toDouble(),w.toDouble(),h.toDouble())
    private fun card(p:FrameLayout,a:Int,b:Int,w:Int,h:Int,r:Double,tint:Boolean)=FrameLayout(context).also{
        it.background=theme.card(r,tint);it.clipChildren=true;it.clipToPadding=true;place(p,it,a,b,w,h)
    }
    private fun txt(p:FrameLayout,a:Int,b:Int,w:Int,h:Int,label:String,sp:Double,ink:Int,bold:Boolean=true,center:Boolean=true,lines:Int=1):TextView{
        val t=TextView(context).apply{
            text=label;setTextColor(ink);setTextSize(TypedValue.COMPLEX_UNIT_PX,x(sp).coerceAtLeast(1).toFloat())
            includeFontPadding=false;gravity=if(center)Gravity.CENTER else Gravity.CENTER_VERTICAL or Gravity.LEFT
            maxLines=lines;ellipsize=TextUtils.TruncateAt.END
            if(bold)setTypeface(Typeface.DEFAULT,Typeface.BOLD)
        }
        place(p,t,a,b,w,h);return t
    }
    private fun icon(t:TextView,key:String,sp:Double,only:Boolean=false){
        val d=icons.get(key,t.currentTextColor,x(sp).coerceAtLeast(1))
        val label=t.text.toString()
        t.contentDescription=label
        val display=if(only)" " else "  $label"
        t.text=android.text.SpannableString(display).apply{setSpan(android.text.style.ImageSpan(d,if(Build.VERSION.SDK_INT>=29)android.text.style.ImageSpan.ALIGN_CENTER else android.text.style.ImageSpan.ALIGN_BASELINE),0,1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)}
    }
    private fun button(p:FrameLayout,a:Int,b:Int,w:Int,h:Int,label:String,key:String?=null,primary:Boolean=false,action:()->Unit):TextView{
        val t=txt(p,a,b,w,h,label,if(primary)18.0 else 13.0,if(primary)Color.WHITE else c("btnText"))
        t.contentDescription=label
        t.background=if(primary)theme.gradient(c("playStart"),c("playEnd"),22.0)else theme.chip(false)
        if(key!=null)icon(t,key,if(primary)26.0 else 15.0,key in listOf("prev","play","next"))
        t.setOnClickListener{action()};return t
    }
    override fun onSizeChanged(w:Int,h:Int,oldw:Int,oldh:Int){
        super.onSizeChanged(w,h,oldw,oldh)
        if(w>0&&h>0)rebuild(w,h)
    }
    fun dispose(){motion.cancel()}
    fun reload(){if(width>0&&height>0){lastKey="";rebuild(width,height)}}
    private fun rebuild(w:Int,h:Int){
        val signature="$w|$h|${mode.ordinal}|${theme.palette.key}"
        if(lastKey==signature)return
        lastKey=signature
        g=H37StageGeometry.calculate(w,h,resources.displayMetrics.density.toDouble())
        // Construct entirely off-tree before removing existing content.
        val next=FrameLayout(context).apply{
            pivotX=0f;pivotY=0f;rotation=if(g.rotated)90f else 0f
            translationX=if(g.rotated)g.height.toFloat() else 0f
            setBackgroundColor(c("swatch"));clipChildren=false;clipToPadding=false
        }
        val wallpaper=ImageView(context).apply{scaleType=ImageView.ScaleType.CENTER_CROP;isFocusable=false;isClickable=false}
        next.addView(wallpaper,LayoutParams(-1,-1));loadWallpaper(wallpaper,g.width,g.height)
        val canvas=FrameLayout(context).apply{clipChildren=false;clipToPadding=false}
        next.addView(canvas,LayoutParams(x(960.0),x(420.0)).apply{leftMargin=g.x;topMargin=g.y})
        place(canvas,H37StageDrawing(context,theme,"cross",g.scale),0,4,46,46)
        txt(canvas,50,15,150,22,"H Y M N / STUDIO",11.0,c("textAccent"),true,false)
        txt(canvas,204,10,392,34,"请选择诗歌",21.0,c("textPrimary"))
        txt(canvas,604,3,122,25,"已暂停",12.0,c("textAccent")).background=theme.chip(false)
        button(canvas,738,6,108,40,mode.nextLabel,"cg:act_fullscreen"){mode=mode.next();onMode(mode);animateNext=true;reload()}
        button(canvas,856,6,104,40,"退出全屏","cg:act_exit"){exit()}
        place(canvas,View(context).apply{setBackgroundColor(c("surfaceStroke"))},0,56,960,1)
        mixSummary=null
        if(mode==H37StageMode.VINYL){
            val album=card(canvas,0,64,200,274,20.0,true)
            txt(album,12,10,176,18,"S T E R E O  /  黑胶剧场",11.0,c("textAccent"))
            place(album,H37StageDrawing(context,theme,"vinyl",g.scale),12,28,176,142)
            val cover=txt(album,74,73,52,52,"唱片",24.0,c("textAccent"))
            cover.background=theme.solid(c("rowBg"),26.0,c("surfaceStroke"));icon(cover,"music",24.0,true)
            val gains=getGain()
            mixSummary=txt(album,10,171,180,18,"伴奏 ${gains.first}%  ·  人声 ${gains.second}%",11.0,c("textPrimary"))
            txt(album,10,191,180,14,"点频谱切换样式",9.5,c("textSecondary")).setOnClickListener{unavailable("频谱显示和采样")}
        }
        if(mode==H37StageMode.POSTER){
            val poster=card(canvas,0,64,254,274,22.0,true)
            txt(poster,14,10,226,18,"A L B U M  /  典藏画报",11.0,c("textAccent"))
            val image=txt(poster,28,34,198,198,"封面",42.0,c("textAccent"))
            image.background=theme.solid(c("rowBg"),18.0,c("textAccent"));icon(image,"music",42.0,true)
            txt(poster,176,207,42,18,"#000",11.0,Color.WHITE).apply{typeface=Typeface.MONOSPACE;background=theme.solid(0x9b0a0e18.toInt(),9.0,c("textAccent"))}
            txt(poster,14,242,226,20,"伴奏 ${getGain().first}%  ·  人声 ${getGain().second}%",11.0,c("textPrimary"))
        }
        val width=mode.lyricWidth.toInt()
        val lyric=card(canvas,mode.lyricX.toInt(),64,width,274,20.0,mode==H37StageMode.WORSHIP)
        val worship=mode==H37StageMode.WORSHIP
        if(worship){
            place(lyric,H37StageDrawing(context,theme,"cross",g.scale),width/2-26,4,52,52)
            txt(lyric,18,54,width-36,18,"LYRICS  /  歌词",11.0,c("textAccent"))
        }else txt(lyric,18,11,width-36,19,"LYRICS  /  歌词",12.0,c("textAccent"))
        txt(lyric,26,mode.previousY.toInt(),width-52,40,"",if(worship)19.0 else 16.0,c("textSecondary"),false,true,2)
        val sep=View(context).apply{background=theme.gradient(c("playStart"),c("playEnd"),2.0)}
        place(lyric,sep,width/2.0-28,mode.nowY-8,56.0,2.5)
        lyricNow=txt(lyric,24,mode.nowY.toInt(),width-48,mode.nowHeight.toInt(),"暂无同步歌词",mode.nowSp,c("textAccent"),true,true,3).apply{
            if(Build.VERSION.SDK_INT>=26)setAutoSizeTextTypeUniformWithConfiguration(x(20.0).coerceAtLeast(1),x(mode.nowSp).coerceAtLeast(x(20.0)+1),x(1.0).coerceAtLeast(1),TypedValue.COMPLEX_UNIT_PX)
            paint.shader=LinearGradient(0f,0f,x((width-48).toDouble()).toFloat().coerceAtLeast(1f),0f,c("textAccent"),c("badgeEnd"),Shader.TileMode.CLAMP)
        }
        txt(lyric,26,mode.nextY.toInt(),width-52,40,"",if(worship)18.0 else 15.5,c("textSecondary"),false,true,2)
        if(mode==H37StageMode.POSTER)txt(lyric,18,204,220,14,"● 全景频谱 · 轻点切换",9.5,c("textAccent"),false,false).setOnClickListener{unavailable("实时频谱")}
        if(mode==H37StageMode.VINYL){
            val mixer=card(canvas,686,64,274,274,20.0,false)
            txt(mixer,14,11,246,20,"MIXER  /  双轨混音",12.0,c("textAccent"),true,false)
            val a=txt(mixer,14,40,246,18,"伴奏音量  ${getGain().first}%",12.0,c("textPrimary"),true,false)
            val v=txt(mixer,14,91,246,18,"人声音量  ${getGain().second}%",12.0,c("textPrimary"),true,false)
            fun seek(y:Int,which:Int,label:TextView):SeekBar{
                val sb=SeekBar(context).apply{
                    max=100;progress=if(which==0)getGain().first else getGain().second
                    progressTintList=ColorStateList.valueOf(c("textAccent"));thumbTintList=progressTintList
                    setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                        override fun onStartTrackingTouch(bar:SeekBar){}
                        override fun onStopTrackingTouch(bar:SeekBar){}
                        override fun onProgressChanged(bar:SeekBar,p:Int,fromUser:Boolean){
                            if(!fromUser)return
                            val old=getGain();if(which==0)setGain(p,old.second)else setGain(old.first,p)
                            label.text=(if(which==0)"伴奏音量  "else "人声音量  ")+"$p%"
                            val values=getGain();mixSummary?.text="伴奏 ${values.first}%  ·  人声 ${values.second}%"
                        }
                    })
                }
                place(mixer,sb,14,y,246,25);return sb
            }
            seek(59,0,a);seek(110,1,v)
            button(mixer,14,146,116,38,"伴奏","cg:act_accompany"){setGain(100,0);reload()}
            button(mixer,144,146,116,38,"人声","cg:snd_voice"){setGain(0,100);reload()}
            button(mixer,14,192,116,38,"合唱","cg:act_chorus"){setGain(100,100);reload()}
            button(mixer,144,192,116,38,"跟唱","cg:act_guide"){setGain(100,20);reload()}
            txt(mixer,14,257,246,14,"独立调节伴奏与人声 · 跟唱保留轻人声",9.5,c("textSecondary"),false)
        }
        val transport=card(canvas,0,348,960,72,18.0,false)
        button(transport,12,13,42,46,"上一首","prev"){unavailable("上一首")}
        button(transport,62,9,54,54,"播放","play",true){unavailable("播放")}
        button(transport,124,13,42,46,"下一首","next"){unavailable("下一首")}
        txt(transport,172,25,74,22,"00:00",12.0,c("textPrimary"),true,false)
        txt(transport,580,25,56,22,"00:00",12.0,c("textSecondary"),false,true)
        // Timeline is a non-interactive placeholder until actual playback clock/profiles exist.
        val line=H37StageDrawing(context,theme,"wave",g.scale).apply{contentDescription="声波轮廓进度条";setOnClickListener{unavailable("播放进度")}}
        place(transport,line,248,12,328,48)
        button(transport,640,13,118,46,listOf("顺序","循环播放","单曲","随机")[getLoop().coerceIn(0,3)]){cycleLoop();reload()}
        button(transport,766,13,182,46,"圣诗曲库","cg:act_library"){openLibrary()}
        button(canvas,604,29,122,25,"全部诗歌"){unavailable("播放范围")}
        // No activity/overlay or separate playback instance is created.
        motion.cancel();removeAllViews();addView(next,LayoutParams(g.width,g.height,Gravity.TOP or Gravity.LEFT));panel=next
        if(animateNext){animateNext=false;motion.enter(canvas,emptyList(),370L,true)}
        LabJournal.event("p03.stage.layout.${mode.ordinal}")
    }
}
