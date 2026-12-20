package otherside.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FftTest {
    private fun dft(re: DoubleArray, im: DoubleArray): Pair<DoubleArray, DoubleArray> {
        val n = re.size; val or = DoubleArray(n); val oi = DoubleArray(n)
        for (k in 0 until n) for (t in 0 until n) {
            val a = -2 * PI * k * t / n
            or[k] += re[t] * cos(a) - im[t] * sin(a); oi[k] += re[t] * sin(a) + im[t] * cos(a)
        }
        return or to oi
    }

    @Test fun matchesNaiveDft() {
        val r = Rng(5)
        for (n in listOf(1, 2, 4, 8, 16, 64, 256)) {
            val re = DoubleArray(n) { r.nextGaussian() }; val im = DoubleArray(n) { r.nextGaussian() }
            val (er, ei) = dft(re, im)
            Fft.transform(re, im)
            for (k in 0 until n) { assertEquals(er[k], re[k], 1e-8); assertEquals(ei[k], im[k], 1e-8) }
        }
    }

    @Test fun inverseRoundTrip() {
        val r = Rng(6)
        for (n in listOf(2, 32, 1024, 4096)) {
            val re = DoubleArray(n) { r.nextGaussian() }; val im = DoubleArray(n) { r.nextGaussian() }
            val a = re.copyOf(); val b = im.copyOf()
            Fft.transform(re, im); Fft.transform(re, im, inverse = true)
            for (i in 0 until n) { assertEquals(a[i], re[i], 1e-9); assertEquals(b[i], im[i], 1e-9) }
        }
    }

    @Test fun parseval() {
        val r = Rng(8); val n = 512
        val re = DoubleArray(n) { r.nextGaussian() }; val im = DoubleArray(n)
        val e1 = re.sumOf { it * it }
        Fft.transform(re, im)
        val e2 = (0 until n).sumOf { re[it] * re[it] + im[it] * im[it] } / n
        assertTrue(abs(e1 - e2) < 1e-8 * e1)
    }

    @Test fun pureToneLandsInOneBin() {
        val n = 128; val re = DoubleArray(n) { cos(2 * PI * 5 * it / n) }; val im = DoubleArray(n)
        Fft.transform(re, im)
        for (k in 0 until n) {
            val mag = kotlin.math.sqrt(re[k] * re[k] + im[k] * im[k])
            if (k == 5 || k == n - 5) assertEquals(n / 2.0, mag, 1e-9) else assertTrue(mag < 1e-9)
        }
    }

    @Test fun powersOfTwo() {
        assertEquals(1, Fft.nextPowerOfTwo(1)); assertEquals(8, Fft.nextPowerOfTwo(5)); assertEquals(1024, Fft.nextPowerOfTwo(1024))
        assertTrue(Fft.isPowerOfTwo(64)); assertTrue(!Fft.isPowerOfTwo(48)); assertTrue(!Fft.isPowerOfTwo(0))
    }

    @Test fun rejectsBadSizes() {
        assertFailsWith<IllegalArgumentException> { Fft.transform(DoubleArray(6), DoubleArray(6)) }
        assertFailsWith<IllegalArgumentException> { Fft.transform(DoubleArray(8), DoubleArray(4)) }
    }
}
