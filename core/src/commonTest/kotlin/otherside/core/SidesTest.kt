package otherside.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SidesTest {
    @Test fun leftMutedMeansLeftIsDeaf() {
        for (a in 1 until 180) assertEquals(Side.DEAF, Sides.of(a.toDouble(), Ear.LEFT))
        for (a in 181 until 360) assertEquals(Side.HEARING, Sides.of(a.toDouble(), Ear.LEFT))
    }

    @Test fun rightMutedMeansRightIsDeaf() {
        for (a in 1 until 180) assertEquals(Side.HEARING, Sides.of(a.toDouble(), Ear.RIGHT))
        for (a in 181 until 360) assertEquals(Side.DEAF, Sides.of(a.toDouble(), Ear.RIGHT))
    }

    @Test fun midline() {
        for (e in Ear.entries) {
            assertEquals(Side.MIDLINE, Sides.of(0.0, e)); assertEquals(Side.MIDLINE, Sides.of(180.0, e))
            assertEquals(Side.MIDLINE, Sides.of(360.0, e)); assertEquals(Side.MIDLINE, Sides.of(-180.0, e))
        }
    }

    @Test fun correctness() {
        assertEquals(true, Sides.correct(45.0, 120.0, Ear.LEFT))
        assertEquals(false, Sides.correct(45.0, 300.0, Ear.LEFT))
        assertEquals(false, Sides.correct(45.0, 0.0, Ear.LEFT)) // answering the midline is not a side
        assertNull(Sides.correct(180.0, 90.0, Ear.RIGHT))
    }

    @Test fun otherEar() {
        assertEquals(Ear.RIGHT, Ear.LEFT.other); assertEquals(Ear.LEFT, Ear.RIGHT.other)
        assertEquals(0, Ear.LEFT.index); assertEquals(1, Ear.RIGHT.index)
    }
}
