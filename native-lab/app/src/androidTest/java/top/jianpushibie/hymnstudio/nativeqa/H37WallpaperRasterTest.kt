package top.jianpushibie.hymnstudio.nativeqa

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.MessageDigest

/**
 * Real Android Canvas/Bitmap raster probe. This is independent of the JVM
 * drawing command trace and must not be used to claim pixel-for-pixel H37 parity.
 */
@RunWith(AndroidJUnit4::class)
class H37WallpaperRasterTest {
    @Test fun everySourceVariantRendersDistinctOpaqueArtwork() {
        val hashes=mutableSetOf<String>()
        val report=StringBuilder("theme\tvariant\tw\th\topaque\tcolors\tsha256\n")
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val folder=File(context.filesDir,"lab-diagnostics").apply{mkdirs()}
        try {
            for(theme in H37BackgroundCatalog.all.keys)for(i in 0..7) {
                val bake=H37BackgroundCatalog.bake(theme,i,270.0,480.0)
                val bmp=H37WallpaperNative.render(theme,bake)
                try {
                    val pixels=IntArray(bmp.width*bmp.height)
                    bmp.getPixels(pixels,0,bmp.width,0,0,bmp.width,bmp.height)
                    val md=MessageDigest.getInstance("SHA-256")
                    val data=ByteArray(pixels.size*4)
                    for((index,c) in pixels.withIndex()) {
                        data[index*4]=(c ushr 24).toByte()
                        data[index*4+1]=(c ushr 16).toByte()
                        data[index*4+2]=(c ushr 8).toByte()
                        data[index*4+3]=c.toByte()
                    }
                    val hash=md.digest(data).joinToString(""){"%02x".format(it.toInt() and 255)}
                    val opaque=pixels.count{it ushr 24==255}
                    val colors=pixels.toSet().size
                    report.append("$theme\t$i\t${bmp.width}\t${bmp.height}\t$opaque\t$colors\t$hash\n")
                    assertEquals("$theme/$i bitmap format",Bitmap.Config.ARGB_8888,bmp.config)
                    assertEquals("$theme/$i opaque pixels",pixels.size,opaque)
                    assertTrue("$theme/$i blank or flat",colors>32)
                    assertTrue("$theme/$i duplicate raster",hashes.add(hash))
                } finally { bmp.recycle() }
            }
            assertEquals(48,hashes.size)
        } finally { File(folder,"wallpaper-raster.tsv").writeText(report.toString()) }
    }
}
