package org.yellowdramatic.pixelhem

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutTest {
    @Test
    fun narrowOrEnlargedLayoutsStackControls() {
        assertTrue(stackControls(320, 2f))
        assertTrue(stackControls(320, 1f))
        assertTrue(stackControls(412, 1.5f))
        assertFalse(stackControls(412, 1f))
    }
}
