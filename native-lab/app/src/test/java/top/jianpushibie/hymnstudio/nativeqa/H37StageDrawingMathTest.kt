package top.jianpushibie.hymnstudio.nativeqa
import org.junit.Assert.*
import org.junit.Test
class H37StageDrawingMathTest {
    @Test fun exactSourceContour(){
        val rows=javaClass.getResourceAsStream("/h37-stage-wave.tsv")!!.bufferedReader().use{it.readLines().drop(1)}
        assertEquals(7,rows.size)
        rows.forEach{row->
            val a=row.split('\t');val v=H37StageDrawingMath.profile(a[0])
            assertEquals(a[1].toLong(),H37StageDrawingMath.hash(a[0]))
            assertEquals(48,v.size)
            for(i in v.indices)assertEquals(a[i+2].toDouble(),v[i],1e-12)
        }
    }
}
