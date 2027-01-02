package top.jianpushibie.hymnstudio.nativeqa

import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

class H37WallpaperDrawingTest {
    private fun values(a:DoubleArray)=a.joinToString(","){it.toFloat().toRawBits().toString()}
    private fun paint(p:BgPaint):String {
        val s=p.shaderValue
        val b=p.blur
        val shader=if(s==null)"-" else listOf(s.kind,values(s.geometry),s.colors.joinToString(","),values(s.positions)).joinToString(":")
        val blur=if(b==null)"-" else "${b.kind.name}:${b.radius.toFloat().toRawBits()}"
        return listOf(p.flags,p.ink,p.styleValue.name,p.capValue.name,p.stroke.toFloat().toRawBits(),shader,blur).joinToString("|")
    }
    @Test fun all48SourceCanvasCommandTraces(){
        val rows=javaClass.getResourceAsStream("/h37-wallpaper-drawing.tsv")!!.bufferedReader().use{it.readLines().drop(1)}
        assertEquals(144,rows.size)
        val variants=mutableSetOf<String>()
        val mismatches=ArrayList<String>()
        var total=0
        for(line in rows) {
            val a=line.split('\t'); val theme=a[0];val v=a[1];val w=a[2];val h=a[3];val commands=a[4];val expected=a[5]
            variants.add("$theme/$v")
            val digest=MessageDigest.getInstance("SHA-256")
            var count=0
            val sink=object:BgCanvas(){
                override fun emit(kind:String,values:DoubleArray,paint:BgPaint?,path:BgPath?){
                    val pathTrace=path?.ops?.joinToString(";"){it.kind+":"+this@H37WallpaperDrawingTest.values(it.geometry)}?:"-"
                    val record=listOf(kind,this@H37WallpaperDrawingTest.values(values),paint?.let{this@H37WallpaperDrawingTest.paint(it)}?:"-",pathTrace).joinToString("|")+"\n"
                    digest.update(record.toByteArray(Charsets.UTF_8))
                    count++
                }
            }
            H37WallpaperProgram.paintThemeWallpaper(theme,v.toDouble(),w.toDouble(),h.toDouble(),sink)
            val hash=digest.digest().joinToString(""){"%02x".format(it.toInt() and 0xff)}
            if(count!=commands.toInt()||hash!=expected) mismatches.add("$theme/$v ${w}x$h count=$count/$commands hash=$hash expected=$expected")
            total+=count
        }
        assertEquals(48,variants.size)
        assertEquals(17616,total)
        assertTrue(mismatches.joinToString("\n"),mismatches.isEmpty())
    }
}
