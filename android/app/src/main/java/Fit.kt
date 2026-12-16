// Adapted from ImageFit. See android/app/src/main/assets/notices/README.md.
package org.yellowdramatic.pixelhem

data class FitSpec(val width: Int, val height: Int, val minBytes: Int, val maxBytes: Int) {
    init {
        require(width in 1..4096 && height in 1..4096 && width.toLong() * height <= 8_000_000L)
        require(minBytes >= 0 && maxBytes in 1..20_000_000 && minBytes <= maxBytes)
    }

    companion object {
        fun fromInput(width: String, height: String, minKb: String, maxKb: String): FitSpec {
            val w = width.trim().toIntOrNull()
            val h = height.trim().toIntOrNull()
            require(w != null && h != null && w in 1..4096 && h in 1..4096 &&
                w.toLong() * h <= 8_000_000L) {
                "Enter dimensions from 1 to 4096 px, up to 8 megapixels total."
            }
            val min = if (minKb.isBlank()) 0 else parseBytes(minKb)
            val max = parseBytes(maxKb)
            require(min != null && max != null && max > 0 && min <= max) {
                "Enter a maximum above 0 KB (up to 20,000 KB). The optional minimum cannot exceed it."
            }
            return FitSpec(w, h, min, max)
        }

        private fun parseBytes(input: String): Int? {
            val clean = input.trim().replace(',', '.')
            if (!Regex("""[0-9]{1,5}(\.[0-9]{1,3})?""").matches(clean)) return null
            return clean.toBigDecimal().movePointRight(3).toInt().takeIf { it in 0..20_000_000 }
        }
    }
}

data class QualityMatch(val quality: Int, val bytes: Int)

/** Highest encoder quality whose measured byte count satisfies both inclusive bounds.
 * Do not assume JPEG size is monotone in the encoder's quality parameter. */
fun findQuality(spec: FitSpec, measure: (Int) -> Int): QualityMatch? {
    for (quality in 100 downTo 0) {
        val bytes = measure(quality)
        if (bytes in spec.minBytes..spec.maxBytes) return QualityMatch(quality, bytes)
    }
    return null
}
