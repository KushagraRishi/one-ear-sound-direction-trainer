package otherside.core

/** One measured (here: averaged) direction with a filter for each ear. */
class EarFilter(val azimuth: Double, val elevation: Double, val left: FloatArray, val right: FloatArray) {
    fun forEar(ear: Ear): FloatArray = if (ear == Ear.LEFT) left else right
}

/** A set of ear filters on a sphere of directions, with nearest-direction lookup. */
class EarFilterSet(val sampleRate: Double, val taps: Int, val notice: String, val filters: List<EarFilter>) {
    init {
        require(filters.isNotEmpty()) { "empty filter set" }
        require(filters.all { it.left.size == taps && it.right.size == taps }) { "filter length mismatch" }
    }

    fun nearest(azimuth: Double, elevation: Double = 0.0): EarFilter {
        var best = filters[0]
        var bestAngle = Double.MAX_VALUE
        for (f in filters) {
            val a = Angles.angleBetween(azimuth, elevation, f.azimuth, f.elevation)
            if (a < bestAngle) { bestAngle = a; best = f }
        }
        return best
    }

    companion object {
        private val MAGIC = "AVEAR".encodeToByteArray()

        /** Parses assets/average-ear-full.bin (format written by analysis/build_average_ear.py). */
        fun fromBinary(bytes: ByteArray): EarFilterSet {
            val r = LittleEndianReader(bytes)
            val magic = r.bytes(5)
            require(magic.contentEquals(MAGIC)) { "not an average-ear file" }
            val version = r.int()
            require(version == 1) { "unsupported version $version" }
            val count = r.int()
            val taps = r.int()
            val rate = r.float().toDouble()
            val notice = r.bytes(r.int()).decodeToString()
            require(count in 1..100_000 && taps in 1..65_536) { "bad header" }
            val list = ArrayList<EarFilter>(count)
            repeat(count) {
                val az = r.float().toDouble()
                val el = r.float().toDouble()
                val left = FloatArray(taps) { r.float() }
                val right = FloatArray(taps) { r.float() }
                list += EarFilter(az, el, left, right)
            }
            require(r.remaining() == 0) { "trailing bytes: ${r.remaining()}" }
            return EarFilterSet(rate, taps, notice, list)
        }
    }
}

internal class LittleEndianReader(private val b: ByteArray) {
    private var p = 0
    fun remaining() = b.size - p
    fun bytes(n: Int): ByteArray {
        require(n >= 0 && p + n <= b.size) { "file too short" }
        val out = b.copyOfRange(p, p + n); p += n; return out
    }
    fun int(): Int {
        require(p + 4 <= b.size) { "file too short" }
        val v = (b[p].toInt() and 0xff) or ((b[p + 1].toInt() and 0xff) shl 8) or
            ((b[p + 2].toInt() and 0xff) shl 16) or ((b[p + 3].toInt() and 0xff) shl 24)
        p += 4
        return v
    }
    fun float(): Float = Float.fromBits(int())
}
