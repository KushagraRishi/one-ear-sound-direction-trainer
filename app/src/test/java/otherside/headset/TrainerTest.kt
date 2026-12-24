package otherside.headset

import otherside.core.Ear
import otherside.core.HeadsetCsv
import otherside.core.HearingSetup
import otherside.core.Phase
import otherside.core.Ring
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TrainerTest {
    private val dir: File = Files.createTempDirectory("otherside").toFile()
    private val file = File(dir, "results.csv")

    private class MapKv : KeyValue {
        val map = HashMap<String, String>()
        override fun get(key: String) = map[key]
        override fun set(key: String, value: String) { map[key] = value }
    }

    @AfterTest fun cleanUp() { dir.deleteRecursively() }

    private fun trainer(kv: MapKv = MapKv()) = Trainer(ResultStore(file), SetupStore(kv))

    /** Answers every sound; [right] decides whether the answer is the true spot. */
    private fun runSession(t: Trainer, trials: Int, right: (Int) -> Boolean = { true }, stopAfter: Int = Int.MAX_VALUE) {
        var now = 0L
        t.begin(now, trials)
        var n = 0
        while (true) {
            val ui = t.ring.value ?: break
            val p = ui.phase
            if (p is Phase.Done) break
            if (n == stopAfter) { t.end(); break }
            val l = p as Phase.Listening
            val spot = Ring.nearestSpot(l.trial.targetAzimuth)
            now += 1200
            t.answer(if (right(n)) spot else (spot + 6) % 12, now, 30.0, 2)
            n++
            now += 1800
            t.next(now)
        }
    }

    @Test fun setupIsRememberedAcrossRestarts() {
        val kv = MapKv()
        assertNull(trainer(kv).setup.value)
        trainer(kv).choose(HearingSetup(Ear.RIGHT, simulate = false))
        assertEquals(HearingSetup(Ear.RIGHT, false), trainer(kv).setup.value)
        trainer(kv).choose(HearingSetup(Ear.LEFT, simulate = true))
        assertEquals(HearingSetup(Ear.LEFT, true), trainer(kv).setup.value)
    }

    @Test fun aBadSavedSetupIsIgnored() {
        val kv = MapKv().apply { map["deaf_ear"] = "MIDDLE" }
        assertNull(trainer(kv).setup.value)
    }

    @Test fun aFullSessionIsSavedOnce() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        runSession(t, 6)
        assertTrue(t.ring.value!!.phase is Phase.Done)
        assertEquals(6, t.results.value.size)
        t.end()
        assertEquals(6, ResultStore(file).load().size, "end after done must not save twice")
        assertNull(t.ring.value)
    }

    @Test fun leavingEarlyKeepsWhatWasAnswered() {
        val t = trainer()
        t.choose(HearingSetup(Ear.RIGHT, true))
        runSession(t, 10, stopAfter = 4)
        assertEquals(4, ResultStore(file).load().size)
        assertEquals(4, t.results.value.size)
    }

    @Test fun sessionsAreNumberedAndHistorySurvivesARestart() {
        val kv = MapKv()
        val t = trainer(kv)
        t.choose(HearingSetup(Ear.LEFT, true))
        runSession(t, 3); runSession(t, 3)
        val again = trainer(kv)
        assertEquals(listOf(1, 1, 1, 2, 2, 2), again.results.value.map { it.session })
        runSession(again, 2)
        assertEquals(3, again.results.value.last().session)
    }

    @Test fun feedbackLightsTheRightSpots() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        t.begin(0, 4)
        val l = t.ring.value!!.phase as Phase.Listening
        assertEquals(Trainer.FIRST, t.ring.value!!.message)
        assertNull(t.ring.value!!.target)
        val spot = Ring.nearestSpot(l.trial.targetAzimuth)
        t.answer((spot + 6) % 12, 1000, 10.0, 1)
        val ui = t.ring.value!!
        assertEquals(spot, ui.target); assertEquals((spot + 6) % 12, ui.chosen)
        assertTrue(ui.message.startsWith("Wrong side"))
        assertEquals(1, ui.answered)
    }

    @Test fun answersOutsideListeningAreIgnored() {
        val t = trainer()
        assertNull(t.answer(0, 0, 0.0, 1))
        assertNull(t.next(0))
        t.choose(HearingSetup(Ear.LEFT, true))
        t.begin(0, 2)
        assertNotNull(t.answer(0, 10, 0.0, 1))
        assertNull(t.answer(0, 20, 0.0, 1))
    }

    @Test fun beginWithoutSetupDefaultsToLeftSimulated() {
        val t = trainer()
        t.begin(0, 1)
        assertEquals(HearingSetup(Ear.LEFT, true), t.setup.value)
    }

    @Test fun doneTextReportsBothSides() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        runSession(t, 12, right = { it % 2 == 0 })
        val msg = t.ring.value!!.message
        assertTrue(msg.startsWith("Correct side 50% of the time."), msg)
        assertTrue(msg.contains("deaf side") && msg.contains("hearing side"))
        assertFalse(msg.contains('\u2014') || msg.contains('\u2013'))
    }

    @Test fun clearHistoryDeletesTheFile() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        runSession(t, 2)
        assertTrue(file.exists())
        t.clearHistory()
        assertFalse(file.exists()); assertTrue(t.results.value.isEmpty())
    }

    @Test fun csvExportHasTheHeader() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        runSession(t, 2)
        val lines = t.csv().trim().lines()
        assertEquals(HeadsetCsv.HEADER, lines[0]); assertEquals(3, lines.size)
    }

    @Test fun storeSurvivesABadLine() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        runSession(t, 3)
        file.appendText("garbage,line\n")
        assertEquals(3, ResultStore(file).load().size)
        ResultStore(file).append(emptyList())
        assertFalse(File(dir, "results.csv.tmp").exists())
    }

    @Test fun everyAnswerIsOnDiskAtOnce() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        t.begin(0, 5)
        t.answer(3, 100, 0.0, 1)
        assertEquals(1, ResultStore(file).load().size, "the app can be killed right after an answer")
        t.next(200); t.answer(4, 300, 0.0, 1)
        assertEquals(2, ResultStore(file).load().size)
        t.end()
        assertEquals(2, ResultStore(file).load().size, "leaving must not save twice")
    }

    @Test fun startEndsTheSessionLeftOpenAndUsesTheNewEar() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        t.requestStart(); t.begin(0, 5)
        t.answer(3, 100, 0.0, 1)
        t.choose(HearingSetup(Ear.RIGHT, true))
        t.requestStart()
        assertNull(t.ring.value)
        assertEquals(2, t.starts.value)
        t.begin(500, 5)
        assertEquals(0, t.ring.value!!.answered)
        assertEquals(Ear.RIGHT, t.answer(3, 600, 0.0, 1)!!.deafEar)
    }

    @Test fun onlyTheFirstSoundEverIsCoached() {
        val t = trainer()
        t.choose(HearingSetup(Ear.LEFT, true))
        t.begin(0, 3)
        assertEquals(Trainer.FIRST, t.ring.value!!.message)
        t.answer(0, 10, 0.0, 1); t.next(20)
        assertEquals(Trainer.LISTEN, t.ring.value!!.message)
        t.end(); t.begin(30, 3)
        assertEquals(Trainer.LISTEN, t.ring.value!!.message)
    }

    @Test fun pctFormats() {
        assertEquals("50%", Trainer.pct(0.5)); assertEquals("-", Trainer.pct(Double.NaN)); assertEquals("100%", Trainer.pct(1.0))
    }
}
