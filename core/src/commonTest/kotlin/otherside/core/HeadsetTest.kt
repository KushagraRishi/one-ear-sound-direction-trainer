package otherside.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HeadsetTest {
    private val origin = Vec3(0.0, 1.6, 0.0)

    @Test fun setupMutesOnlyWhenSimulating() {
        assertEquals(Ear.LEFT, HearingSetup(Ear.LEFT, simulate = true).mutedChannel)
        assertNull(HearingSetup(Ear.LEFT, simulate = false).mutedChannel)
    }

    @Test fun ringHasNoMidlineSpot() {
        for (i in 0 until Ring.SPOTS) {
            val a = Ring.azimuth(i)
            assertTrue(a % 180.0 != 0.0)
            assertTrue(Sides.of(a, Ear.LEFT) != Side.MIDLINE, "spot $i at $a")
        }
        assertEquals(15.0, Ring.azimuth(0)); assertEquals(345.0, Ring.azimuth(11))
        assertFailsWith<IllegalArgumentException> { Ring.azimuth(12) }
        assertFailsWith<IllegalArgumentException> { Ring.azimuth(-1) }
    }

    @Test fun nearestSpotRoundTrips() {
        for (i in 0 until Ring.SPOTS) {
            assertEquals(i, Ring.nearestSpot(Ring.azimuth(i)))
            assertEquals(i, Ring.nearestSpot(Ring.azimuth(i) + 14.0))
            assertEquals(i, Ring.nearestSpot(Ring.azimuth(i) - 14.0))
            assertEquals(i, Ring.nearestSpot(Ring.azimuth(i) + 360.0))
        }
        assertEquals(0, Ring.nearestSpot(0.0 + 1.0))
        assertEquals(11, Ring.nearestSpot(359.0))
    }

    @Test fun spotPositionsLieOnTheRing() {
        for (yaw in listOf(0.0, 37.0, 180.0, 300.0)) for (i in 0 until Ring.SPOTS) {
            val p = Ring.position(origin, yaw, i)
            val dx = p.x - origin.x; val dz = p.z - origin.z
            assertTrue(abs(kotlin.math.sqrt(dx * dx + dz * dz) - Ring.RADIUS_M) < 1e-9)
            assertEquals(origin.y, p.y)
        }
    }

    @Test fun headFacingTheRingFrontHearsEachSpotAtItsAzimuth() {
        for (yaw in listOf(0.0, 45.0, 170.0, 290.0)) {
            val head = HeadPose.fromYawPitch(origin, yaw)
            for (i in 0 until Ring.SPOTS) {
                val rel = head.relative(Ring.position(origin, yaw, i))
                assertTrue(Angles.azimuthError(rel.azimuth, Ring.azimuth(i)) < 1e-6, "yaw $yaw spot $i got ${rel.azimuth}")
                assertTrue(abs(rel.elevation) < 1e-6)
                assertTrue(abs(rel.distance - Ring.RADIUS_M) < 1e-9)
            }
        }
    }

    @Test fun turningTheHeadMovesTheSoundTheOtherWay() {
        val spot = Ring.position(origin, 0.0, 2) // 75 degrees left
        val turned = HeadPose.fromYawPitch(origin, 75.0).relative(spot)
        assertTrue(Angles.azimuthError(turned.azimuth, 0.0) < 1e-6, "facing it puts it ahead")
        val away = HeadPose.fromYawPitch(origin, -15.0).relative(spot)
        assertTrue(Angles.azimuthError(away.azimuth, 90.0) < 1e-6)
    }

    @Test fun yawMatchesFromYawPitch() {
        for (y in listOf(0.0, 10.0, 90.0, 179.0, 181.0, 270.0, 359.0)) {
            assertTrue(Angles.azimuthError(HeadPose.fromYawPitch(origin, y, 20.0).yawDeg(), y) < 1e-6, "yaw $y")
        }
    }

    @Test fun yawFromQuaternion() {
        // a 90 degree turn to the left is a rotation about +Y
        val s = kotlin.math.sin(Angles.toRad(45.0)); val c = kotlin.math.cos(Angles.toRad(45.0))
        assertTrue(Angles.azimuthError(HeadPose.fromQuaternion(origin, 0.0, s, 0.0, c).yawDeg(), 90.0) < 1e-6)
    }

    @Test fun headTurnTracksWidestSwing() {
        val h = HeadTurn()
        assertEquals(0.0, h.degrees)
        h.see(350.0); h.see(10.0); h.see(320.0); h.see(355.0)
        assertTrue(abs(h.degrees - 30.0) < 1e-9)
        h.reset(); h.see(100.0); h.see(160.0)
        assertTrue(abs(h.degrees - 60.0) < 1e-9)
    }

    private fun result(target: Double, answer: Double, deaf: Ear = Ear.LEFT, session: Int = 1, i: Int = 0) =
        HeadsetResult(session, i, SoundId.BELL, 0.0, target, answer, deaf, true, 900, 20.0, 2)

    @Test fun resultScoring() {
        val exact = result(75.0, 75.0)
        assertTrue(exact.exact && exact.sideCorrect && exact.onDeafSide)
        val near = result(75.0, 105.0)
        assertTrue(!near.exact && near.sideCorrect); assertEquals(30.0, near.error)
        val wrong = result(75.0, 285.0)
        assertFalse(wrong.sideCorrect)
        assertTrue(result(15.0, 165.0).frontBackConfusion)
        assertFalse(result(285.0, 285.0, deaf = Ear.LEFT).onDeafSide)
        assertTrue(result(285.0, 285.0, deaf = Ear.RIGHT).onDeafSide)
    }

    @Test fun feedbackSentences() {
        assertEquals("Spot on.", FeedbackText.of(result(75.0, 75.0)))
        assertEquals("Correct side. The sound was on your left.", FeedbackText.of(result(75.0, 105.0)))
        assertEquals("Correct side. The sound was behind you on your left.", FeedbackText.of(result(165.0, 15.0)))
        assertEquals("Wrong side: it was on your left, your deaf side.", FeedbackText.of(result(75.0, 285.0)))
        assertEquals("Wrong side: it was on your right, your hearing side.", FeedbackText.of(result(285.0, 75.0)))
        assertEquals("Wrong side: it was behind you on your left, your deaf side.", FeedbackText.of(result(165.0, 195.0)))
        assertEquals("Wrong side: it was ahead on your right, your hearing side.", FeedbackText.of(result(345.0, 15.0)))
        for (s in listOf(FeedbackText.of(result(75.0, 105.0)), FeedbackText.of(result(75.0, 285.0)))) {
            assertFalse(s.contains('\u2014') || s.contains('\u2013'), "no long dashes")
        }
    }

    private fun play(session: HeadsetSession, pick: (Trial) -> Int): List<HeadsetResult> {
        var now = 1000L
        var p = session.start(now)
        while (p !is Phase.Done) {
            val l = p as Phase.Listening
            now += 1500
            session.answer(pick(l.trial), now, 25.0, 2)
            now += 1000
            p = session.next(now)
        }
        return session.results
    }

    @Test fun whereWords() {
        assertEquals("ahead on your left", FeedbackText.where(15.0))
        assertEquals("ahead on your left", FeedbackText.where(45.0))
        assertEquals("on your left", FeedbackText.where(75.0))
        assertEquals("on your left", FeedbackText.where(105.0))
        assertEquals("behind you on your left", FeedbackText.where(135.0))
        assertEquals("behind you on your right", FeedbackText.where(225.0))
        assertEquals("on your right", FeedbackText.where(285.0))
        assertEquals("ahead on your right", FeedbackText.where(315.0))
    }

    @Test fun sessionRunsToDone() {
        val s = HeadsetSession(HearingSetup(Ear.RIGHT, true), number = 1, trials = 12)
        val rs = play(s) { Ring.nearestSpot(it.targetAzimuth) }
        assertEquals(12, rs.size)
        val done = s.phase as Phase.Done
        assertEquals(1.0, done.summary.sideAccuracy)
        assertEquals(0.0, done.summary.meanError)
        assertEquals((0 until 12).toList(), rs.map { it.index })
        assertTrue(rs.all { it.responseMs == 1500L && it.deafEar == Ear.RIGHT && it.simulated })
    }

    @Test fun sessionOrderIsEnforced() {
        val s = HeadsetSession(HearingSetup(Ear.LEFT, false), number = 1, trials = 2)
        assertFailsWith<IllegalStateException> { s.answer(0, 0, 0.0, 1) }
        assertFailsWith<IllegalStateException> { s.next(0) }
        s.start(0)
        assertFailsWith<IllegalStateException> { s.start(0) }
        assertFailsWith<IllegalStateException> { s.next(0) }
        s.answer(0, 10, 0.0, 1)
        assertFailsWith<IllegalStateException> { s.answer(0, 10, 0.0, 1) }
    }

    @Test fun sessionNeverRepeatsASpotTwiceInARowAndCoversTheRing() {
        val s = HeadsetSession(HearingSetup(Ear.LEFT, true), number = 3, trials = 72)
        val rs = play(s) { 0 }
        for (i in 1 until rs.size) assertTrue(rs[i].targetAzimuth != rs[i - 1].targetAzimuth)
        assertEquals(Ring.SPOTS, rs.map { it.targetAzimuth }.toSet().size)
    }

    @Test fun sessionSpendsMoreTrialsWhereThePersonIsWrong() {
        // the person always answers spot 0: far spots stay weak and come up more than spot 0 itself
        val s = HeadsetSession(HearingSetup(Ear.LEFT, true), number = 2, trials = 240)
        val rs = play(s) { 0 }
        val counts = rs.groupingBy { Ring.nearestSpot(it.targetAzimuth) }.eachCount()
        assertTrue((counts[6] ?: 0) > (counts[0] ?: 0), "counts $counts")
    }

    @Test fun sessionsAreRepeatable() {
        val a = play(HeadsetSession(HearingSetup(Ear.LEFT, true), 4, 20)) { 1 }
        val b = play(HeadsetSession(HearingSetup(Ear.LEFT, true), 4, 20)) { 1 }
        assertEquals(a, b)
        val c = play(HeadsetSession(HearingSetup(Ear.LEFT, true), 5, 20)) { 1 }
        assertTrue(a.map { it.targetAzimuth } != c.map { it.targetAzimuth })
    }

    @Test fun gainsStayWithinTheRove() {
        val rs = play(HeadsetSession(HearingSetup(Ear.LEFT, true), 1, 200)) { 0 }
        assertTrue(rs.all { abs(it.gainDb) <= PilotProtocol.GAIN_LIMIT_DB })
        assertTrue(rs.map { it.gainDb }.toSet().size > 50)
        assertEquals(SoundId.entries.toSet(), rs.map { it.sound }.toSet())
    }

    @Test fun earlierResultsWarmThePickerUp() {
        val earlier = (0 until 60).map { result(Ring.azimuth(6), Ring.azimuth(0), i = it) } +
            (0 until 60).map { result(Ring.azimuth(0), Ring.azimuth(0), i = it) }
        val warm = play(HeadsetSession(HearingSetup(Ear.LEFT, true), 2, 24, earlier)) { Ring.nearestSpot(it.targetAzimuth) }
        val cold = play(HeadsetSession(HearingSetup(Ear.LEFT, true), 2, 24)) { Ring.nearestSpot(it.targetAzimuth) }
        val w6 = warm.count { Ring.nearestSpot(it.targetAzimuth) == 6 }
        val c6 = cold.count { Ring.nearestSpot(it.targetAzimuth) == 6 }
        assertTrue(w6 > c6, "warm $w6 cold $c6")
    }

    @Test fun progressBySessionAndSpot() {
        val rs = listOf(
            result(75.0, 75.0, session = 1), result(75.0, 285.0, session = 1),
            result(285.0, 285.0, session = 2), result(75.0, 105.0, session = 2), result(105.0, 105.0, session = 2),
        )
        val pts = Progress.bySession(rs)
        assertEquals(listOf(1, 2), pts.map { it.session })
        assertEquals(0.5, pts[0].sideAccuracy); assertEquals(1.0, pts[1].sideAccuracy)
        assertEquals(0.5, pts[0].deafSide)
        val spots = Progress.bySpot(rs)
        assertEquals(2.0 / 3.0, spots[2]); assertEquals(1.0, spots[9]); assertTrue(spots[0].isNaN())
        assertEquals(3, Progress.nextSession(rs)); assertEquals(1, Progress.nextSession(emptyList()))
        assertTrue(Progress.sideAccuracy(emptyList()).isNaN())
    }

    @Test fun summaryOfNothing() {
        val s = Scoring.summariseHeadset(emptyList())
        assertEquals(0, s.trials); assertTrue(s.sideAccuracy.isNaN())
    }

    @Test fun csvRoundTrips() {
        val rs = play(HeadsetSession(HearingSetup(Ear.RIGHT, false), 7, 15)) { (it.index * 5) % 12 }
        val back = HeadsetCsv.read(HeadsetCsv.write(rs))
        assertEquals(rs.size, back.size)
        for ((a, b) in rs.zip(back)) {
            assertEquals(a.copy(gainDb = 0.0), b.copy(gainDb = 0.0))
            assertTrue(abs(a.gainDb - b.gainDb) <= 0.005)
        }
    }

    @Test fun csvSkipsBadLines() {
        val good = HeadsetCsv.line(result(75.0, 105.0))
        val text = HeadsetCsv.HEADER + "\n" + good + "\nnot,a,line\n\n" + good.replace("BELL", "TRUMPET") + "\n" + good + "\n"
        assertEquals(2, HeadsetCsv.read(text).size)
        assertEquals(13, HeadsetCsv.HEADER.split(',').size)
    }

    // ---------- the head-tracked voice ----------

    private val filters = Fixtures.ring()

    private fun energy(x: FloatArray) = x.sumOf { (it * it).toDouble() }

    @Test fun voiceIsSilentWhenIdle() {
        val v = HeadTrackedVoice(filters, null, 128)
        assertFalse(v.playing)
        val b = v.nextBlock(HeadPose.fromYawPitch(origin, 0.0))
        assertEquals(0.0, energy(b.left) + energy(b.right))
        assertEquals(128, b.left.size)
    }

    @Test fun voiceRepeatsAndStops() {
        val rate = filters.sampleRate.toInt()
        val v = HeadTrackedVoice(filters, null, 100)
        val snd = FloatArray(rate / 10) { 0.5f }
        v.play(snd, Ring.position(origin, 0.0, 2), 0.0, periodMs = 200, maxPlays = 3)
        val head = HeadPose.fromYawPitch(origin, 0.0)
        var blocks = 0
        while (v.playing) { v.nextBlock(head); blocks++; assertTrue(blocks < 10_000) }
        assertEquals(3, v.plays)
        assertEquals((3 * rate / 5 + 99) / 100, blocks)
        val after = v.nextBlock(head)
        assertEquals(0.0, energy(after.left) + energy(after.right))
    }

    @Test fun voiceCountsPlaysAsTheyStart() {
        val rate = filters.sampleRate.toInt()
        val v = HeadTrackedVoice(filters, null, 50)
        v.play(FloatArray(rate / 20) { 0.1f }, Ring.position(origin, 0.0, 0), 0.0, periodMs = 100, maxPlays = 5)
        val head = HeadPose.fromYawPitch(origin, 0.0)
        v.nextBlock(head)
        assertEquals(1, v.plays)
        repeat(rate / 10 / 50) { v.nextBlock(head) }
        assertEquals(2, v.plays)
        v.stop()
        assertFalse(v.playing)
    }

    @Test fun voiceRejectsAPeriodShorterThanTheSound() {
        val v = HeadTrackedVoice(filters, null)
        assertFailsWith<IllegalArgumentException> { v.play(FloatArray(filters.sampleRate.toInt()), origin, 0.0, periodMs = 500) }
    }

    @Test fun voiceMutesTheChosenChannel() {
        val rate = filters.sampleRate.toInt()
        val v = HeadTrackedVoice(filters, Ear.LEFT, 256)
        v.play(FloatArray(rate / 10) { if (it % 7 == 0) 0.5f else -0.1f }, Ring.position(origin, 0.0, 9), 0.0, 300, 1)
        var l = 0.0; var r = 0.0
        val head = HeadPose.fromYawPitch(origin, 0.0)
        while (v.playing) { val b = v.nextBlock(head); l += energy(b.left); r += energy(b.right) }
        assertEquals(0.0, l); assertTrue(r > 0)
        v.muted = null
        assertNull(v.muted)
    }

    @Test fun voiceAimsFromTheLatestHeadPose() {
        val v = HeadTrackedVoice(filters, null, 64)
        val src = Ring.position(origin, 0.0, 2)
        v.play(FloatArray(filters.sampleRate.toInt() / 10) { 0.2f }, src, 0.0, 200, 2)
        v.nextBlock(HeadPose.fromYawPitch(origin, 0.0))
        assertTrue(Angles.azimuthError(v.lastRendered!!.azimuth, 75.0) < 1e-6)
        v.nextBlock(HeadPose.fromYawPitch(origin, 75.0))
        assertTrue(Angles.azimuthError(v.lastRendered!!.azimuth, 0.0) < 1e-6)
    }

    @Test fun voiceGainScalesOutput() {
        fun total(db: Double): Double {
            val v = HeadTrackedVoice(filters, null, 128)
            v.play(FloatArray(filters.sampleRate.toInt() / 10) { if (it % 5 == 0) 0.3f else 0f }, Ring.position(origin, 0.0, 3), db, 200, 1)
            var e = 0.0
            val head = HeadPose.fromYawPitch(origin, 0.0)
            while (v.playing) { val b = v.nextBlock(head); e += energy(b.left) + energy(b.right) }
            return e
        }
        val ratio = total(6.0) / total(0.0)
        assertTrue(abs(ratio - dbToGain(12.0)) / dbToGain(12.0) < 1e-3, "ratio $ratio")
    }
}
