package otherside.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

/**
 * Directions follow the SOFA convention used by the CIPIC data:
 * azimuth 0 is straight ahead, 90 is the listener's left, 180 behind, 270 the right.
 * Elevation 0 is ear level, positive is up. All angles in degrees.
 */
object Angles {
    fun wrap360(deg: Double): Double {
        val r = deg % 360.0
        return if (r < 0) r + 360.0 else r
    }

    /** Smallest absolute difference between two azimuths, 0..180. */
    fun azimuthError(a: Double, b: Double): Double {
        val d = abs(wrap360(a) - wrap360(b))
        return if (d > 180.0) 360.0 - d else d
    }

    fun toRad(deg: Double) = deg * PI / 180.0
    fun toDeg(rad: Double) = rad * 180.0 / PI

    /** Great-circle angle between two directions, 0..180. */
    fun angleBetween(az1: Double, el1: Double, az2: Double, el2: Double): Double {
        val a1 = toRad(az1); val e1 = toRad(el1); val a2 = toRad(az2); val e2 = toRad(el2)
        val c = sin(e1) * sin(e2) + cos(e1) * cos(e2) * cos(a1 - a2)
        return toDeg(acos(c.coerceIn(-1.0, 1.0)))
    }

    /** True when the direction is in the front half (more than [margin] degrees from the lateral line). */
    fun isFront(az: Double, margin: Double = 10.0): Boolean = cos(toRad(az)) > sin(toRad(margin))
    fun isBack(az: Double, margin: Double = 10.0): Boolean = cos(toRad(az)) < -sin(toRad(margin))

    /** A front-back confusion: target clearly in front and answer clearly behind, or the reverse. */
    fun isFrontBackConfusion(target: Double, answer: Double): Boolean =
        (isFront(target) && isBack(answer)) || (isBack(target) && isFront(answer))
}
