package otherside.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SoundsTest {
    private fun peakHz(x: FloatArray): Double {
        val n = 8192; val re = DoubleArray(n); val im = DoubleArray(n)
        for (i in 0 until minOf(n, x.size)) re[i] = x[i].toDouble()
        Fft.transform(re, im)
        var best = 1; var bm = 0.0
        for (k in 1 until n / 2) { val m = re[k] * re[k] + im[k] * im[k]; if (m > bm) { bm = m; best = k } }
        return best * 44100.0 / n
    }

    @Test fun lengthAndLevel() {
        for (id in SoundId.entries) {
            val x = SoundBank.make(id)
            assertEquals(SoundBank.length, x.size)
            assertEquals(SoundBank.TARGET_RMS_DB, SoundBank.rmsDb(x), 0.05)
            assertTrue(x.all { abs(it) < 1f }, "$id clips")
        }
    }

    @Test fun deterministic() {
        for (id in SoundId.entries) assertContentEquals(SoundBank.make(id), SoundBank.make(id))
    }

    @Test fun rampsStartAndEndQuiet() {
        for (id in SoundId.entries) {
            val x = SoundBank.make(id)
            assertTrue(abs(x[0]) < 1e-6f); assertTrue(abs(x.last()) < 1e-3f)
        }
    }

    @Test fun bellIsHighKnockIsLow() {
        assertTrue(peakHz(SoundBank.make(SoundId.BELL)) in 2300.0..2500.0)
        assertTrue(peakHz(SoundBank.make(SoundId.KNOCK)) < 700.0)
    }

    @Test fun otherSampleRates() {
        assertEquals(14400, SoundBank.make(SoundId.BELL, 48000).size)
    }
}
