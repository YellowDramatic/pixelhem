// Modified for PixelHem. See android/app/src/main/assets/notices/README.md.
package org.yellowdramatic.pixelhem

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JpegDeviceTest {
    @Test
    fun exportsAnActualJpegAtExactDimensionsWithinTheBounds() {
        val source = Bitmap.createBitmap(160, 80, Bitmap.Config.ARGB_8888)
        // A solid color can compress below the minimum at every quality on API 28.
        // Use a repeatable gradient that exercises both JPEG size bounds.
        for (y in 0 until source.height) {
            for (x in 0 until source.width) {
                source.setPixel(x, y, Color.rgb(x, y * 3, (x * 7 + y * 5) % 256))
            }
        }
        try {
            val result = checkNotNull(encodeBitmap(source, FitSpec(200, 230, 1000, 10000)))
            assertTrue(result.bytes.size in 1000..10000)
            assertEquals(0xFF, result.bytes[0].toInt() and 0xFF)
            assertEquals(0xD8, result.bytes[1].toInt() and 0xFF)
            val decoded =
                checkNotNull(BitmapFactory.decodeByteArray(result.bytes, 0, result.bytes.size))
            try {
                assertEquals(200, decoded.width)
                assertEquals(230, decoded.height)
            } finally {
                decoded.recycle()
            }
            assertNull(encodeBitmap(source, FitSpec(200, 230, 0, 1)))
        } finally {
            source.recycle()
        }
    }
}
