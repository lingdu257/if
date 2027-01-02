package top.jianpushibie.hymnstudio.nativeqa

import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

class H37HelpContentTest {
    @Test fun exactSourceHelpContent() {
        val c=H37HelpContent
        assertEquals(6,c.features.size)
        assertEquals(6,c.gestures.size)
        assertEquals(7,c.tutorials.size)
        assertEquals(49,c.history.size)
        val values=mutableListOf(c.baselineVersion,c.releaseVersion,c.sourceCode.toString(),c.date,c.headline,c.subtitle)
        fun pairs(p:List<Pair<String,String>>){p.forEach{values.add(it.first);values.add(it.second)}}
        pairs(c.added);pairs(c.improved);pairs(c.removed)
        c.features.forEach { f->
            values.addAll(listOf(f.icon,f.accent,f.tag,f.title,f.summary));pairs(f.points);values.addAll(f.chips)
        }
        c.gestures.forEach{values.addAll(listOf(it.label,it.description,it.accent))}
        c.tutorials.forEach{values.addAll(listOf(it.step,it.accent,it.title));values.addAll(it.flow);values.addAll(listOf(it.body,it.tip))}
        pairs(c.history)
        val digest=MessageDigest.getInstance("SHA-256").digest(values.joinToString("\u0000").toByteArray(Charsets.UTF_8)).joinToString(""){"%02x".format(it.toInt() and 255)}
        assertEquals("b9225792adb0631504b5cab64754bfc91cf7d86792e2558255cee9cbddf42f50",digest)
    }
}
