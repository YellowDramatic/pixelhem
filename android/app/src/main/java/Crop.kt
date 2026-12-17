package org.yellowdramatic.pixelhem

import kotlin.math.max

// Offsets are fractions of the output frame, independent of screen density.
data class Crop(val turns: Int = 0, val zoom: Float = 1f, val x: Float = 0f, val y: Float = 0f) {
    fun rotated() = copy(turns = (turns + 1) % 4, x = -y, y = x)

    fun scale(sw: Int, sh: Int, w: Int, h: Int): Float {
        val odd = turns % 2 != 0
        return zoom * max(w.toFloat() / (if (odd) sh else sw), h.toFloat() / (if (odd) sw else sh))
    }

    fun bounded(sw: Int, sh: Int, w: Int, h: Int): Crop {
        val k = scale(sw, sh, w, h)
        val dx = max(0f, ((if (turns % 2 == 0) sw else sh) * k / w - 1) / 2)
        val dy = max(0f, ((if (turns % 2 == 0) sh else sw) * k / h - 1) / 2)
        return copy(x = x.coerceIn(-dx, dx), y = y.coerceIn(-dy, dy))
    }
}
