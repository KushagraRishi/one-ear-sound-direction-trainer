package otherside.core

/**
 * The headset app's trial picker: it spends more trials where the person is weak,
 * but never drops a direction and never repeats the same direction twice in a row.
 * Rules decide what is played; the language model only explains the map afterwards.
 */
class AdaptiveScheduler(
    val targets: List<Double> = PilotProtocol.targets,
    seed: Long = 1L,
    private val floorWeight: Double = 0.25,
    private val smoothing: Double = 0.3,
) {
    private val rng = Rng(seed)
    private val errorEma = DoubleArray(targets.size) { 90.0 }
    private val seen = IntArray(targets.size)
    private var last = -1

    init { require(targets.size >= 2) }

    fun weight(i: Int): Double = floorWeight + (errorEma[i] / 90.0).coerceIn(0.0, 1.0)

    fun weights(): DoubleArray = DoubleArray(targets.size) { weight(it) }

    fun next(): Int {
        val w = DoubleArray(targets.size) { if (it == last) 0.0 else weight(it) }
        val total = w.sum()
        var u = rng.nextDouble() * total
        for (i in w.indices) {
            u -= w[i]
            if (u < 0) { last = i; return i }
        }
        last = w.indices.last { w[it] > 0 }
        return last
    }

    fun record(index: Int, errorDeg: Double) {
        require(index in targets.indices)
        require(errorDeg in 0.0..180.0)
        errorEma[index] = if (seen[index] == 0) errorDeg else (1 - smoothing) * errorEma[index] + smoothing * errorDeg
        seen[index]++
    }

    fun timesSeen(index: Int) = seen[index]
}
