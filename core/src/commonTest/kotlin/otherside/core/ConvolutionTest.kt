package otherside.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConvolutionTest {
    private fun rand(n: Int, seed: Long) = Rng(seed).let { r -> FloatArray(n) { r.nextGaussian().toFloat() } }

    @Test fun smallKnownCase() {
        val y = Convolution.direct(floatArrayOf(1f, 2f, 3f), floatArrayOf(0f, 1f, 0.5f))
        assertContentEquals(floatArrayOf(0f, 1f, 2.5f, 4f, 1.5f), y)
    }

    @Test fun impulseIsIdentity() {
        val x = rand(300, 1)
        val y = Convolution.overlapAdd(x, floatArrayOf(1f))
        for (i in x.indices) assertEquals(x[i], y[i], 1e-5f)
    }

    @Test fun overlapAddMatchesDirect() {
        var seed = 10L
        for (xn in listOf(1, 17, 255, 256, 1000, 4410)) for (hn in listOf(1, 3, 64, 256)) for (block in listOf(64, 256, 1024)) {
            val x = rand(xn, seed++); val h = rand(hn, seed++)
            val a = Convolution.direct(x, h); val b = Convolution.overlapAdd(x, h, block)
            assertEquals(a.size, b.size)
            val scale = a.maxOf { abs(it) } + 1e-6f
            for (i in a.indices) assertTrue(abs(a[i] - b[i]) <= 1e-4f * scale, "x=$xn h=$hn block=$block i=$i")
        }
    }

    @Test fun commutative() {
        val x = rand(40, 3); val h = rand(9, 4)
        val a = Convolution.direct(x, h); val b = Convolution.direct(h, x)
        for (i in a.indices) assertEquals(a[i], b[i], 1e-4f)
    }

    @Test fun emptyInputs() {
        assertEquals(0, Convolution.direct(FloatArray(0), floatArrayOf(1f)).size)
        assertEquals(0, Convolution.overlapAdd(floatArrayOf(1f), FloatArray(0)).size)
    }
}
