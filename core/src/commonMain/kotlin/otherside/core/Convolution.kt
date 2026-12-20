package otherside.core

/** Linear convolution, two ways: a plain reference and a fast FFT overlap-add. Output length = x + h - 1. */
object Convolution {
    fun direct(x: FloatArray, h: FloatArray): FloatArray {
        if (x.isEmpty() || h.isEmpty()) return FloatArray(0)
        val y = DoubleArray(x.size + h.size - 1)
        for (i in x.indices) {
            val xi = x[i].toDouble()
            if (xi == 0.0) continue
            for (k in h.indices) y[i + k] += xi * h[k]
        }
        return FloatArray(y.size) { y[it].toFloat() }
    }

    /** FFT overlap-add with blocks of [block] samples. Matches [direct] to float rounding. */
    fun overlapAdd(x: FloatArray, h: FloatArray, block: Int = 1024): FloatArray {
        if (x.isEmpty() || h.isEmpty()) return FloatArray(0)
        val n = Fft.nextPowerOfTwo(block + h.size - 1)
        val hr = DoubleArray(n); val hi = DoubleArray(n)
        for (k in h.indices) hr[k] = h[k].toDouble()
        Fft.transform(hr, hi)
        val y = DoubleArray(x.size + h.size - 1)
        var start = 0
        val re = DoubleArray(n); val im = DoubleArray(n)
        while (start < x.size) {
            val len = minOf(block, x.size - start)
            re.fill(0.0); im.fill(0.0)
            for (i in 0 until len) re[i] = x[start + i].toDouble()
            Fft.transform(re, im)
            for (i in 0 until n) {
                val r = re[i] * hr[i] - im[i] * hi[i]
                val m = re[i] * hi[i] + im[i] * hr[i]
                re[i] = r; im[i] = m
            }
            Fft.transform(re, im, inverse = true)
            val outLen = minOf(len + h.size - 1, y.size - start)
            for (i in 0 until outLen) y[start + i] += re[i]
            start += block
        }
        return FloatArray(y.size) { y[it].toFloat() }
    }
}
