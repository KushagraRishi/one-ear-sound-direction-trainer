package otherside.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScoringTest {
    private fun result(target: Double, answer: Double, muted: Ear = Ear.LEFT) = TrialResult(
        1, 1, BlockKind.PRE_TEST, Condition.PRACTICE_SIDE, muted, Trial(0, target, SoundId.BELL, 0.0), target, 0.0, answer, 900,
    )

    @Test fun summaryCounts() {
        val rs = listOf(result(45.0, 60.0), result(45.0, 300.0), result(180.0, 170.0), result(300.0, 250.0))
        val s = Scoring.summarise(rs)
        assertEquals(4, s.trials); assertEquals(3, s.sidedTrials); assertEquals(2, s.sideCorrect)
        assertEquals((15.0 + 105.0 + 10.0 + 50.0) / 4, s.meanError, 1e-9)
        assertEquals(2.0 / 3, s.sideAccuracy, 1e-12)
    }

    @Test fun emptySummary() {
        val s = Scoring.summarise(emptyList())
        assertEquals(0, s.trials); assertTrue(s.meanError.isNaN()); assertTrue(s.sideAccuracy.isNaN())
    }

    @Test fun frontBackCounted() {
        val s = Scoring.summarise(listOf(result(30.0, 150.0), result(30.0, 40.0), result(200.0, 340.0)))
        assertEquals(2, s.frontBackConfusions)
    }

    @Test fun errorAndSideOnTheResult() {
        val r = result(350.0, 10.0, Ear.RIGHT)
        assertEquals(20.0, r.error, 1e-9); assertEquals(false, r.sideCorrect)
        assertEquals(null, result(0.0, 10.0).sideCorrect)
    }

    @Test fun sideMapSectors() {
        val rs = listOf(result(15.0, 20.0), result(15.0, 340.0), result(195.0, 200.0), result(0.0, 0.0))
        val m = Scoring.sideMap(rs)
        assertEquals(12, m.size); assertEquals(0.5, m[0], 1e-12); assertEquals(1.0, m[6], 1e-12)
        assertTrue(m[3].isNaN())
    }
}
