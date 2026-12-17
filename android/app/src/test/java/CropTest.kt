package org.yellowdramatic.pixelhem

import org.junit.Assert.*
import org.junit.Test

class CropTest {
    @Test
    fun boundsFollowRotation() {
        val crop = Crop(x = 3f, y = -2f).bounded(400, 200, 100, 100)
        assertEquals(.5f, crop.x, .001f)
        assertEquals(0f, crop.y, .001f)
        assertEquals(.5f, crop.rotated().bounded(400, 200, 100, 100).y, .001f)
    }

    @Test
    fun fullTurnPreservesPosition() {
        val c = Crop(0, 2f, .25f, -.125f)
        assertEquals(c, c.rotated().rotated().rotated().rotated())
    }

    @Test
    fun zoomOutClampsBothAxes() {
        val c = Crop(0, 3f, 1f, -1f)
        val p = c.copy(zoom = 1f).bounded(200, 230, 200, 230)
        assertEquals(0f, p.x, .001f)
        assertEquals(0f, p.y, .001f)
    }
}
