// Modified for PixelHem. See android/app/src/main/assets/notices/README.md.
package org.yellowdramatic.pixelhem

import org.junit.Assert.*
import org.junit.Test

class FitTest {
    @Test
    fun parsesDecimalBoundsExactly() {
        assertEquals(
            FitSpec(200, 230, 10001, 20010),
            FitSpec.fromInput("200", "230", "10.001", "20,01"),
        )
    }

    @Test
    fun acceptsAnOptionalMinimum() {
        assertEquals(0, FitSpec.fromInput("1", "1", "", "2").minBytes)
    }

    @Test
    fun rejectsInvalidInputs() {
        for (params in
            listOf(
                arrayOf("4096", "4096", "", "50"),
                arrayOf("0", "20", "", "5"),
                arrayOf("200", "230", "50", "20"),
                arrayOf("200", "230", "", "0"),
                arrayOf("200", "230", "", "1.0001"),
                arrayOf("200", "230", "", "20001"),
            )) {
            assertTrue(
                runCatching { FitSpec.fromInput(params[0], params[1], params[2], params[3]) }
                    .isFailure
            )
        }
    }

    @Test
    fun findsHighestQualityEvenWhenSizeIsNotMonotone() {
        assertEquals(
            QualityMatch(97, 20),
            findQuality(FitSpec(2, 2, 10, 20)) {
                when (it) {
                    99 -> 9
                    97 -> 20
                    90 -> 16
                    else -> 26
                }
            },
        )
    }

    @Test
    fun includesBothBoundsAndQualityZero() {
        assertEquals(
            QualityMatch(0, 10),
            findQuality(FitSpec(1, 1, 10, 10)) { if (it == 0) 10 else 11 },
        )
    }

    @Test
    fun returnsNoResultAndDoesNotIgnoreMinimum() {
        assertNull(findQuality(FitSpec(1, 1, 10, 20)) { if (it > 50) 21 else 9 })
    }
}
