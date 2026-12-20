package otherside.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnglesTest {
    @Test fun wrapKeepsRange() {
        for (d in -1080..1080 step 7) {
            val w = Angles.wrap360(d.toDouble())
            assertTrue(w >= 0.0 && w < 360.0, "wrap($d) = $w")
            assertEquals(0.0, ((w - d) % 360.0 + 360.0) % 360.0, 1e-9)
        }
    }

    @Test fun errorIsSymmetricAndBounded() {
        for (a in 0 until 360 step 13) for (b in 0 until 360 step 17) {
            val e = Angles.azimuthError(a.toDouble(), b.toDouble())
            assertTrue(e in 0.0..180.0)
            assertEquals(e, Angles.azimuthError(b.toDouble(), a.toDouble()), 1e-12)
        }
    }

    @Test fun errorWrapsAroundZero() {
        assertEquals(20.0, Angles.azimuthError(350.0, 10.0), 1e-9)
        assertEquals(180.0, Angles.azimuthError(90.0, 270.0), 1e-9)
        assertEquals(0.0, Angles.azimuthError(-30.0, 330.0), 1e-9)
    }

    @Test fun greatCircleOnTheEquatorEqualsAzimuthError() {
        for (a in 0 until 360 step 15) for (b in 0 until 360 step 25)
            assertEquals(Angles.azimuthError(a.toDouble(), b.toDouble()), Angles.angleBetween(a.toDouble(), 0.0, b.toDouble(), 0.0), 1e-6)
    }

    @Test fun greatCircleToThePole() {
        for (a in 0 until 360 step 30) assertEquals(90.0, Angles.angleBetween(a.toDouble(), 0.0, 0.0, 90.0), 1e-6)
        assertEquals(0.0, Angles.angleBetween(10.0, 90.0, 200.0, 90.0), 1e-4)
    }

    @Test fun frontAndBack() {
        assertTrue(Angles.isFront(0.0)); assertTrue(Angles.isFront(60.0)); assertTrue(Angles.isFront(330.0))
        assertTrue(Angles.isBack(180.0)); assertTrue(Angles.isBack(120.0)); assertTrue(Angles.isBack(240.0))
        assertFalse(Angles.isFront(90.0)); assertFalse(Angles.isBack(90.0))
        assertFalse(Angles.isFront(85.0)); assertFalse(Angles.isBack(275.0))
    }

    @Test fun frontBackConfusion() {
        assertTrue(Angles.isFrontBackConfusion(30.0, 150.0))
        assertTrue(Angles.isFrontBackConfusion(200.0, 340.0))
        assertFalse(Angles.isFrontBackConfusion(30.0, 60.0))
        assertFalse(Angles.isFrontBackConfusion(90.0, 180.0)) // lateral target is neither
    }

    @Test fun radiansRoundTrip() {
        for (d in -360..360 step 9) assertTrue(abs(Angles.toDeg(Angles.toRad(d.toDouble())) - d) < 1e-9)
    }
}
