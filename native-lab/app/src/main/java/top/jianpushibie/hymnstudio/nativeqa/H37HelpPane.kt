package top.jianpushibie.hymnstudio.nativeqa

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.Toast

/** Native H37 help structure/content. Reference descriptions refer to stable H37,
 * not to presently incomplete lab capabilities. Production checks remain disabled. */
internal class H37HelpPane(
    private val ctx:Context,private val theme:H37Theme,
    private val container:LinearLayout,private val export:()->Unit,private val close:()->Unit
) {
    private val c=H37HelpContent
    private fun d(px:Double)=theme.dp(px)
    private fun ink(key:String)=theme.c(key)
    private fun text(s:String,sp:Float,ink:Int,bold:Boolean=false)=TextView(ctx).apply{
        this.text=s;textSize=sp;setTextColor(ink);setLineSpacing(d(3.0).toFloat(),1.06f)
        if(bold)setTypeface(Typeface.DEFAULT,Typeface.BOLD)
    }
    private fun add(parent:LinearLayout,v:android.view.View,top:Double=0.0){
        parent.addView(v,LinearLayout.LayoutParams(-1,-2).apply{topMargin=d(top)})
    }
    private fun col()=LinearLayout(ctx).apply{orientation=LinearLayout.VERTICAL}
    private fun row()=LinearLayout(ctx).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
    private fun pill(s:String,accent:Int,bg:Int,stroke:Int?=null,sp:Float=10f)=text(s,sp,accent,true).apply{
        gravity=Gravity.CENTER;setPadding(d(6.0),d(4.0),d(6.0),d(4.0));background=theme.solid(bg,99.0,stroke)
    }
    private fun button(parent:LinearLayout,s:String,action:()->Unit){
        add(parent,text(s,14f,ink("textPrimary"),true).apply{
            gravity=Gravity.CENTER;setPadding(d(8.0),d(12.0),d(8.0),d(12.0))
            background=theme.chip(false);setOnClickListener{action()}
        },8.0)
    }
    private fun material(parent:LinearLayout,accent:Int?=null,top:Double=8.0)=col().also{
        it.setPadding(d(12.0),d(11.0),d(12.0),d(11.0))
        it.background=if(accent==null)theme.card(16.0)else theme.solid(
            theme.blend(ink("surface"),accent,if(theme.palette.light).05 else .08),17.0,
            theme.blend(ink("surface"),accent,if(theme.palette.light).26 else .32))
        add(parent,it,top)
    }
    private fun accent(raw:String)=Color.parseColor(raw).let{if(theme.palette.light)theme.blend(it,0xFF0F172A.toInt(),.32)else it}
    private fun section(parent:LinearLayout,name:String,sub:String){
        val r=row();add(parent,r,12.0)
        r.addView(text(name,14f,ink("textPrimary"),true),LinearLayout.LayoutParams(0,-2,1f))
        r.addView(text(sub,10.5f,ink("textSecondary")),LinearLayout.LayoutParams(-2,-2))
    }
    private fun hero(parent:LinearLayout,title:String,desc:String):LinearLayout{
        val box=col().apply{setPadding(d(14.0),d(12.0),d(14.0),d(12.0));background=theme.gradient(ink("playStart"),ink("playEnd"),18.0)}
        add(parent,box,6.0);add(box,text(title,16f,Color.WHITE,true));add(box,text(desc,11.5f,0xFFF1F5F9.toInt()),4.0)
        return box
    }
    private fun strip(parent:LinearLayout,labels:List<String>,color:Int,bg:Int,stroke:Int?=null){
        val r=row();add(parent,r,9.0)
        labels.forEachIndexed{i,label->r.addView(pill(label,color,bg,stroke,9.5f),LinearLayout.LayoutParams(0,-2,1f).apply{if(i<labels.lastIndex)rightMargin=d(5.0)})}
    }
    private fun pair(parent:LinearLayout,item:Pair<String,String>,color:Int){
        add(parent,text(item.first,12f,color,true),8.0);add(parent,text(item.second,11.5f,ink("textPrimary")),1.0)
    }
    private fun overview(body:LinearLayout){
        val h=hero(body,"圣诗音乐助手 · 功能架构","底部四大核心分区等宽直达，双轨同步播放、智能语音避让与剧场视觉融为一体。")
        strip(h,listOf("♪ 音乐空间","⏱ 节拍器","📚 圣诗曲库","✦ 歌曲征集"),Color.WHITE,theme.blend(ink("playStart"),Color.BLACK,.22))
        section(body,"六大核心功能","一眼看懂全部亮点")
        for(item in c.features){
            val raw=Color.parseColor(item.accent);val ac=accent(item.accent);val box=material(body,raw,9.0)
            val r=row();add(box,r)
            val icon=text(item.icon,16f,ac,true).apply{gravity=Gravity.CENTER;background=theme.solid(theme.blend(ink("surface"),raw,if(theme.palette.light).16 else .24),12.0)}
            r.addView(icon,LinearLayout.LayoutParams(d(36.0),d(36.0)).apply{rightMargin=d(10.0)})
            val title=col();r.addView(title,LinearLayout.LayoutParams(0,-2,1f));add(title,text(item.title,14.5f,ink("textPrimary"),true));add(title,text(item.summary,11f,ink("textSecondary")),2.0)
            r.addView(pill(item.tag,ac,theme.blend(ink("surface"),raw,.18)),LinearLayout.LayoutParams(-2,-2))
            item.points.forEach{pair(box,it,ac)}
            strip(box,item.chips,ink("textPrimary"),theme.blend(ink("surface"),raw,.16))
        }
        section(body,"快捷手势速查","高频操作一键掌握")
        val g=material(body)
        for(gesture in c.gestures){
            val a=accent(gesture.accent);val r=row();add(g,r,7.0)
            r.addView(pill(gesture.label,a,theme.blend(ink("surface"),Color.parseColor(gesture.accent),.20),sp=10.5f),LinearLayout.LayoutParams(d(122.0),-2).apply{rightMargin=d(9.0)})
            r.addView(text(gesture.description,11.5f,ink("textPrimary")),LinearLayout.LayoutParams(0,-2,1f))
        }
        section(body,"本机诊断与错误日志","仅存本机 · 不自动上传")
        val diag=material(body)
        add(diag,text("启动及已记录的运行异常仅保存在本机。",11.5f,ink("textSecondary")))
        button(diag,"复制最近错误日志"){
            runCatching{
                ctx.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Hymn Studio 诊断日志",String(LabJournal.snapshot(),Charsets.UTF_8)))
            }.onSuccess{Toast.makeText(ctx,"已复制最近日志，请粘贴发送",Toast.LENGTH_SHORT).show()}
                .onFailure{LabJournal.event("diagnostics.copy_failed");Toast.makeText(ctx,"复制失败",Toast.LENGTH_SHORT).show()}
        }
        button(diag,"导出本地诊断日志",export)
    }
    private fun versions(body:LinearLayout){
        val h=hero(body,c.baselineVersion,"H37 参考源码 · 源包 37 · 源码记载 Build ${c.sourceCode}；实际独立测试 APK ${BuildConfig.VERSION_NAME}")
        button(h,"查看本次更新亮点弹窗"){show(3)}
        section(body,"后台巡检状态","测试隔离")
        val s=material(body)
        add(s,text("曲库、APK 和 JS 热更新的真实联网巡检在后续阶段接入。当前测试应用不访问正式服务。",12f,ink("textSecondary")))
        section(body,"历史更新记录","原 H37 帮助内容")
        c.history.forEach{val v=material(body);pair(v,it,ink("textAccent"))}
    }
    private fun tutorials(body:LinearLayout){
        hero(body,"7 步上手圣诗工坊","每个场景附带操作路径图与实用技巧，跟着流程条点几下就能熟练掌握。")
        for(item in c.tutorials){
            val raw=Color.parseColor(item.accent);val ac=accent(item.accent);val box=material(body,raw,9.0)
            add(box,text("${item.step} · ${item.title}",14.5f,ac,true))
            strip(box,item.flow,ink("textPrimary"),theme.blend(ink("surface"),raw,.18))
            add(box,text(item.body,11.5f,ink("textPrimary")),8.0)
            add(box,text("实用技巧 · ${item.tip}",11f,ac),8.0)
        }
    }
    private fun release(body:LinearLayout){
        hero(body,c.headline,c.subtitle)
        listOf("新增" to c.added,"优化" to c.improved,"移除" to c.removed).forEach{(title,items)->
            section(body,"$title · ${items.size} 项","")
            items.forEach{pair(material(body),it,ink("textAccent"))}
        }
    }
    fun show(tab:Int=0){
        container.removeAllViews()
        add(container,text("HYMN STUDIO · 服务中心",10f,ink("textAccent"),true))
        add(container,text("帮助与教程",22f,ink("textPrimary"),true))
        add(container,text("H37 原功能说明（参考）。测试 APK 尚未接入的功能不代表已经可用。",12f,ink("textSecondary")),4.0)
        val tabs=row();add(container,tabs,9.0)
        listOf("功能总览","版本更新","图文教程").forEachIndexed{i,name->
            tabs.addView(text(name,13f,theme.chipText(tab==i),true).apply{
                gravity=Gravity.CENTER;setPadding(0,d(10.0),0,d(10.0));background=theme.chip(tab==i);setOnClickListener{show(i)}
            },LinearLayout.LayoutParams(0,-2,1f).apply{if(i<2)rightMargin=d(5.0)})
        }
        val body=col()
        val scroll=ScrollView(ctx).apply{addView(body,android.widget.FrameLayout.LayoutParams(-1,-2));overScrollMode=android.view.View.OVER_SCROLL_NEVER}
        container.addView(scroll,LinearLayout.LayoutParams(-1,0,1f).apply{topMargin=d(6.0)})
        when(tab){0->overview(body);1->versions(body);2->tutorials(body);3->release(body)}
        button(container,if(tab==3)"返回版本更新"else"关闭帮助"){if(tab==3)show(1)else close()}
        LabJournal.event("p03.help.tab.$tab")
    }
}
