package otherside.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RngTest {
    @Test fun sameSeedSameStream() {
        val a = Rng(42); val b = Rng(42)
        repeat(1000) { assertEquals(a.nextLong(), b.nextLong()) }
    }

    @Test fun knownSplitMixValue() {
        // first output of SplitMix64 seeded with 0 is 0xE220A8397B1DCDAF
        assertEquals(-0x1ddf57c684e23251L, Rng(0).nextLong())
    }

    @Test fun uniformInRangeWithRightMean() {
        val r = Rng(7); var s = 0.0
        repeat(20000) { val u = r.nextDouble(); assertTrue(u >= 0.0 && u < 1.0); s += u }
        assertTrue(abs(s / 20000 - 0.5) < 0.01)
    }

    @Test fun gaussianMoments() {
        val r = Rng(9); var s = 0.0; var s2 = 0.0; val n = 40000
        repeat(n) { val g = r.nextGaussian(); s += g; s2 += g * g }
        assertTrue(abs(s / n) < 0.02); assertTrue(abs(s2 / n - 1.0) < 0.03)
    }

    @Test fun nextIntBounds() {
        val r = Rng(3); val hits = IntArray(5)
        repeat(5000) { hits[r.nextInt(5)]++ }
        assertTrue(hits.all { it in 850..1150 })
    }

    @Test fun shuffleIsAPermutation() {
        val r = Rng(11)
        repeat(20) {
            val l = (0 until 50).toMutableList(); r.shuffle(l)
            assertEquals((0 until 50).toList(), l.sorted())
        }
    }

    @Test fun seedOfIsStableAndDistinct() {
        assertEquals(Rng.seedOf("P1/D1"), Rng.seedOf("P1/D1"))
        assertNotEquals(Rng.seedOf("P1/D1"), Rng.seedOf("P1/D2"))
        assertEquals(-0x340d631b7bdddcdbL, Rng.seedOf(""))
    }
}
