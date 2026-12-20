package otherside.core

/** Which ear the simulated (or real) one-sided loss silences. */
enum class Ear(val index: Int) {
    LEFT(0), RIGHT(1);

    val other: Ear get() = if (this == LEFT) RIGHT else LEFT
}

/** Where a direction lies for a person who cannot hear with [muted]. */
enum class Side { DEAF, HEARING, MIDLINE }

object Sides {
    private const val EPS = 1e-6

    fun of(azimuth: Double, muted: Ear): Side {
        val a = Angles.wrap360(azimuth)
        if (a < EPS || kotlin.math.abs(a - 180.0) < EPS || a > 360.0 - EPS) return Side.MIDLINE
        val left = a < 180.0
        return if (left == (muted == Ear.LEFT)) Side.DEAF else Side.HEARING
    }

    /** Side judged right: the target is off the midline and the answer is on the same side. */
    fun correct(target: Double, answer: Double, muted: Ear): Boolean? {
        val t = of(target, muted)
        if (t == Side.MIDLINE) return null
        return of(answer, muted) == t
    }
}
