package otherside.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/** The three practice sounds, made by code (no recordings, no licences needed). All have the same RMS level. */
enum class SoundId(val label: String) { BELL("bell"), KNOCK("knock"), NOISE("noise burst") }

object SoundBank {
    const val SAMPLE_RATE = 44100
    const val DURATION_MS = 300
    const val TARGET_RMS_DB = -26.0
    val length: Int get() = SAMPLE_RATE * DURATION_MS / 1000

    fun make(id: SoundId, sampleRate: Int = SAMPLE_RATE): FloatArray {
        val n = sampleRate * DURATION_MS / 1000
        val x = DoubleArray(n)
        when (id) {
            SoundId.BELL -> {
                // inharmonic partials of a small bicycle bell, fundamental near 2.4 kHz
                val f0 = 2400.0
                val partials = doubleArrayOf(1.0, 1.52, 2.76, 3.9)
                val amps = doubleArrayOf(1.0, 0.7, 0.45, 0.3)
                val decay = doubleArrayOf(9.0, 12.0, 16.0, 22.0)
                for (i in 0 until n) {
                    val t = i.toDouble() / sampleRate
                    var s = 0.0
                    for (k in partials.indices) s += amps[k] * exp(-decay[k] * t) * sin(2 * PI * f0 * partials[k] * t)
                    x[i] = s
                }
            }
            SoundId.KNOCK -> {
                // a knuckle on wood: two damped body modes plus a short contact click
                val rng = Rng(Rng.seedOf("knock"))
                for (i in 0 until n) {
                    val t = i.toDouble() / sampleRate
                    var s = 0.9 * exp(-38.0 * t) * sin(2 * PI * 190.0 * t) + 0.6 * exp(-60.0 * t) * sin(2 * PI * 620.0 * t)
                    if (t < 0.004) s += 0.8 * (1 - t / 0.004) * rng.nextGaussian()
                    x[i] = s
                }
            }
            SoundId.NOISE -> {
                val rng = Rng(Rng.seedOf("noise"))
                for (i in 0 until n) x[i] = rng.nextGaussian()
            }
        }
        applyRamps(x, sampleRate, if (id == SoundId.NOISE) 10.0 else 2.0, 10.0)
        normaliseRms(x, TARGET_RMS_DB)
        return FloatArray(n) { x[it].toFloat() }
    }

    fun rmsDb(x: FloatArray): Double {
        var s = 0.0
        for (v in x) s += v.toDouble() * v
        return 10 * kotlin.math.log10(s / x.size + 1e-30)
    }

    private fun applyRamps(x: DoubleArray, sampleRate: Int, onMs: Double, offMs: Double) {
        val on = (onMs * sampleRate / 1000).toInt().coerceAtMost(x.size)
        val off = (offMs * sampleRate / 1000).toInt().coerceAtMost(x.size)
        for (i in 0 until on) x[i] *= 0.5 * (1 - cos(PI * i / on))
        for (i in 0 until off) x[x.size - 1 - i] *= 0.5 * (1 - cos(PI * i / off))
    }

    private fun normaliseRms(x: DoubleArray, db: Double) {
        var s = 0.0
        for (v in x) s += v * v
        val rms = sqrt(s / x.size)
        val g = dbToGain(db) / rms
        for (i in x.indices) x[i] *= g
    }
}
