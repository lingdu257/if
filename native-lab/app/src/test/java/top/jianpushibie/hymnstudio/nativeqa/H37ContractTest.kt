package top.jianpushibie.hymnstudio.nativeqa

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class H37ContractTest {
    @Test fun paletteRegistryComplete(){
        assertEquals(6,H37Palettes.all.size)
        val expected=H37Palettes.all.first().tokens.keys
        assertEquals(38,expected.size)
        H37Palettes.all.forEach{ p ->
            assertEquals(expected,p.tokens.keys)
            assertTrue(p.tokens.values.all { it.matches(Regex("#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})")) })
        }
    }
    @Test fun originalJsGeometryGolden(){
        val rows=requireNotNull(javaClass.getResourceAsStream("/h37-motion-golden.csv")).bufferedReader().readLines()
        assertEquals(72,rows.size)
        rows.forEach{ row ->
            val v=row.split(',').map(String::toDouble)
            val r=H37MotionMath.Rect(v[1],v[2],v[3],v[4])
            val root=H37MotionMath.Rect(v[5],v[6],v[7],v[8])
            val anchor=if(v[13]==1.0)H37MotionMath.Rect(30.0,75.0,100.0,60.0)else null
            val p=H37MotionMath.geometry(v[0].toInt(),r,root,v[9].toInt(),v[10].toInt(),v[11]==1.0,v[12]==1.0,anchor,v[14])
            assertEquals("dx "+row,v[15],p.dx,1e-6)
            assertEquals("dy "+row,v[16],p.dy,1e-6)
            assertEquals("sx "+row,v[17],p.sx,1e-6)
            assertEquals("sy "+row,v[18],p.sy,1e-6)
            assertEquals("delay "+row,v[19].toInt(),p.delay)
        }
    }
    @Test fun bagNoImmediateRepeatAndComplete(){
        val b=H37MotionMath.FamilyBag(Random(583))
        val x=List(18*30){b.next()}
        assertTrue(x.zipWithNext().all{(a,b)->a!=b})
        x.chunked(18).forEach{assertEquals((0..17).toSet(),it.toSet())}
    }
    @Test fun nestedLocalPosePreservesWorld(){
        val r=H37MotionMath.Rect(111.0,164.0,40.0,20.0)
        val pr=H37MotionMath.Rect(30.0,40.0,300.0,400.0)
        val w=H37MotionMath.Pose(5.0,-17.0,.76,.91,12)
        val p=H37MotionMath.Pose(-6.0,15.0,.65,.9,10)
        val l=H37MotionMath.relative(w,r,p,pr)
        assertEquals(r.cx+w.dx,pr.cx+p.dx+(r.cx+l.dx-pr.cx)*p.sx,1e-9)
        assertEquals(r.cy+w.dy,pr.cy+p.dy+(r.cy+l.dy-pr.cy)*p.sy,1e-9)
        assertEquals(w.sx,l.sx*p.sx,1e-9)
        assertEquals(w.sy,l.sy*p.sy,1e-9)
    }
}
