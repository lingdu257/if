package top.jianpushibie.hymnstudio.nativeqa
import org.junit.Assert.*
import org.junit.Test
class H37StageGeometryTest {
    @Test fun sourceStageGeometryAllCases(){
        val rows=javaClass.getResourceAsStream("/h37-stage-geometry.tsv")!!.bufferedReader().use{it.readLines().drop(1)}
        assertEquals(21,rows.size)
        for(r in rows){
            val a=r.split('\t');val g=H37StageGeometry.calculate(a[0].toInt(),a[1].toInt(),a[2].toDouble())
            assertEquals(r,a[3].toBoolean(),g.rotated);assertEquals(r,a[4].toInt(),g.width);assertEquals(r,a[5].toInt(),g.height)
            assertEquals(r,a[6].toDouble(),g.scale,1e-12);assertEquals(r,a[7].toInt(),g.logicalH);assertEquals(r,a[8].toInt(),g.x);assertEquals(r,a[9].toInt(),g.y)
        }
        assertEquals(H37StageMode.VINYL,H37StageMode.VINYL.next().next().next())
    }
}
