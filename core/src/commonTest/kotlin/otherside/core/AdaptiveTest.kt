package otherside.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class AdaptiveTest {
    @Test fun neverRepeatsBackToBack() {
        val s = AdaptiveScheduler(seed = 3)
        var last = -1
        repeat(2000) { val i = s.next(); assertNotEquals(last, i); last = i; s.record(i, 40.0) }
    }

    @Test fun everyDirectionStillComesUp() {
        val s = AdaptiveScheduler(seed = 4)
        repeat(1000) { val i = s.next(); s.record(i, if (i == 5) 150.0 else 0.0) }
        for (i in s.targets.indices) assertTrue(s.timesSeen(i) > 0, "direction $i starved")
    }

    @Test fun weakDirectionsComeUpMore() {
        val s = AdaptiveScheduler(seed = 5)
        repeat(3000) { val i = s.next(); s.record(i, if (i in 2..4) 120.0 else 5.0) }
        val weak = (2..4).sumOf { s.timesSeen(it) } / 3.0
        val strong = (10..20).sumOf { s.timesSeen(it) } / 11.0
        assertTrue(weak > 3 * strong, "weak $weak strong $strong")
    }

    @Test fun weightsStayBounded() {
        val s = AdaptiveScheduler(seed = 6)
        s.record(0, 180.0); s.record(1, 0.0)
        assertEquals(1.25, s.weight(0), 1e-12); assertEquals(0.25, s.weight(1), 1e-12)
        assertTrue(s.weights().all { it in 0.25..1.25 })
    }

    @Test fun firstRecordReplacesThePrior() {
        val s = AdaptiveScheduler(seed = 1)
        s.record(3, 30.0); assertEquals(0.25 + 30.0 / 90, s.weight(3), 1e-12)
        s.record(3, 90.0); assertEquals(0.25 + (0.7 * 30 + 0.3 * 90) / 90, s.weight(3), 1e-12)
    }

    @Test fun deterministic() {
        val a = AdaptiveScheduler(seed = 9); val b = AdaptiveScheduler(seed = 9)
        repeat(200) { val i = a.next(); assertEquals(i, b.next()); a.record(i, 20.0); b.record(i, 20.0) }
    }

    @Test fun rejectsBadRecords() {
        val s = AdaptiveScheduler(seed = 1)
        assertFailsWith<IllegalArgumentException> { s.record(99, 10.0) }
        assertFailsWith<IllegalArgumentException> { s.record(0, 200.0) }
        assertFailsWith<IllegalArgumentException> { AdaptiveScheduler(targets = listOf(1.0)) }
    }
}
