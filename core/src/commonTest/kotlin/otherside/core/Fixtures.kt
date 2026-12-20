package otherside.core

/** A small synthetic filter set: 24 ear-level directions, the near ear louder than the far ear. */
object Fixtures {
    fun ring(taps: Int = 16): EarFilterSet {
        val list = (0 until 24).map { i ->
            val az = i * 15.0
            val leftGain = 0.5f + 0.4f * kotlin.math.sin(Angles.toRad(az)).toFloat()
            val left = FloatArray(taps) { if (it == 0) leftGain else 0.01f * it / taps }
            val right = FloatArray(taps) { if (it == 1) 0.9f - leftGain + 0.1f else 0f }
            EarFilter(az, 0.0, left, right)
        } + EarFilter(0.0, 80.0, FloatArray(taps) { if (it == 0) 0.2f else 0f }, FloatArray(taps) { if (it == 0) 0.2f else 0f })
        return EarFilterSet(44100.0, taps, "test", list)
    }

    fun toBinary(set: EarFilterSet): ByteArray {
        val out = ArrayList<Byte>()
        fun int(v: Int) { for (s in 0 until 4) out += ((v ushr (8 * s)) and 0xff).toByte() }
        fun float(v: Float) = int(v.toRawBits())
        out.addAll("AVEAR".encodeToByteArray().toList())
        int(1); int(set.filters.size); int(set.taps); float(set.sampleRate.toFloat())
        val note = set.notice.encodeToByteArray(); int(note.size); out.addAll(note.toList())
        for (f in set.filters) {
            float(f.azimuth.toFloat()); float(f.elevation.toFloat())
            f.left.forEach { float(it) }; f.right.forEach { float(it) }
        }
        return out.toByteArray()
    }
}
