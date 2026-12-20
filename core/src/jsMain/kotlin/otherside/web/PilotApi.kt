@file:OptIn(ExperimentalJsExport::class)

package otherside.web

import otherside.core.Angles
import otherside.core.Ear
import otherside.core.EarFilterSet
import otherside.core.OneEarRenderer
import otherside.core.PilotCsv
import otherside.core.PilotProtocol
import otherside.core.Rng
import otherside.core.Scoring
import otherside.core.TrialResult

/**
 * What the pilot page calls. The page does no audio maths of its own: every trial is planned,
 * rendered and scored here, by the same Kotlin code the headset app uses.
 */
@JsExport
class PilotSession(filterBytes: ByteArray, val participant: Int, val day: Int) {
    private val filters = EarFilterSet.fromBinary(filterBytes)
    private val plan = PilotProtocol.plan(participant, day)
    private val results = mutableListOf<TrialResult>()
    private val sounds = otherside.core.SoundId.entries.associateWith { otherside.core.SoundBank.make(it) }

    val sampleRate: Double get() = filters.sampleRate
    val blockCount: Int get() = plan.blocks.size
    val notice: String get() = filters.notice

    fun blockKind(b: Int): String = plan.blocks[b].kind.name
    fun blockMuted(b: Int): String = plan.blocks[b].muted.name
    fun blockFeedback(b: Int): Boolean = plan.blocks[b].feedback
    fun blockLength(b: Int): Int = plan.blocks[b].trials.size
    fun trialTarget(b: Int, t: Int): Double = plan.blocks[b].trials[t].targetAzimuth
    fun trialSound(b: Int, t: Int): String = plan.blocks[b].trials[t].sound.label
    fun answeredCount(): Int = results.size

    /** Two channels, [left, right]; the muted ear's channel is silent. */
    fun renderTrial(b: Int, t: Int): Array<FloatArray> {
        val block = plan.blocks[b]; val trial = block.trials[t]
        val s = OneEarRenderer.render(sounds.getValue(trial.sound), filters.nearest(trial.targetAzimuth), block.muted, trial.gainDb)
        return arrayOf(s.left, s.right)
    }

    /** Records an answer and returns the error in degrees. Answers must come in plan order. */
    fun answer(b: Int, t: Int, answerAzimuth: Double, responseMs: Int): Double {
        val expected = indexOfNext()
        require(expected != null && expected.first == b && expected.second == t) { "answer out of order" }
        val block = plan.blocks[b]; val trial = block.trials[t]
        val f = filters.nearest(trial.targetAzimuth)
        val r = TrialResult(participant, day, block.kind, block.condition, block.muted, trial, f.azimuth, f.elevation,
            Angles.wrap360(answerAzimuth), responseMs.toLong())
        results += r
        return r.error
    }

    /** [block, trial] of the next trial, or empty when the day is done. */
    fun next(): Array<Int> = indexOfNext()?.let { arrayOf(it.first, it.second) } ?: arrayOf()

    private fun indexOfNext(): Pair<Int, Int>? {
        var n = results.size
        for ((bi, block) in plan.blocks.withIndex()) {
            if (n < block.trials.size) return bi to n
            n -= block.trials.size
        }
        return null
    }

    /** [side accuracy, mean error, trials] for a block, from the answers so far. */
    fun blockSummary(b: Int): Array<Double> {
        val block = plan.blocks[b]
        val s = Scoring.summarise(results.filter { it.kind == block.kind && it.condition == block.condition })
        return arrayOf(s.sideAccuracy, s.meanError, s.trials.toDouble())
    }

    fun csv(): String = PilotCsv.write(results)

    /** Headphone check: a short noise in one channel only. ear = "LEFT" or "RIGHT". */
    fun channelCheck(ear: String): Array<FloatArray> {
        val n = 13230
        val rng = Rng(Rng.seedOf("check"))
        val x = FloatArray(n) { (0.05 * rng.nextGaussian()).toFloat() * kotlin.math.sin(kotlin.math.PI * it / n).toFloat() }
        val silent = FloatArray(n)
        return if (Ear.valueOf(ear) == Ear.LEFT) arrayOf(x, silent) else arrayOf(silent, x)
    }
}
