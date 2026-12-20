package otherside.core

/** Kinds of block in the pilot (docs/pilot-plan.md). */
enum class BlockKind(val feedback: Boolean, val scored: Boolean) {
    PRE_TEST(false, true), POST_TEST(false, true), PRACTICE(true, false), REPEAT(false, false)
}

/** Which condition a block belongs to: the practice side (feedback) or the repeat side (no feedback). */
enum class Condition { PRACTICE_SIDE, REPEAT_SIDE }

data class Trial(val index: Int, val targetAzimuth: Double, val sound: SoundId, val gainDb: Double)

data class Block(val kind: BlockKind, val condition: Condition, val muted: Ear, val trials: List<Trial>) {
    val feedback: Boolean get() = kind.feedback
}

data class DayPlan(val participant: Int, val day: Int, val blocks: List<Block>)

/**
 * The locked pilot schedule. Everything is decided by the participant number and the day,
 * so the same person on the same day always gets the same trials in the same order.
 */
object PilotProtocol {
    const val DAYS = 3
    const val TEST_TRIALS = 36
    const val TRAIN_TRIALS = 48
    const val GAIN_SD_DB = 2.0
    const val GAIN_LIMIT_DB = 5.0

    /** 24 targets, every 15 degrees. */
    val targets: List<Double> = (0 until 24).map { it * 15.0 }

    /** Test targets: 12 directions, none on the midline (15, 45, ... 345). */
    val testTargets: List<Double> = (0 until 12).map { 15.0 + it * 30.0 }

    /** Odd participant numbers practise with the left ear muted, even ones with the right ear muted. */
    fun practiceEar(participant: Int): Ear = if (participant % 2 == 1) Ear.LEFT else Ear.RIGHT

    fun mutedFor(participant: Int, condition: Condition): Ear =
        if (condition == Condition.PRACTICE_SIDE) practiceEar(participant) else practiceEar(participant).other

    fun plan(participant: Int, day: Int): DayPlan {
        require(participant >= 1) { "participant numbers start at 1" }
        require(day in 1..DAYS) { "day must be 1 to $DAYS" }
        val blocks = mutableListOf<Block>()
        if (day == 1) {
            blocks += testBlock(participant, day, BlockKind.PRE_TEST, Condition.PRACTICE_SIDE)
            blocks += testBlock(participant, day, BlockKind.PRE_TEST, Condition.REPEAT_SIDE)
        }
        val practiceFirst = day % 2 == 1
        val order = if (practiceFirst) listOf(Condition.PRACTICE_SIDE, Condition.REPEAT_SIDE)
        else listOf(Condition.REPEAT_SIDE, Condition.PRACTICE_SIDE)
        for (c in order) blocks += trainBlock(participant, day, c)
        if (day == DAYS) {
            blocks += testBlock(participant, day, BlockKind.POST_TEST, Condition.PRACTICE_SIDE)
            blocks += testBlock(participant, day, BlockKind.POST_TEST, Condition.REPEAT_SIDE)
        }
        return DayPlan(participant, day, blocks)
    }

    private fun rngFor(participant: Int, day: Int, kind: BlockKind, condition: Condition) =
        Rng(Rng.seedOf("P$participant/D$day/$kind/$condition"))

    private fun gain(rng: Rng): Double =
        (rng.nextGaussian() * GAIN_SD_DB).coerceIn(-GAIN_LIMIT_DB, GAIN_LIMIT_DB)

    private fun testBlock(participant: Int, day: Int, kind: BlockKind, condition: Condition): Block {
        val rng = rngFor(participant, day, kind, condition)
        val pairs = mutableListOf<Pair<Double, SoundId>>()
        for (t in testTargets) for (s in SoundId.entries) pairs += t to s
        rng.shuffle(pairs)
        val trials = pairs.mapIndexed { i, (t, s) -> Trial(i, t, s, gain(rng)) }
        return Block(kind, condition, mutedFor(participant, condition), trials)
    }

    private fun trainBlock(participant: Int, day: Int, condition: Condition): Block {
        val kind = if (condition == Condition.PRACTICE_SIDE) BlockKind.PRACTICE else BlockKind.REPEAT
        val rng = rngFor(participant, day, kind, condition)
        val sounds = SoundId.entries
        val pairs = mutableListOf<Pair<Double, SoundId>>()
        for ((ti, t) in targets.withIndex()) for (rep in 0 until 2) pairs += t to sounds[(ti + rep + day) % sounds.size]
        rng.shuffle(pairs)
        val trials = pairs.mapIndexed { i, (t, s) -> Trial(i, t, s, gain(rng)) }
        return Block(kind, condition, mutedFor(participant, condition), trials)
    }
}
