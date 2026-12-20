package otherside.core

import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Checks on the shipped average-ear file (assets/average-ear-full.bin, built from the CIPIC data). */
class RealEarDataTest {
    private val set: EarFilterSet by lazy {
        val f = listOf(File("../assets/average-ear-full.bin"), File("assets/average-ear-full.bin")).first { it.exists() }
        EarFilterSet.fromBinary(f.readBytes())
    }

    private fun levelDb(x: FloatArray, lo: Double, hi: Double): Double {
        val n = 4096; val re = DoubleArray(n); val im = DoubleArray(n)
        for (i in 0 until minOf(n, x.size)) re[i] = x[i].toDouble()
        Fft.transform(re, im)
        var s = 0.0; var c = 0
        for (k in 0 until n / 2) { val f = k * 44100.0 / n; if (f in lo..hi) { s += re[k] * re[k] + im[k] * im[k]; c++ } }
        return 10 * kotlin.math.log10(s / c)
    }

    @Test fun header() {
        assertEquals(1250, set.filters.size); assertEquals(256, set.taps); assertEquals(44100.0, set.sampleRate)
        assertTrue(set.notice.contains("Regents of the University of California"))
    }

    /** CIPIC's grid stops 80 degrees off the midline, so 90 and 270 play about 10 degrees away; the rest within 6. */
    @Test fun everyPilotTargetHasAClosePoint() {
        for (t in PilotProtocol.targets) {
            val f = set.nearest(t, 0.0)
            val off = Angles.angleBetween(t, 0.0, f.azimuth, f.elevation)
            val limit = if (t == 90.0 || t == 270.0) 11.0 else 6.0
            assertTrue(off < limit, "target $t nearest ${f.azimuth},${f.elevation} off $off")
            assertTrue(Sides.of(f.azimuth, Ear.LEFT) == Sides.of(t, Ear.LEFT) || Sides.of(t, Ear.LEFT) == Side.MIDLINE)
        }
    }

    @Test fun headShadowInBothEars() {
        val left = set.nearest(90.0); val right = set.nearest(270.0)
        assertTrue(levelDb(right.right, 4000.0, 8000.0) - levelDb(left.right, 4000.0, 8000.0) > 10)
        assertTrue(levelDb(left.left, 4000.0, 8000.0) - levelDb(right.left, 4000.0, 8000.0) > 10)
    }

    @Test fun oneEarListenerHearsTheNearSideLouder() {
        val bell = SoundBank.make(SoundId.BELL)
        // right ear hearing (left muted): a bell on the right is louder than the same bell on the left
        val near = OneEarRenderer.render(bell, set.nearest(270.0), Ear.LEFT)
        val far = OneEarRenderer.render(bell, set.nearest(90.0), Ear.LEFT)
        assertTrue(SoundBank.rmsDb(near.right) - SoundBank.rmsDb(far.right) > 6)
    }

    @Test fun nothingClipsAtTheLoudestSetting() {
        var peak = 0f
        for (id in SoundId.entries) {
            val s = SoundBank.make(id)
            for (t in PilotProtocol.targets) for (muted in Ear.entries) {
                val out = OneEarRenderer.render(s, set.nearest(t), muted, PilotProtocol.GAIN_LIMIT_DB)
                peak = maxOf(peak, (out.left + out.right).maxOf { abs(it) })
            }
        }
        assertTrue(peak < 0.99f, "peak $peak")
    }

    @Test fun filtersAreFinite() {
        for (f in set.filters) assertTrue((f.left + f.right).all { it.isFinite() })
    }
}
