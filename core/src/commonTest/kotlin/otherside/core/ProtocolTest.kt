package otherside.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ProtocolTest {
    private val people = 1..8

    @Test fun dayShapes() {
        for (p in people) {
            assertEquals(listOf(BlockKind.PRE_TEST, BlockKind.PRE_TEST, BlockKind.PRACTICE, BlockKind.REPEAT), PilotProtocol.plan(p, 1).blocks.map { it.kind })
            assertEquals(listOf(BlockKind.REPEAT, BlockKind.PRACTICE), PilotProtocol.plan(p, 2).blocks.map { it.kind })
            assertEquals(listOf(BlockKind.PRACTICE, BlockKind.REPEAT, BlockKind.POST_TEST, BlockKind.POST_TEST), PilotProtocol.plan(p, 3).blocks.map { it.kind })
        }
    }

    @Test fun trialCounts() {
        for (p in people) for (d in 1..3) for (b in PilotProtocol.plan(p, d).blocks) {
            val expected = if (b.kind.scored) PilotProtocol.TEST_TRIALS else PilotProtocol.TRAIN_TRIALS
            assertEquals(expected, b.trials.size)
            assertEquals((0 until expected).toList(), b.trials.map { it.index })
        }
    }

    @Test fun testBlocksAreBalanced() {
        for (p in people) for (d in listOf(1, 3)) for (b in PilotProtocol.plan(p, d).blocks.filter { it.kind.scored }) {
            val pairs = b.trials.map { it.targetAzimuth to it.sound }.toSet()
            assertEquals(36, pairs.size) // every test direction with every sound, once
            assertTrue(b.trials.all { Sides.of(it.targetAzimuth, b.muted) != Side.MIDLINE })
            assertEquals(18, b.trials.count { Sides.of(it.targetAzimuth, b.muted) == Side.DEAF })
        }
    }

    @Test fun trainingBlocksCoverEveryDirectionTwiceWithTwoSounds() {
        for (p in people) for (d in 1..3) for (b in PilotProtocol.plan(p, d).blocks.filter { !it.kind.scored }) {
            val byTarget = b.trials.groupBy { it.targetAzimuth }
            assertEquals(24, byTarget.size)
            assertTrue(byTarget.values.all { it.size == 2 && it[0].sound != it[1].sound })
        }
    }

    @Test fun earsFollowParityAndConditions() {
        for (p in people) {
            val practice = PilotProtocol.practiceEar(p)
            assertEquals(if (p % 2 == 1) Ear.LEFT else Ear.RIGHT, practice)
            for (d in 1..3) for (b in PilotProtocol.plan(p, d).blocks) {
                val expected = if (b.condition == Condition.PRACTICE_SIDE) practice else practice.other
                assertEquals(expected, b.muted)
                assertEquals(b.kind == BlockKind.PRACTICE, b.feedback)
                if (b.kind == BlockKind.PRACTICE) assertEquals(Condition.PRACTICE_SIDE, b.condition)
                if (b.kind == BlockKind.REPEAT) assertEquals(Condition.REPEAT_SIDE, b.condition)
            }
        }
    }

    @Test fun sameInputsSameTrials() {
        for (p in people) for (d in 1..3) assertEquals(PilotProtocol.plan(p, d), PilotProtocol.plan(p, d))
    }

    @Test fun orderDiffersAcrossPeopleAndDays() {
        val a = PilotProtocol.plan(1, 2).blocks[0].trials.map { it.targetAzimuth }
        val b = PilotProtocol.plan(3, 2).blocks[0].trials.map { it.targetAzimuth }
        val c = PilotProtocol.plan(1, 1).blocks[3].trials.map { it.targetAzimuth }
        assertNotEquals(a, b); assertNotEquals(a, c)
    }

    @Test fun preAndPostOrdersDiffer() {
        val pre = PilotProtocol.plan(2, 1).blocks[0].trials; val post = PilotProtocol.plan(2, 3).blocks[2].trials
        assertNotEquals(pre.map { it.targetAzimuth to it.sound }, post.map { it.targetAzimuth to it.sound })
        assertEquals(pre.map { it.targetAzimuth to it.sound }.toSet(), post.map { it.targetAzimuth to it.sound }.toSet())
    }

    @Test fun gainsStayInRange() {
        val all = people.flatMap { p -> (1..3).flatMap { d -> PilotProtocol.plan(p, d).blocks.flatMap { it.trials } } }
        assertTrue(all.all { abs(it.gainDb) <= PilotProtocol.GAIN_LIMIT_DB })
        val mean = all.sumOf { it.gainDb } / all.size
        val sd = kotlin.math.sqrt(all.sumOf { (it.gainDb - mean) * (it.gainDb - mean) } / all.size)
        assertTrue(abs(mean) < 0.2, "mean $mean"); assertTrue(sd in 1.7..2.2, "sd $sd")
    }

    @Test fun rejectsBadInput() {
        assertFailsWith<IllegalArgumentException> { PilotProtocol.plan(0, 1) }
        assertFailsWith<IllegalArgumentException> { PilotProtocol.plan(1, 4) }
        assertFailsWith<IllegalArgumentException> { PilotProtocol.plan(1, 0) }
    }

    @Test fun targetsGrid() {
        assertEquals(24, PilotProtocol.targets.size); assertEquals(345.0, PilotProtocol.targets.last())
        assertEquals(12, PilotProtocol.testTargets.size); assertTrue(PilotProtocol.testTargets.none { it == 0.0 || it == 180.0 })
    }
}
