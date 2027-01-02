package top.jianpushibie.hymnstudio.nativeqa

import org.junit.Assert.*
import org.junit.Test

class H37BackgroundSelectionTest {
    @Test fun sourceManagerGolden(){
        val randomValues=doubleArrayOf(0.0,.99,.4,.1,.7,.65,.25,.33,.8,.03,.5,.56)
        var pos=0
        val last=mutableMapOf("cyber" to 0,"warm" to 7)
        var persistedMode="-"
        val store=object:H37BackgroundStore {
            override fun last(theme:String)=last[theme]?:-1
            override fun putLast(theme:String,index:Int){last[theme]=index}
            override fun putMode(mode:String){persistedMode=mode}
        }
        val manager=H37BackgroundSelection(store){randomValues[pos++%randomValues.size]}
        val lines=javaClass.getResourceAsStream("/h37-background-golden.tsv")!!.bufferedReader().use{it.readLines()}
        assertEquals(16,lines.size)
        lines.forEach { line ->
            val a=line.split('\t')
            val actual=when(a[0]){
                "resolve"->manager.resolve(a[1]).toString()
                "configure"->{manager.configure(a[1]);"-"}
                "reroll"->manager.reroll(a[1]).first.toString()
                "song"->manager.onSongChanged(a[1],a[2]).toString()
                "name"->manager.currentName(a[1])
                else->error("Unknown test case")
            }
            assertEquals(line,a[3],actual)
            assertEquals(a[4],manager.mode)
            assertEquals(a[5].toInt(),last["cyber"])
            assertEquals(a[6].toInt(),last["warm"])
            assertEquals(a[7],persistedMode)
        }
    }
    @Test fun sourceBakeDimensionsGolden(){
        val lines=javaClass.getResourceAsStream("/h37-background-bake.tsv")!!.bufferedReader().use{it.readLines()}
        assertEquals(6,lines.size)
        lines.forEach{line->
            val a=line.split('\t').map(String::toInt)
            assertEquals(line,H37BackgroundCatalog.Bake(a[3],a[4],a[5]),H37BackgroundCatalog.bake("cyber",a[0],a[1].toDouble(),a[2].toDouble()))
        }
        assertEquals(6,H37BackgroundCatalog.all.size)
        assertTrue(H37BackgroundCatalog.all.values.all{it.size==8})
    }
}
