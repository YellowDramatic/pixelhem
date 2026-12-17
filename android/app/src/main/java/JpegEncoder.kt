// Modified for PixelHem. See android/app/src/main/assets/notices/README.md.
package org.yellowdramatic.pixelhem

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.net.Uri
import java.io.ByteArrayOutputStream

data class JpegResult(val bytes: ByteArray, val width: Int, val height: Int)

fun readImage(resolver: ContentResolver, uri: Uri): Bitmap {
    val source = ImageDecoder.createSource(resolver, uri)
    val decoded =
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
            val w = info.size.width
            val h = info.size.height
            require(w in 1..65_536 && h in 1..65_536) { "Unsupported image dimensions." }
            // Bound the decoded pixel allocation before the decoder runs.
            var sample = 1
            while ((w.toLong() / sample) * (h.toLong() / sample) > 12_000_000L) sample *= 2
            if (sample > 1) decoder.setTargetSampleSize(sample)
        }
    return decoded
}

fun paintCrop(canvas: Canvas, source: Bitmap, spec: FitSpec, crop: Crop) {
    val k = crop.scale(source.width, source.height, spec.width, spec.height)
    canvas.save()
    canvas.drawColor(Color.WHITE)
    canvas.translate(spec.width * (.5f + crop.x), spec.height * (.5f + crop.y))
    canvas.rotate(90f * crop.turns)
    canvas.scale(k, k)
    canvas.drawBitmap(
        source,
        -source.width / 2f,
        -source.height / 2f,
        Paint(Paint.FILTER_BITMAP_FLAG),
    )
    canvas.restore()
}

internal fun encodeBitmap(
    source: Bitmap,
    spec: FitSpec,
    crop: Crop = Crop(),
    checkCancelled: () -> Unit = {},
): JpegResult? {
    val resized = Bitmap.createBitmap(spec.width, spec.height, Bitmap.Config.ARGB_8888)
    try {
        paintCrop(Canvas(resized), source, spec, crop)
        val buffer = ByteArrayOutputStream()
        findQuality(spec) { quality ->
            checkCancelled()
            check(resized.compress(Bitmap.CompressFormat.JPEG, quality, buffer)) {
                "JPEG encoding failed."
            }
            buffer.size().also { if (it !in spec.minBytes..spec.maxBytes) buffer.reset() }
        } ?: return null
        return JpegResult(buffer.toByteArray(), spec.width, spec.height)
    } finally {
        resized.recycle()
    }
}
