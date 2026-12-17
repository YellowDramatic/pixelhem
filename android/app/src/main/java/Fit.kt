// Modified for PixelHem. See android/app/src/main/assets/notices/README.md.
package org.yellowdramatic.pixelhem

enum class LimitIssue(val field: Int) {
    WIDTH(0),
    HEIGHT(1),
    AREA(1),
    MINIMUM(2),
    MAXIMUM(3),
    RANGE(2),
}

class InvalidLimit(val issue: LimitIssue) : IllegalArgumentException(issue.name)

data class FitSpec(val width: Int, val height: Int, val minBytes: Int, val maxBytes: Int) {
    init {
        require(width in 1..4096 && height in 1..4096 && width.toLong() * height <= 8_000_000L)
        require(minBytes >= 0 && maxBytes in 1..20_000_000 && minBytes <= maxBytes)
    }

    companion object {
        fun fromInput(width: String, height: String, minKb: String, maxKb: String): FitSpec {
            val w = width.trim().toIntOrNull()
            val h = height.trim().toIntOrNull()
            if (w == null || w !in 1..4096) throw InvalidLimit(LimitIssue.WIDTH)
            if (h == null || h !in 1..4096) throw InvalidLimit(LimitIssue.HEIGHT)
            if (w.toLong() * h > 8_000_000L) throw InvalidLimit(LimitIssue.AREA)
            val min =
                if (minKb.isBlank()) 0
                else parseBytes(minKb) ?: throw InvalidLimit(LimitIssue.MINIMUM)
            val max = parseBytes(maxKb)?.takeIf { it > 0 } ?: throw InvalidLimit(LimitIssue.MAXIMUM)
            if (min > max) throw InvalidLimit(LimitIssue.RANGE)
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

/**
 * Highest encoder quality whose measured byte count satisfies both inclusive bounds. Do not assume
 * JPEG size is monotone in the encoder's quality parameter.
 */
fun findQuality(spec: FitSpec, measure: (Int) -> Int): QualityMatch? {
    for (quality in 100 downTo 0) {
        val bytes = measure(quality)
        if (bytes in spec.minBytes..spec.maxBytes) return QualityMatch(quality, bytes)
    }
    return null
}
