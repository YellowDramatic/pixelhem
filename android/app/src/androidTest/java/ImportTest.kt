package org.yellowdramatic.pixelhem

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.ExifInterface
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class ImportTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun exportDropsLocationAndLeavesOriginalUntouched() {
        val file = File.createTempFile("fixture", ".jpg", context.cacheDir)
        try {
            val source = Bitmap.createBitmap(240, 320, Bitmap.Config.ARGB_8888)
            source.eraseColor(Color.RED)
            file.outputStream().use {
                assertTrue(source.compress(Bitmap.CompressFormat.JPEG, 95, it))
            }
            source.recycle()
            ExifInterface(file.path).apply {
                setAttribute(ExifInterface.TAG_GPS_LATITUDE, "12/1,0/1,0/1")
                setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, "N")
                setAttribute(ExifInterface.TAG_GPS_LONGITUDE, "34/1,0/1,0/1")
                setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, "E")
                saveAttributes()
            }
            val original = file.readBytes()
            assertNotNull(ExifInterface(file.path).getAttribute(ExifInterface.TAG_GPS_LATITUDE))
            val photo = readImage(context.contentResolver, Uri.fromFile(file))
            val bytes = checkNotNull(encodeBitmap(photo, FitSpec(200, 230, 0, 20000))).bytes
            val exif = ExifInterface(bytes.inputStream())
            assertNull(exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE))
            assertNull(exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE))
            assertArrayEquals(original, file.readBytes())
        } finally {
            file.delete()
        }
    }

    @Test
    fun corruptImageRejected() {
        val file = File.createTempFile("broken", ".jpg", context.cacheDir)
        try {
            file.writeText("invalid")
            assertThrows(IOException::class.java) {
                readImage(context.contentResolver, Uri.fromFile(file))
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun rotatedExportPreservesGeometryAndFlattensTransparency() {
        val source = Bitmap.createBitmap(400, 200, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(source)
        canvas.drawRect(0f, 0f, 200f, 200f, android.graphics.Paint().apply { color = Color.BLUE })
        val bytes =
            checkNotNull(encodeBitmap(source, FitSpec(200, 400, 0, 20000), Crop(turns = 1))).bytes
        val jpg = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        assertTrue(Color.blue(jpg.getPixel(100, 50)) > 240)
        assertTrue(Color.red(jpg.getPixel(100, 50)) < 15)
        assertEquals(Color.WHITE, jpg.getPixel(100, 350))
    }
}
