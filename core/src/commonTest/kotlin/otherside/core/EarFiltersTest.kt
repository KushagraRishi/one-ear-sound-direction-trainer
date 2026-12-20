package otherside.core

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class EarFiltersTest {
    @Test fun binaryRoundTrip() {
        val set = Fixtures.ring()
        val back = EarFilterSet.fromBinary(Fixtures.toBinary(set))
        assertEquals(set.filters.size, back.filters.size); assertEquals(set.taps, back.taps)
        assertEquals("test", back.notice); assertEquals(44100.0, back.sampleRate)
        for (i in set.filters.indices) {
            assertEquals(set.filters[i].azimuth, back.filters[i].azimuth, 1e-6)
            assertContentEquals(set.filters[i].left, back.filters[i].left)
            assertContentEquals(set.filters[i].right, back.filters[i].right)
        }
    }

    @Test fun rejectsBadFiles() {
        val good = Fixtures.toBinary(Fixtures.ring())
        assertFailsWith<IllegalArgumentException> { EarFilterSet.fromBinary(good.copyOf(4)) }
        val bad = good.copyOf(); bad[0] = 'X'.code.toByte()
        assertFailsWith<IllegalArgumentException> { EarFilterSet.fromBinary(bad) }
        assertFailsWith<IllegalArgumentException> { EarFilterSet.fromBinary(good + byteArrayOf(0)) }
        assertFailsWith<IllegalArgumentException> { EarFilterSet.fromBinary(good.copyOf(good.size - 3)) }
        val v2 = good.copyOf(); v2[5] = 2
        assertFailsWith<IllegalArgumentException> { EarFilterSet.fromBinary(v2) }
    }

    @Test fun nearestOnTheRing() {
        val set = Fixtures.ring()
        for (az in 0 until 360 step 5) {
            val f = set.nearest(az.toDouble())
            assertEquals(true, Angles.azimuthError(az.toDouble(), f.azimuth) <= 7.5 + 1e-9, "az=$az got ${f.azimuth}")
            assertEquals(0.0, f.elevation)
        }
        assertSame(set.filters.last(), set.nearest(123.0, 85.0))
    }

    @Test fun constructorChecks() {
        assertFailsWith<IllegalArgumentException> { EarFilterSet(44100.0, 4, "", emptyList()) }
        assertFailsWith<IllegalArgumentException> { EarFilterSet(44100.0, 4, "", listOf(EarFilter(0.0, 0.0, FloatArray(4), FloatArray(3)))) }
        val f = EarFilter(0.0, 0.0, floatArrayOf(1f), floatArrayOf(2f))
        assertEquals(1f, f.forEar(Ear.LEFT)[0]); assertEquals(2f, f.forEar(Ear.RIGHT)[0])
    }
}
