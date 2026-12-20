package otherside.core

import kotlin.math.pow

class Stereo(val left: FloatArray, val right: FloatArray)

fun dbToGain(db: Double): Double = 10.0.pow(db / 20.0)

/**
 * Plays a mono sound from one direction into one ear only, as a person with one-sided loss hears it.
 * The muted ear's channel is exact silence.
 */
object OneEarRenderer {
    fun render(sound: FloatArray, filter: EarFilter, muted: Ear, gainDb: Double = 0.0): Stereo {
        val g = dbToGain(gainDb).toFloat()
        val scaled = FloatArray(sound.size) { sound[it] * g }
        val hearing = muted.other
        val wet = Convolution.overlapAdd(scaled, filter.forEar(hearing))
        val silent = FloatArray(wet.size)
        return if (hearing == Ear.LEFT) Stereo(wet, silent) else Stereo(silent, wet)
    }

    /** Both ears, for listeners and judges who want to hear the full average-ear scene. */
    fun renderBoth(sound: FloatArray, filter: EarFilter, gainDb: Double = 0.0): Stereo {
        val g = dbToGain(gainDb).toFloat()
        val scaled = FloatArray(sound.size) { sound[it] * g }
        return Stereo(Convolution.overlapAdd(scaled, filter.left), Convolution.overlapAdd(scaled, filter.right))
    }
}

/**
 * Block-by-block renderer for the headset: the source direction can change every block as the head turns.
 * When the filter changes, the block is rendered with both filters and cross-faded, so there is no click.
 */
class StreamingRenderer(private val filters: EarFilterSet, var muted: Ear?) {
    private val taps = filters.taps
    private val history = FloatArray(taps - 1)
    private var current: EarFilter? = null

    /** muted = null renders both ears. */
    fun process(block: FloatArray, azimuth: Double, elevation: Double): Stereo {
        val next = filters.nearest(azimuth, elevation)
        val prev = current ?: next
        val ext = FloatArray(history.size + block.size)
        history.copyInto(ext)
        block.copyInto(ext, history.size)
        val outL = FloatArray(block.size); val outR = FloatArray(block.size)
        val fade = prev !== next
        for (i in block.indices) {
            var l = 0.0; var r = 0.0; var lp = 0.0; var rp = 0.0
            val base = i + taps - 1
            for (k in 0 until taps) {
                val x = ext[base - k].toDouble()
                l += x * next.left[k]; r += x * next.right[k]
                if (fade) { lp += x * prev.left[k]; rp += x * prev.right[k] }
            }
            if (fade) {
                val w = (i + 1).toDouble() / block.size
                l = w * l + (1 - w) * lp; r = w * r + (1 - w) * rp
            }
            outL[i] = l.toFloat(); outR[i] = r.toFloat()
        }
        // keep the last taps-1 input samples
        ext.copyInto(history, 0, ext.size - history.size, ext.size)
        current = next
        when (muted) {
            Ear.LEFT -> outL.fill(0f)
            Ear.RIGHT -> outR.fill(0f)
            null -> {}
        }
        return Stereo(outL, outR)
    }

    fun reset() { history.fill(0f); current = null }
}
