package org.yellowdramatic.pixelhem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LimitTest {
    @Test
    fun reportTheFirstInvalidField() {
        fun check(
            issue: LimitIssue,
            w: String = "200",
            h: String = "230",
            min: String = "",
            max: String = "20",
        ) {
            assertEquals(
                issue,
                assertThrows(InvalidLimit::class.java) { FitSpec.fromInput(w, h, min, max) }.issue,
            )
        }
        check(LimitIssue.WIDTH, w = "0")
        check(LimitIssue.HEIGHT, h = "4097")
        check(LimitIssue.AREA, w = "4000", h = "2001")
        check(LimitIssue.MINIMUM, min = "-1")
        check(LimitIssue.MAXIMUM, max = "0")
        check(LimitIssue.RANGE, min = "99")
        assertEquals(20000, FitSpec.fromInput("200", "230", "20", "20").minBytes)
    }
}
