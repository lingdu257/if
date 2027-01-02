package top.jianpushibie.hymnstudio.nativeqa

import kotlin.math.floor
import kotlin.math.max
import kotlin.random.Random

/** Pure Kotlin port of the locked H37 wallpaper catalog, selection and baking dimensions.
 * Canvas renderer is a separate task; this class does not claim a rendered wallpaper.
 */
internal object H37BackgroundCatalog {
    val all: Map<String, List<String>> = linkedMapOf(
        "cyber" to listOf("冰岛极光湖影","深海星穹银河","月下冰川极夜","圣殿彩穹微光","北极星轨长曝","蓝调云海晨光","冰晶洞穴折射","极地灯塔守望"),
        "oled" to listOf("午夜赛博丝带","深空玫瑰星云","黑金棱镜折射","雨夜霓虹散景","暗夜脉冲星环","紫罗兰薄雾","暗夜激光圣殿","黑曜石流金脉"),
        "paper" to listOf("千里远山烟雨","宣纸洒金笺","宋瓷冰裂暗纹","清风竹影素笺","古琴五线水墨","秋水长天晚照","寒梅映雪工笔","烟雨江南孤舟"),
        "white" to listOf("晨曦薄雾云海","莫奈花园水彩","水晶棱镜晨光","初雪晴岚远山","圣洁教堂柔影","羽翼微风丝带","海天一色浅湾","晨露琉璃折射"),
        "forest" to listOf("幽林晨雾圣光","月下松林剪影","萤火溪谷静夜","苔原极光湖面","雨后竹林青岚","秘境林冠星河","翡翠瀑布水雾","晨雾芦苇湖畔"),
        "warm" to listOf("落日熔金海面","烛光圣殿暖穹","黑胶木艺鎏金","秋日枫林暖雾","壁炉暖焰柔光","大漠星夜金沙","晚霞火烧云海","金色麦浪晚风")
    )
    fun key(theme:String)=if(theme in all)theme else "cyber"
    fun names(theme:String)=all.getValue(key(theme))
    data class Bake(val variant:Int,val width:Int,val height:Int)
    fun bake(theme:String,variant:Int,targetW:Double,targetH:Double):Bake {
        val count=names(theme).size
        val index=((variant%count)+count)%count
        val w=max(180.0,if(targetW.isFinite() && targetW != 0.0)targetW else 720.0)
        val h=max(120.0,if(targetH.isFinite() && targetH != 0.0)targetH else 1280.0)
        val maxSide=max(w,h)
        val scale=if(maxSide>1080.0)1080.0/maxSide else 1.0
        return Bake(index,max(160,floor(w*scale+.5).toInt()),max(110,floor(h*scale+.5).toInt()))
    }
}
internal interface H37BackgroundStore {
    fun last(theme:String):Int
    fun putLast(theme:String,index:Int)
    fun putMode(mode:String)
}
internal class H37BackgroundSelection(
    private val store:H37BackgroundStore,
    private val randomUnit:()->Double = { Random.nextDouble() }
) {
    var mode:String="random"
        private set
    private val sessionPick=mutableMapOf<String,Int>()
    private var lastSongId=""
    fun configure(value:String?) {
        mode=if(value=="random"||value=="song"||value?.matches(Regex("[0-7]"))==true)value!! else "random"
    }
    private fun choose(count:Int,excluded:Int):Int {
        val candidates=(0 until count).filter{it!=excluded}
        val idx=floor(randomUnit()*candidates.size).toInt()
        require(idx in candidates.indices){"Expected random in [0,1)"}
        return candidates[idx]
    }
    fun resolve(theme:String):Int {
        val key=H37BackgroundCatalog.key(theme)
        val count=H37BackgroundCatalog.names(key).size
        if(mode!="random"&&mode!="song") return mode.toInt()%count
        return sessionPick.getOrPut(key) {
            choose(count,store.last(key)).also{store.putLast(key,it)}
        }
    }
    fun onSongChanged(theme:String,songId:String?):Boolean {
        if(mode!="song"||songId.isNullOrEmpty()||songId==lastSongId)return false
        lastSongId=songId
        val key=H37BackgroundCatalog.key(theme)
        val next=choose(H37BackgroundCatalog.names(key).size,resolve(key))
        sessionPick[key]=next
        store.putLast(key,next)
        return true
    }
    fun reroll(theme:String):Pair<Int,String> {
        val key=H37BackgroundCatalog.key(theme)
        val names=H37BackgroundCatalog.names(key)
        val next=choose(names.size,resolve(key))
        sessionPick[key]=next
        if(mode!="song")mode="random"
        store.putLast(key,next);store.putMode(mode)
        return next to names[next]
    }
    fun currentName(theme:String)=H37BackgroundCatalog.names(theme)[resolve(theme)]
}
