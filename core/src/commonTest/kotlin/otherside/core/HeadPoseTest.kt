package otherside.core

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HeadPoseTest {
    private val origin = Vec3(0.0, 1.6, 0.0)
    private val straight = HeadPose.fromYawPitch(origin, 0.0)

    private fun near(expected: Double, actual: Double) = assertEquals(0.0, Angles.azimuthError(expected, actual), 1e-6)

    @Test fun cardinalDirections() {
        near(0.0, straight.relative(Vec3(0.0, 1.6, -2.0)).azimuth)
        near(90.0, straight.relative(Vec3(-2.0, 1.6, 0.0)).azimuth)
        near(270.0, straight.relative(Vec3(2.0, 1.6, 0.0)).azimuth)
        near(180.0, straight.relative(Vec3(0.0, 1.6, 2.0)).azimuth)
    }

    @Test fun elevationAndDistance() {
        val r = straight.relative(Vec3(0.0, 2.6, -1.0))
        assertEquals(45.0, r.elevation, 1e-9); assertEquals(sqrt(2.0), r.distance, 1e-9)
    }

    @Test fun turningTheHeadMovesTheSound() {
        val src = Vec3(0.0, 1.6, -2.0)
        for (yaw in -180..180 step 15) {
            val rel = HeadPose.fromYawPitch(origin, yaw.toDouble()).relative(src)
            near(Angles.wrap360(-yaw.toDouble()), rel.azimuth)
        }
    }

    @Test fun lookingUpLowersTheSound() {
        val rel = HeadPose.fromYawPitch(origin, 0.0, 30.0).relative(Vec3(0.0, 1.6, -2.0))
        assertEquals(-30.0, rel.elevation, 1e-9)
    }

    @Test fun quaternionMatchesYawPitch() {
        val src = Vec3(1.3, 2.0, -0.7)
        for (yaw in listOf(-120.0, -45.0, 0.0, 30.0, 170.0)) {
            val h = Angles.toRad(yaw) / 2
            val q = HeadPose.fromQuaternion(origin, 0.0, sin(h), 0.0, cos(h))
            val e = HeadPose.fromYawPitch(origin, yaw)
            val a = q.relative(src); val b = e.relative(src)
            near(b.azimuth, a.azimuth); assertEquals(b.elevation, a.elevation, 1e-9)
        }
    }

    @Test fun quaternionIsNormalised() {
        val a = HeadPose.fromQuaternion(origin, 0.0, 2.0, 0.0, 2.0).relative(Vec3(0.0, 1.6, -1.0))
        near(270.0, a.azimuth) // yaw 90 left: a sound ahead of the room is now on the right
        assertFailsWith<IllegalArgumentException> { HeadPose.fromQuaternion(origin, 0.0, 0.0, 0.0, 0.0) }
    }

    @Test fun headAxesAreOrthonormal() {
        for (yaw in -180..180 step 40) for (pitch in -60..60 step 30) {
            val p = HeadPose.fromYawPitch(origin, yaw.toDouble(), pitch.toDouble())
            for (v in listOf(p.right, p.up, p.forward)) assertEquals(1.0, v dot v, 1e-9)
            assertEquals(0.0, p.right dot p.up, 1e-9); assertEquals(0.0, p.right dot p.forward, 1e-9); assertEquals(0.0, p.up dot p.forward, 1e-9)
        }
    }
}
