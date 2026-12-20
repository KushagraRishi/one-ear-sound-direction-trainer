package otherside.core

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Double, val y: Double, val z: Double) {
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    infix fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
}

/** Where a sound is relative to the head, in the SOFA convention (azimuth 90 = left). */
data class HeadRelative(val azimuth: Double, val elevation: Double, val distance: Double)

/**
 * Head pose in a right-handed world with +Y up and -Z ahead (the usual XR stage frame).
 * [right], [up] and [forward] are unit vectors of the head.
 */
class HeadPose(val position: Vec3, val right: Vec3, val up: Vec3, val forward: Vec3) {

    fun relative(source: Vec3): HeadRelative {
        val v = source - position
        val xr = v dot right
        val yu = v dot up
        val zf = v dot forward
        val horiz = sqrt(xr * xr + zf * zf)
        val az = Angles.wrap360(Angles.toDeg(atan2(-xr, zf)))
        val el = Angles.toDeg(atan2(yu, horiz))
        return HeadRelative(az, el, sqrt(xr * xr + yu * yu + zf * zf))
    }

    companion object {
        /** Yaw turns left (counter-clockwise seen from above), pitch looks up. Degrees. */
        fun fromYawPitch(position: Vec3, yawDeg: Double, pitchDeg: Double = 0.0): HeadPose {
            val y = Angles.toRad(yawDeg); val p = Angles.toRad(pitchDeg)
            val forward = Vec3(-sin(y) * cos(p), sin(p), -cos(y) * cos(p))
            val right = Vec3(cos(y), 0.0, -sin(y))
            val up = Vec3(sin(y) * sin(p), cos(p), cos(y) * sin(p))
            return HeadPose(position, right, up, forward)
        }

        /** From a rotation quaternion (x, y, z, w), as XR runtimes report head pose. */
        fun fromQuaternion(position: Vec3, qx: Double, qy: Double, qz: Double, qw: Double): HeadPose {
            val n = sqrt(qx * qx + qy * qy + qz * qz + qw * qw)
            require(n > 1e-9) { "zero quaternion" }
            val x = qx / n; val y = qy / n; val z = qz / n; val w = qw / n
            fun rot(vx: Double, vy: Double, vz: Double): Vec3 {
                // v' = v + 2w(q x v) + 2 q x (q x v)
                val cx = y * vz - z * vy; val cy = z * vx - x * vz; val cz = x * vy - y * vx
                val ccx = y * cz - z * cy; val ccy = z * cx - x * cz; val ccz = x * cy - y * cx
                return Vec3(vx + 2 * (w * cx + ccx), vy + 2 * (w * cy + ccy), vz + 2 * (w * cz + ccz))
            }
            return HeadPose(position, rot(1.0, 0.0, 0.0), rot(0.0, 1.0, 0.0), rot(0.0, 0.0, -1.0))
        }
    }
}
