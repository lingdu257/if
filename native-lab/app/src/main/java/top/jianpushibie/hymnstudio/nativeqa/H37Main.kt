package top.jianpushibie.hymnstudio.nativeqa

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.SystemClock
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ImageSpan
import android.util.TypedValue
import android.view.*
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*
import kotlin.math.*
import kotlin.random.Random

/**
 * P03-A: active R7 main shell and pure visual state only.
 * Audio, external storage, cloud, compact overlay, advanced FX, library/request
 * full screens and signed update are NOT claimed implemented in this increment.
 */
internal class H37Main(private val activity:Activity,private val exportLog:()->Unit) {
    private val prefs=activity.getSharedPreferences("h37_lab_ui",0)
    private val root=FrameLayout(activity)
    private val wallpaper=H37WallpaperController(activity)
    private val ui=activity.layoutInflater.inflate(R.layout.h37_main,root,false) as LinearLayout
    private val theme=H37Theme(activity,H37Palettes.get(prefs.getString("theme","cyber")?:"cyber"),prefs.getString("material","velvet")?:"velvet")
    private val icons=H37Icons(activity)
    private val motion=H37Motion()
    private var tab=if(prefs.getString("activeTab","score")=="metro")"metro" else "score"
    private var bpm=prefs.getInt("bpm",100).coerceIn(30,260)
    private var beats=prefs.getInt("beats",4).coerceIn(1,6)
    private var subdiv=prefs.getInt("subdiv",1).coerceIn(1,4)
    private var sound=prefs.getString("sound","wood")?:"wood"
    private var fontProgress=prefs.getInt("fontProgress",1).coerceIn(0,7)
    private var gainA=prefs.getInt("gainA",100).coerceIn(0,100)
    private var gainV=prefs.getInt("gainV",100).coerceIn(0,100)
    private var loop=prefs.getInt("loop",0).coerceIn(0,3)
    private var jianpu=prefs.getBoolean("jianpu",true)
    private val pattern=IntArray(6){prefs.getInt("beat$it",if(it==0)2 else 1).coerceIn(0,2)}
    private val tapTimes=ArrayList<Long>()
    private val baseSizes=mutableMapOf<TextView,Float>()
        private var revealAnimator:ValueAnimator?=null
    private var stage:H37StagePane?=null
    private var stageMode=H37StageMode.entries[prefs.getInt("stageMode",0).coerceIn(0,2)]
    private var modal:FrameLayout?=null
    private var modalBack:(()->Unit)?=null
    private lateinit var cover:TextView
    private val themeIds=intArrayOf(R.id.chipThCyber,R.id.chipThOled,R.id.chipThPaper,R.id.chipThWhite,R.id.chipThForest,R.id.chipThWarm)
    private val themeNames=listOf("cyber","oled","paper","white","forest","warm")
    private val materials=listOf("velvet","vinyl","hardware")
    private val materialIds=intArrayOf(R.id.chipMatVelvet,R.id.chipMatVinyl,R.id.chipMatHardware)
    private val sigIds=intArrayOf(R.id.chipSig1,R.id.chipSig2,R.id.chipSig3,R.id.chipSig4,R.id.chipSig5,R.id.chipSig6)
    private val subIds=intArrayOf(R.id.chipSub1,R.id.chipSub2,R.id.chipSub3,R.id.chipSub4)
    private val soundIds=intArrayOf(R.id.chipSndWood,R.id.chipSndMech,R.id.chipSndBeep,R.id.chipSndDrum,R.id.chipSndCowbell,R.id.chipSndClap,R.id.chipSndSoft,R.id.chipSndDrop,R.id.chipSndVoice)
    private val sounds=listOf("wood","mech","beep","drum","cowbell","clap","soft","drop","voice")
    private val beatIds=intArrayOf(R.id.blk1,R.id.blk2,R.id.blk3,R.id.blk4,R.id.blk5,R.id.blk6)
    private val toggleRows=intArrayOf(R.id.rowAntiRec,R.id.rowAccent,R.id.rowHaptic,R.id.rowUiSound,R.id.rowKeepScreen,R.id.rowGpuHud)
    private val toggleIds=intArrayOf(R.id.btnToggleAntiRec,R.id.btnToggleAccent,R.id.btnToggleHaptic,R.id.btnToggleUiSound,R.id.btnToggleKeepScreen,R.id.btnToggleGpuHud)
    private val toggleKeys=listOf("antiInterrupt","accentFirst","hapticSync","uiMotionSound","keepScreenOn","gpuMonitorHud")
    private val toggleDefault=listOf(true,true,true,false,true,false)
    private val navIds=intArrayOf(R.id.tabBtnScore,R.id.tabBtnMetro,R.id.r7NavLibrary,R.id.r7NavReq)
    private val navIcons=listOf("music","r7metro","library","r7spark")
    private fun d(n:Double)=theme.dp(n)
    private fun c(k:String)=theme.c(k)
    private fun v(id:Int):View=requireNotNull(ui.findViewById(id))
    private fun t(id:Int):TextView=requireNotNull(ui.findViewById(id))
    private fun s(id:Int):SeekBar=requireNotNull(ui.findViewById(id))
    private fun label(id:Int,value:String){t(id).text=value}
    private fun tap(id:Int,action:()->Unit){v(id).setOnClickListener{action()}}
    private fun pending(id:Int,phase:String){tap(id){toast("原生测试：$phase 尚未接入，不执行正式操作")}}
    private fun toast(message:String)=Toast.makeText(activity,message,Toast.LENGTH_SHORT).show()
    private fun walk(v:View,fn:(View)->Unit){fn(v);if(v is ViewGroup)for(i in 0 until v.childCount)walk(v.getChildAt(i),fn)}
    fun create():View {
        root.addView(wallpaper.layer,FrameLayout.LayoutParams(-1,-1))
        wallpaper.layer.addOnLayoutChangeListener{_,l,t,r,b,ol,ot,orr,ob->
            if(r-l!=orr-ol||b-t!=ob-ot)wallpaper.refresh(theme.palette.key)
        }
        root.addView(ui,FrameLayout.LayoutParams(-1,-1))
        root.addOnAttachStateChangeListener(object:View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view:View){
                applySystemBars()
                view.requestApplyInsets()
                LabJournal.event("p03.native.root.attached")
            }
            override fun onViewDetachedFromWindow(view:View){}
        })
        // Insets are applied outside the extracted layout so its exact dp padding is retained.
        root.setOnApplyWindowInsetsListener{view,insets->
            if(Build.VERSION.SDK_INT>=30){
                val i=insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(i.left,i.top,i.right,i.bottom)
            }else{
                @Suppress("DEPRECATION")
                view.setPadding(insets.systemWindowInsetLeft,insets.systemWindowInsetTop,insets.systemWindowInsetRight,insets.systemWindowInsetBottom)
            }
            insets
        }
        LabJournal.event("p03.native.structure.begin")
        installRuntimeStructure()
        LabJournal.event("p03.native.structure.end")
        walk(ui){ if(it is TextView){baseSizes[it]=it.textSize} }
        LabJournal.event("p03.native.bind.begin")
        bind()
        LabJournal.event("p03.native.bind.end")
        LabJournal.event("p03.native.render.begin")
        render()
        LabJournal.event("p03.native.render.end")
        switchTab(tab,false)
        root.post{root.requestApplyInsets()}
        return root
    }
    private fun installRuntimeStructure(){
        // Active R7 does not call redesignMusicSpace; cover stays 126 / 174 dp.
        val music=v(R.id.musicCard) as LinearLayout
        val title=t(R.id.musicTitle);val info=t(R.id.musicInfo)
        val at=music.indexOfChild(title)
        music.removeView(title);music.removeView(info)
        val header=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL}
        val wrap=FrameLayout(activity)
        cover=TextView(activity).apply{
            text="♫";gravity=Gravity.CENTER;includeFontPadding=false;setTypeface(Typeface.DEFAULT,Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_PX,(d(126.0)*.42).roundToInt().toFloat())
        }
        wrap.addView(cover,FrameLayout.LayoutParams(d(126.0),d(126.0),Gravity.CENTER))
        header.addView(wrap,LinearLayout.LayoutParams(-1,d(174.0)))
        title.setPadding(0,d(3.0),0,d(2.0));title.setLineSpacing(d(2.0).toFloat(),1.05f)
        title.includeFontPadding=true
        header.addView(title,LinearLayout.LayoutParams(-1,-2))
        header.addView(info,LinearLayout.LayoutParams(-1,-2).apply{topMargin=d(3.0)})
        music.addView(header,at,LinearLayout.LayoutParams(-1,-2).apply{topMargin=d(4.0)})
        v(R.id.lyricPrev).visibility=View.GONE
        t(R.id.lyricNow).minimumHeight=d(54.0);t(R.id.lyricNext).minimumHeight=d(28.0)
        t(R.id.lyricNow).letterSpacing=.035f;t(R.id.lyricNext).letterSpacing=.02f
        t(R.id.lyricNow).setPadding(d(10.0),d(4.0),d(10.0),d(4.0))
        // Active runtime relocates beat row to metronome, not over music.
        val row=v(R.id.blk1).parent as ViewGroup
        (row.parent as ViewGroup).removeView(row)
        (v(R.id.pageMetro) as LinearLayout).addView(row,0,LinearLayout.LayoutParams(-1,-2).apply{topMargin=d(4.0);bottomMargin=d(4.0)})
        t(R.id.tvBigBpm).textSize=38f;t(R.id.tvBigBpm).typeface=Typeface.create(Typeface.MONOSPACE,Typeface.BOLD)
        v(R.id.btnExpPlay).layoutParams=v(R.id.btnExpPlay).layoutParams.apply{width=d(58.0);height=d(58.0)}
        if(activity.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE){
            split(v(R.id.pageMetro) as LinearLayout,setOf(R.id.metroHeroCard,R.id.metroSigCard),1.04f,.96f)
            split(v(R.id.pageScore) as LinearLayout,setOf(R.id.musicCard),1.16f,.94f)
        }
    }
    private fun split(page:LinearLayout,leftIds:Set<Int>,lw:Float,rw:Float){
        val children=(0 until page.childCount).map{page.getChildAt(it)}
        page.removeAllViews()
        val row=LinearLayout(activity).apply{orientation=LinearLayout.HORIZONTAL}
        val l=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setPadding(0,0,d(4.0),0)}
        val r=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL;setPadding(d(4.0),0,0,0)}
        children.forEach{(if(it.id in leftIds)l else r).addView(it)}
        row.addView(l,LinearLayout.LayoutParams(0,-2,lw));row.addView(r,LinearLayout.LayoutParams(0,-2,rw))
        page.addView(row,LinearLayout.LayoutParams(-1,-2))
    }
    private fun isToggle(i:Int)=if(i==1)pattern[0]==2 else prefs.getBoolean(toggleKeys[i],toggleDefault[i])
    private fun setBpm(value:Int){
        bpm=value.coerceIn(30,260);prefs.edit().putInt("bpm",bpm).apply()
        renderBpm()
    }
    private fun renderBpm(){
        label(R.id.tvBigBpm,bpm.toString());label(R.id.r7BpmLabel,"$bpm BPM")
        label(R.id.tvTempoName,when{bpm<60->"广板 · 极慢";bpm<76->"柔板 · 缓慢";bpm<108->"行板 · 舒缓";bpm<120->"中板 · 适中";bpm<168->"快板 · 明快";bpm<200->"急板 · 快速";else->"最急板 · 极快"})
        if(s(R.id.sbBpm).progress!=bpm-30)s(R.id.sbBpm).progress=bpm-30
    }
    private fun seek(id:Int,initial:Int,action:(Int)->Unit){
        s(id).progress=initial
        s(id).setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(bar:SeekBar,p:Int,fromUser:Boolean){if(fromUser)action(p)}
            override fun onStartTrackingTouch(bar:SeekBar){}
            override fun onStopTrackingTouch(bar:SeekBar){}
        })
    }
    private fun bind(){
        tap(R.id.tabBtnScore){switchTab("score")};tap(R.id.tabBtnMetro){switchTab("metro")};tap(R.id.r7Bpm){switchTab("metro")}
        themeIds.forEachIndexed{i,id->tap(id){changeTheme(themeNames[i],v(id))}}
        materialIds.forEachIndexed{i,id->tap(id){theme.material=materials[i];prefs.edit().putString("material",theme.material).apply();render();LabJournal.event("p03.material."+theme.material)}}
        sigIds.forEachIndexed{i,id->tap(id){beats=i+1;prefs.edit().putInt("beats",beats).apply();render()}}
        subIds.forEachIndexed{i,id->tap(id){subdiv=i+1;prefs.edit().putInt("subdiv",subdiv).apply();render()}}
        soundIds.forEachIndexed{i,id->tap(id){sound=sounds[i];prefs.edit().putString("sound",sound).apply();render()}}
        beatIds.forEachIndexed{i,id->tap(id){pattern[i]=when(pattern[i]){2->1;1->0;else->2};prefs.edit().putInt("beat$i",pattern[i]).apply();renderBeat()}}
        toggleRows.forEachIndexed{i,id->
            val action={
                if(i==1){pattern[0]=if(pattern[0]==2)1 else 2;prefs.edit().putInt("beat0",pattern[0]).apply()}
                else prefs.edit().putBoolean(toggleKeys[i],!isToggle(i)).apply()
                render()
            };tap(id,action);tap(toggleIds[i],action)
        }
        intArrayOf(R.id.btnMinus5,R.id.btnMinus1,R.id.btnPlus1,R.id.btnPlus5).forEachIndexed{i,id->tap(id){setBpm(bpm+listOf(-5,-1,1,5)[i])}}
        tap(R.id.btnRandom){var n=bpm;repeat(10){if(abs(n-bpm)<8)n=Random.nextInt(50,181)};setBpm(n)}
        tap(R.id.btnTapBpm){
            val now=SystemClock.elapsedRealtime()
            if(tapTimes.isNotEmpty()){
                val dt=now-tapTimes.last()
                if(dt<180)return@tap
                if(dt>2200)tapTimes.clear()
            }
            tapTimes.add(now);if(tapTimes.size>7)tapTimes.removeAt(0)
            val diff=tapTimes.zipWithNext{a,b->b-a}.sorted()
            if(diff.isNotEmpty()){val usable=if(diff.size>=4)diff.drop(1).dropLast(1)else diff;val avg=usable.average();if(avg>=200)setBpm((60000/avg).roundToInt())}
        }
        seek(R.id.sbBpm,bpm-30){setBpm(it+30)}
        seek(R.id.sbFontScale,fontProgress){fontProgress=it;prefs.edit().putInt("fontProgress",it).apply();applyFont()}
        for((id,txt,key,default,step,offset) in listOf(
            Vol(R.id.sbVol,R.id.tvLblVol,"volume",80,1,10),
            Vol(R.id.sbMetroVol,R.id.tvMetroVol,"metroVol",19,10,10),
            Vol(R.id.sbVoiceVol,R.id.tvVoiceVol,"voiceVol",29,10,10)
        )){
            val p=prefs.getInt(key,default).coerceIn(0,s(id).max)
            fun set(n:Int){prefs.edit().putInt(key,n).apply();label(txt,when(key){"volume"->"总音量";"metroVol"->"节拍音量";else->"中文语音"}+" ${n*step+offset}%")}
            seek(id,p){set(it)};set(p)
        }
        seek(R.id.gainA,gainA){mix(it,gainV)};seek(R.id.gainV,gainV){mix(gainA,it)}
        intArrayOf(R.id.modeA,R.id.modeV,R.id.modeBoth,R.id.modeGuide).forEachIndexed{i,id->tap(id){val p=listOf(100 to 0,0 to 100,100 to 100,100 to 20)[i];mix(p.first,p.second)}}
        tap(R.id.musicLoop){loop=(loop+1)%4;prefs.edit().putInt("loop",loop).apply();render()}
        tap(R.id.btnJianpu){jianpu=!jianpu;prefs.edit().putBoolean("jianpu",jianpu).apply();render()}
        tap(R.id.btnExpClose){activity.finish()}
        tap(R.id.btnHelp){showDiagnostics()}
        // These retained original entry controls are not simulated or sent to the live service.
        intArrayOf(R.id.btnExpPlay,R.id.musicPlay,R.id.musicPrev,R.id.musicNext).forEach{pending(it,"P04 音频")}
        s(R.id.musicSeek).isEnabled=false
        tap(R.id.r7Visual){showVisualSettings()}
        pending(R.id.btnExpMin,"P06 窗口")
        tap(R.id.musicWide){openStage()}
        intArrayOf(R.id.r7NavLibrary,R.id.r7NavReq,R.id.musicLibrary,R.id.musicRequests,R.id.musicSync,R.id.musicImport,R.id.musicFolder,R.id.v49Scope).forEach{pending(it,"P03/P07 曲库与征集")}
        pending(R.id.musicOffset,"P04 歌词校准");pending(R.id.appUpdate,"P08 热更新")
    }
    private data class Vol(val id:Int,val txt:Int,val key:String,val default:Int,val step:Int,val offset:Int)
    private fun mix(a:Int,b:Int){
        gainA=a;gainV=b;prefs.edit().putInt("gainA",a).putInt("gainV",b).apply();renderMix()
    }
    private fun applyFont(){
        val scale=.9f+fontProgress*.1f
        for((text,base)in baseSizes){
            if(text===cover)continue
            val cap=when(text.id){
                R.id.tvBadge,R.id.tvBigBpm->1.12f
                R.id.r7BrandSub->1.06f
                R.id.tvStatus->1.10f
                R.id.tvBigUnit,R.id.btnTapBpm,R.id.btnRandom->1.14f
                R.id.tvTempoName->1.20f
                R.id.btnExpPlay,R.id.musicPlay,R.id.musicPrev,R.id.musicNext,R.id.tabBtnScore,R.id.tabBtnMetro,R.id.r7NavLibrary,R.id.r7NavReq->1f
                else->1.18f
            }
            text.setTextSize(TypedValue.COMPLEX_UNIT_PX,base*min(scale,cap))
        }
        label(R.id.tvFontScale,"字体大小 ${(scale*100).roundToInt()}%")
    }
    private fun icon(id:Int,name:String,label:String?,size:Double,only:Boolean=false,top:Boolean=false){
        val text=t(id);val draw=icons.get(name,text.currentTextColor,d(size))
        if(top){text.setCompoundDrawables(null,draw,null,null);text.compoundDrawablePadding=d(3.0);text.text=label}
        else{
            val str=if(only)" " else "  "+(label?:text.text.toString())
            text.setCompoundDrawables(null,null,null,null)
            text.text=SpannableString(str).apply{
                setSpan(ImageSpan(draw,if(Build.VERSION.SDK_INT>=29)ImageSpan.ALIGN_CENTER else ImageSpan.ALIGN_BASELINE),0,1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        if(label!=null)text.contentDescription=label
    }
    private fun chip(id:Int,on:Boolean){
        t(id).setTextColor(theme.chipText(on));v(id).background=theme.chip(on);v(id).isSelected=on
    }
    private fun renderMix(){
        label(R.id.labelA,"伴奏 $gainA%");label(R.id.labelV,"人声 $gainV%")
        s(R.id.gainA).progress=gainA;s(R.id.gainV).progress=gainV
        listOf(R.id.modeA,R.id.modeV,R.id.modeBoth,R.id.modeGuide).forEachIndexed{i,id->
            val p=listOf(100 to 0,0 to 100,100 to 100,100 to 20)[i];chip(id,gainA==p.first&&gainV==p.second)
            icon(id,listOf("cg:act_accompany","cg:snd_voice","cg:act_chorus","cg:act_guide")[i],listOf("伴奏","人声","合唱","跟唱")[i],16.0)
        }
    }
    private fun renderBeat(){
        beatIds.forEachIndexed{i,id->
            val b=t(id);b.visibility=if(i<beats&&tab=="metro")View.VISIBLE else View.GONE
            b.text=when(pattern[i]){0->"×";2->"${i+1}★";else->"${i+1}"}
            val strong=pattern[i]==2
            b.background=theme.solid(if(strong)theme.blend(c("surface"),c("accentBeatBg"),.14)else c("surface"),9.0,if(strong)c("accentBeatBg")else c("surfaceStroke"),if(strong)1.2 else 1.0,true)
            b.setTextColor(c(if(strong)"accentBeatBg" else "surfaceText"));b.alpha=if(pattern[i]==0).38f else 1f
        }
    }
    private fun nav(){
        navIds.forEachIndexed{i,id->
            val on=(i==0&&tab=="score")||(i==1&&tab=="metro")
            t(id).setTextColor(c(if(on)"textAccent" else "textSecondary"));v(id).isSelected=on
            v(id).background=if(on)theme.gradient(theme.blend(c("surface"),c("textAccent"),.20),c("surface"),15.0,c("btnStroke")) else null
            icon(id,navIcons[i],listOf("音乐空间","节拍器","圣诗曲库","歌曲征集")[i],19.0,top=true)
            t(id).setPadding(0,d(5.0),0,d(4.0))
        }
    }
    private fun applySystemBars(){
        // PhoneWindow.getInsetsController() can throw before a DecorView exists.
        // Use the attached View controller both initially and on theme changes.
        if (!root.isAttachedToWindow) return
        if(Build.VERSION.SDK_INT>=30){
            val flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            root.windowInsetsController?.setSystemBarsAppearance(if(theme.palette.light)flags else 0,flags)
        }
        @Suppress("DEPRECATION")
        activity.window.statusBarColor=c("swatch")
        @Suppress("DEPRECATION")
        activity.window.navigationBarColor=c("swatch")
    }
    private fun render(){
        root.background=theme.shell()
        wallpaper.refresh(theme.palette.key)
        applySystemBars()
        walk(ui){x->
            if(x is TextView){
                val name=runCatching{activity.resources.getResourceEntryName(x.id)}.getOrDefault("")
                x.setTextColor(c(if(name.startsWith("tvSec")||name.startsWith("tvSub")||name in listOf("musicInfo","mainVizLabel","appUpdateInfo","r7BrandSub","tvStatus","tvTempoName","r7BpmLabel")||x.id==View.NO_ID)"textSecondary" else "textPrimary"))
            }else if(x is SeekBar){
                x.progressTintList=ColorStateList.valueOf(c("chipActiveBg"))
                x.thumbTintList=ColorStateList.valueOf(c("textAccent"))
            }
        }
        val cardIds=intArrayOf(R.id.metroHeroCard,R.id.metroSigCard,R.id.metroPrefCard,R.id.mixCard,R.id.tabTrack)
        cardIds.forEachIndexed{i,id->v(id).background=theme.card(if(i==0)20.0 else if(i==4)22.0 else 18.0);if(i<4)v(id).elevation=d(if(theme.palette.light)1.5 else .5).toFloat()}
        v(R.id.musicCard).background=if(theme.palette.key=="cyber")theme.gradient(Color.parseColor("#7220384B"),Color.parseColor("#96102030"),20.0,Color.parseColor("#6D8DA2"))else theme.card(20.0,true)
        cover.background=theme.solid(c("rowBg"),63.0,c("surfaceStroke"));cover.setTextColor(c("textAccent"))
        label(R.id.tvStatus,"○ 诗歌音乐就绪")
        val heads=intArrayOf(R.id.r7Bpm,R.id.btnExpMin,R.id.r7Visual,R.id.btnHelp,R.id.btnExpClose)
        heads.forEachIndexed{i,id->
            t(id).setTextColor(c(if(i==4)"closeText" else if(i==0||i==2)"textAccent" else "textPrimary"))
            v(id).background=theme.solid(c(if(i==4)"closeBg" else "btnBg"),16.0,c(if(i==4)"closeStroke" else "btnStroke"))
            if(i==3){label(id,"?");t(id).contentDescription="帮助"}else icon(id,listOf("music","r13orb","r7spark","","close")[i],listOf("节拍器","悬浮球","视觉实验室","帮助","关闭")[i],17.0,true)
        }
        sigIds.forEachIndexed{i,id->chip(id,i+1==beats)}
        subIds.forEachIndexed{i,id->chip(id,i+1==subdiv)}
        soundIds.forEachIndexed{i,id->chip(id,sounds[i]==sound);icon(id,"cg:"+listOf("snd_wood","snd_mech","snd_beep","snd_drum","snd_cowbell","snd_clap","snd_piano","snd_drop","snd_voice")[i],
            listOf("经典木鱼","机械发条","电子蜂鸣","架子鼓音","牧牛铃铛","清脆击掌","柔和琴键","水滴清音","中文报数")[i],17.0)}
        themeIds.forEachIndexed{i,id->
            val p=H37Palettes.get(themeNames[i]);val on=p.key==theme.palette.key
            t(id).setTextColor(Color.parseColor(if(p.light)"#1F2937" else "#F8FAFC"))
            v(id).background=theme.solid(Color.parseColor(p["swatch"]),8.0,c(if(on)"textAccent" else "surfaceStroke"),if(on)1.8 else 1.0)
            icon(id,"cg:"+listOf("th_aurora","th_neon","th_paper","th_mist","th_forest","th_amber")[i],p.name,16.0)
        }
        materialIds.forEachIndexed{i,id->chip(id,materials[i]==theme.material);icon(id,"cg:mat_"+materials[i],listOf("丝绒哑瓷","黑胶木艺","硬件键帽")[i],16.0)}
        toggleIds.forEachIndexed{i,id->
            chip(id,isToggle(i));icon(id,listOf("shield","star","wave","bell","star","wave")[i],if(isToggle(i))"开启"else "关闭",12.0)
            v(toggleRows[i]).background=theme.solid(c("rowBg"),12.0,c("rowStroke"),useMaterial=true)
        }
        intArrayOf(R.id.btnMinus5,R.id.btnMinus1,R.id.btnPlus1,R.id.btnPlus5).forEach{v(it).background=theme.solid(c("surface"),8.0,c("surfaceStroke"));t(it).setTextColor(c("btnText"))}
        v(R.id.btnRandom).background=theme.solid(c("randomBg"),10.0,c("randomStroke"));t(R.id.btnRandom).setTextColor(c("randomText"))
        v(R.id.btnTapBpm).background=theme.solid(theme.blend(c("swatch"),c("textAccent"),if(theme.palette.light).14 else .24),10.0,theme.blend(c("swatch"),c("textAccent"),if(theme.palette.light).35 else .45))
        icon(R.id.btnRandom,"cg:act_dice","随机",16.0);icon(R.id.btnTapBpm,"cg:act_tap","测速",16.0)
        for(id in listOf(R.id.btnExpPlay,R.id.musicPlay)){
            v(id).background=theme.gradient(if(id==R.id.musicPlay&&theme.palette.key=="cyber")Color.parseColor("#28CBE7")else c("playStart"),if(id==R.id.musicPlay&&theme.palette.key=="cyber")Color.parseColor("#7665F1")else c("playEnd"),if(id==R.id.musicPlay)22.0 else 26.0)
            t(id).setTextColor(Color.WHITE);icon(id,"play",if(id==R.id.musicPlay)"播放"else"开始节拍",if(id==R.id.musicPlay)26.0 else 25.0,true)
        }
        for((id,name,caption) in listOf(Triple(R.id.musicPrev,"prev","上一首"),Triple(R.id.musicNext,"next","下一首"))){
            chip(id,false);v(id).background=theme.solid(c("btnBg"),23.0,c("btnStroke"));icon(id,name,caption,17.0,true)
        }
        val actions=listOf(Triple(R.id.musicLibrary,"act_library","圣诗曲库"),Triple(R.id.musicSync,"act_sync","检查更新"),Triple(R.id.musicRequests,"act_requests","歌曲征集"),Triple(R.id.musicWide,"act_fullscreen","全屏"),Triple(R.id.musicOffset,"act_offset","歌词校准"),Triple(R.id.musicImport,"act_import","导入"),Triple(R.id.appUpdate,"act_update","应用更新"),Triple(R.id.musicFolder,"act_folder","打开下载目录"))
        actions.forEach{(id,name,caption)->chip(id,id==R.id.musicRequests);icon(id,"cg:$name",caption,16.0)}
        chip(R.id.musicLoop,loop!=0);icon(R.id.musicLoop,"cg:"+listOf("act_loop","act_loop","act_loop_one","act_shuffle")[loop],listOf("顺序","循环播放","单曲","随机")[loop],16.0)
        chip(R.id.v49Scope,false);chip(R.id.btnJianpu,jianpu);label(R.id.btnJianpu,if(jianpu)"简谱 开"else"简谱 关")
        label(R.id.appUpdateInfo,"原生测试 P03-C · H37 界面迁移中")
        t(R.id.lyricNow).setTextColor(if(theme.palette.light)c("textPrimary")else Color.parseColor("#F4FAFF"))
        t(R.id.lyricNow).setShadowLayer(d(if(theme.palette.light)2.0 else 7.0).toFloat(),0f,d(1.0).toFloat(),if(theme.palette.light)0x1A000000 else (c("textAccent") and 0xffffff) or 0x73000000)
        renderBpm();renderBeat();renderMix();applyFont();nav()
    }
    private fun switchTab(new:String,animate:Boolean=true){
        val changed=tab!=new;tab=new;prefs.edit().putString("activeTab",tab).apply()
        val current=v(if(tab=="score")R.id.pageScore else R.id.pageMetro)
        v(R.id.pageScore).visibility=if(tab=="score")View.VISIBLE else View.GONE
        v(R.id.pageMetro).visibility=if(tab=="metro")View.VISIBLE else View.GONE
        (v(R.id.pageScroll) as ScrollView).scrollTo(0,0)
        nav();renderBeat()
        if(changed&&animate){motion.enter(current,listOf(v(R.id.expHeaderDrag),v(R.id.tabTrack)));LabJournal.event("p03.tab.$tab")}
    }
    private fun changeTheme(key:String,origin:View){
        if(key==theme.palette.key)return
        revealAnimator?.cancel()
        if(root.width<=0||root.height<=0){theme.palette=H37Palettes.get(key);render();return}
        val old=Bitmap.createBitmap(root.width,root.height,Bitmap.Config.ARGB_8888)
        root.draw(Canvas(old))
        val rloc=IntArray(2);val sloc=IntArray(2);root.getLocationOnScreen(rloc);origin.getLocationOnScreen(sloc)
        val cx=(sloc[0]-rloc[0]+origin.width*.5f).coerceIn(0f,root.width.toFloat())
        val cy=(sloc[1]-rloc[1]+origin.height*.5f).coerceIn(0f,root.height.toFloat())
        theme.palette=H37Palettes.get(key);prefs.edit().putString("theme",key).apply();render()
        val maxR=hypot(max(cx,root.width-cx).toDouble(),max(cy,root.height-cy).toDouble()).toFloat()+2
        val overlay=object:View(activity){
            var radius=0f
            private val p=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            private val path=Path()
            override fun onDraw(canvas:Canvas){
                val save=canvas.save();path.reset();path.addCircle(cx,cy,max(.01f,radius),Path.Direction.CW)
                if(Build.VERSION.SDK_INT>=26)canvas.clipOutPath(path)else {
                    @Suppress("DEPRECATION")
                    canvas.clipPath(path,Region.Op.DIFFERENCE)
                }
                canvas.drawBitmap(old,0f,0f,p);canvas.restoreToCount(save)
                val fade=min(1f,min(radius/max(1,d(12.0)),max(0f,(maxR-radius)/max(1,d(24.0)))))
                if(fade>0){
                    p.style=Paint.Style.STROKE
                    for((width,alpha,ink)in listOf(Triple(17.0,35,c("textAccent")),Triple(8.0,88,c("textAccent")),Triple(3.2,218,c("badgeEnd")),Triple(1.25,245,Color.WHITE))){
                        p.color=ink;p.alpha=(alpha*fade).roundToInt();p.strokeWidth=d(width).toFloat();canvas.drawCircle(cx,cy,radius,p)
                    };p.style=Paint.Style.FILL;p.alpha=255
                }
            }
        }.apply{isClickable=false;isFocusable=false;importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO}
        root.addView(overlay,FrameLayout.LayoutParams(-1,-1))
        val animator=ValueAnimator.ofFloat(0f,maxR).apply{duration=610;interpolator=AccelerateDecelerateInterpolator()}
        revealAnimator=animator
        animator.addUpdateListener{overlay.radius=it.animatedValue as Float;overlay.invalidate()}
        animator.addListener(object:AnimatorListenerAdapter(){
            private var ended=false
            private fun finish(){if(ended)return;ended=true;root.removeView(overlay);if(revealAnimator===animator)revealAnimator=null;old.recycle()}
            override fun onAnimationCancel(animation:Animator)=finish()
            override fun onAnimationEnd(animation:Animator)=finish()
        })
        animator.start();LabJournal.event("p03.theme.$key")
    }
    private fun showDiagnostics(){
        if(modal!=null)return
        val shade=FrameLayout(activity).apply{setBackgroundColor(0x8C000000.toInt());isClickable=true}
        val box=LinearLayout(activity).apply{
            orientation=LinearLayout.VERTICAL
            setPadding(d(16.0),d(16.0),d(16.0),d(16.0));background=theme.card(24.0)
        }
        shade.addView(box,FrameLayout.LayoutParams(-1,(root.height*.88f).roundToInt().coerceAtLeast(d(260.0)),Gravity.CENTER).apply{leftMargin=d(18.0);rightMargin=d(18.0)})
        root.addView(shade,FrameLayout.LayoutParams(-1,-1))
        modal=shade;modalBack={closeModal()}
        H37HelpPane(activity,theme,box,exportLog){closeModal()}.show()
        motion.enter(box,emptyList())
    }
    private fun openVisualBox(title:String,onBack:()->Unit):Pair<LinearLayout,LinearLayout>{
        closeModal()
        val shade=FrameLayout(activity).apply{setBackgroundColor(0x8C000000.toInt());isClickable=true}
        val box=LinearLayout(activity).apply{
            orientation=LinearLayout.VERTICAL
            setPadding(d(16.0),d(16.0),d(16.0),d(16.0));background=theme.card(24.0)
        }
        val head=TextView(activity).apply{
            text=title;textSize=22f;setTextColor(c("textPrimary"));setTypeface(Typeface.DEFAULT,Typeface.BOLD)
            setPadding(d(6.0),0,d(6.0),d(12.0))
        }
        box.addView(head,LinearLayout.LayoutParams(-1,-2))
        val body=LinearLayout(activity).apply{orientation=LinearLayout.VERTICAL}
        val scroll=ScrollView(activity).apply{isFillViewport=false;addView(body,FrameLayout.LayoutParams(-1,-2))}
        box.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        shade.addView(box,FrameLayout.LayoutParams(-1, (root.height*.84f).roundToInt().coerceAtLeast(d(260.0)),Gravity.CENTER).apply{
            leftMargin=d(22.0);rightMargin=d(22.0)
        })
        root.addView(shade,FrameLayout.LayoutParams(-1,-1));modal=shade;modalBack=onBack
        motion.enter(box,emptyList())
        return box to body
    }
    private fun visualRow(parent:LinearLayout,text:String,selected:Boolean=false,action:()->Unit):TextView{
        val row=TextView(activity).apply {
            this.text=text;textSize=16f;gravity=Gravity.CENTER_VERTICAL
            setTextColor(theme.chipText(selected));background=theme.chip(selected)
            setPadding(d(12.0),d(12.0),d(12.0),d(12.0));setOnClickListener{action()}
        }
        parent.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=d(8.0)})
        return row
    }
    private fun showVisualSettings(){
        val (box,body)=openVisualBox("视觉效果"){closeModal()}
        val names=listOf("音乐可视化","高级音乐场景","封面光圈","低音律动强度","音乐频谱驱动","音频采样轨道","悬浮球风格","胶囊风格","视觉质量","圣光特效","节拍器舞台","四季特效与性能面板","四季氛围","四季粒子密度","四季高潮特效","四季性能档位")
        names.forEach{label->visualRow(body,"$label · 迁移中"){toast("原生测试：$label 尚未实现")}}
        visualRow(body,"主题意境背景 · ${wallpaper.name(theme.palette.key)}"){showWallpaperSettings()}
        visualRow(box,"返回"){closeModal()}
    }
    private fun showWallpaperSettings(){
        val (box,body)=openVisualBox("主题意境背景"){showVisualSettings()}
        val key=theme.palette.key
        val names=H37BackgroundCatalog.names(key)
        val options=listOf("random","song","reroll")+(0..7).map{it.toString()}
        val labels=listOf("每次启动随机","切歌自动换图","立即换一张背景")+names.map{"固定 · $it"}
        var candidate=wallpaper.mode
        val status=TextView(activity).apply{textSize=13f;setTextColor(c("textSecondary"));gravity=Gravity.CENTER;setPadding(0,d(6.0),0,d(8.0))}
        val preview=H37WallpaperPreview(activity,theme)
        // Keep the preview visible while scrolling the choices.
        box.addView(preview,1,LinearLayout.LayoutParams(-1,d(130.0)))
        box.addView(status,2,LinearLayout.LayoutParams(-1,-2))
        var demoStart=SystemClock.elapsedRealtime()
        var lastPreview=-1
        val rows=ArrayList<TextView>()
        fun update(){
            if(!preview.isAttachedToWindow)return
            val idx=when(candidate){
                "random"->wallpaper.index(key)
                "song","reroll"->(wallpaper.index(key)+1+((SystemClock.elapsedRealtime()-demoStart)/2400L).toInt())%8
                else->candidate.toInt()
            }
            status.text=when(candidate){
                "random"->"启动随机 · 当前：${names[idx]}"
                "song"->"切歌换图演示 · ${names[idx]}"
                "reroll"->"随机换图演示 · ${names[idx]}"
                else->"高定预览 · ${names[idx]}"
            }
            if(idx!=lastPreview&&preview.width>0&&preview.height>0){
                lastPreview=idx;wallpaper.preview(key,idx,preview.width,preview.height,preview)
            }
        }
        val tick=object:Runnable{
            override fun run(){if(preview.isAttachedToWindow){update();preview.postDelayed(this,240)}}
        }
        options.forEachIndexed{i,value->
            val row=visualRow(body,labels[i],candidate==value){
                candidate=value;demoStart=SystemClock.elapsedRealtime();lastPreview=-1
                rows.forEachIndexed{j,r->r.background=theme.chip(options[j]==candidate);r.setTextColor(theme.chipText(options[j]==candidate))}
                update()
            }
            rows.add(row)
        }
        visualRow(box,"确认",true){wallpaper.commit(key,candidate);showVisualSettings()}
        visualRow(box,"返回"){showVisualSettings()}
        preview.post(tick)
    }
    private fun closeModal(){wallpaper.cancelPreview();modal?.let{root.removeView(it)};modal=null;modalBack=null;motion.cancel()}
    fun stageIsOpen()=stage!=null
    fun restoreStage(){root.post{if(stage==null&&root.isAttachedToWindow)openStage()}}
    private fun stageBars(hide:Boolean){
        if(Build.VERSION.SDK_INT>=30){
            root.windowInsetsController?.let{c->
                if(hide){c.systemBarsBehavior=WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE;c.hide(WindowInsets.Type.systemBars())}
                else c.show(WindowInsets.Type.systemBars())
            }
        } else {
            @Suppress("DEPRECATION")
            root.systemUiVisibility=if(hide)View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY else 0
        }
        root.requestApplyInsets()
    }
    private fun openStage(){
        if(stage!=null)return
        closeModal();revealAnimator?.cancel();motion.cancel()
        val pane=H37StagePane(activity,theme,stageMode,
            getGain={gainA to gainV},setGain={a,v->mix(a,v);LabJournal.event("p03.stage.mix.$a.$v")},
            getLoop={loop},cycleLoop={loop=(loop+1)%4;prefs.edit().putInt("loop",loop).apply();render();LabJournal.event("p03.stage.loop.$loop")},
            onMode={mode->stageMode=mode;prefs.edit().putInt("stageMode",mode.ordinal).apply()},
            exit={closeStage()},
            loadWallpaper={target,w,h->wallpaper.stage(theme.palette.key,target,w,h)},
            openLibrary={toast("原生测试：P03 曲库界面尚未接入")},
            unavailable={part->toast("原生测试：$part 尚未接入")})
        stage=pane
        ui.importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        ui.visibility=View.INVISIBLE
        root.addView(pane,FrameLayout.LayoutParams(-1,-1));stageBars(true)
        LabJournal.event("p03.stage.open")
    }
    private fun closeStage(restoreBars:Boolean=true){
        val pane=stage?:return
        stage=null;pane.dispose();wallpaper.cancelStage();root.removeView(pane)
        ui.visibility=View.VISIBLE;ui.importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
        if(restoreBars){stageBars(false);render();applySystemBars()}
        LabJournal.event("p03.stage.close")
    }
    fun back():Boolean{if(stage!=null){closeStage();return true};if(modal!=null){val action=modalBack;if(action!=null)action()else closeModal();return true};if(tab!="score"){switchTab("score");return true};return false}
    fun destroy(){closeStage(false);closeModal();revealAnimator?.cancel();motion.cancel();wallpaper.destroy()}
}
