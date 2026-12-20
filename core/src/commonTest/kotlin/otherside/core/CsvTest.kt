package otherside.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CsvTest {
    private val r = TrialResult(3, 2, BlockKind.PRACTICE, Condition.PRACTICE_SIDE, Ear.LEFT, Trial(7, 45.0, SoundId.KNOCK, -1.23456), 44.53, 0.0, 61.0, 1234)

    @Test fun headerAndRow() {
        val text = PilotCsv.write(listOf(r))
        val lines = text.trim().split("\n")
        assertEquals(PilotCsv.header.joinToString(","), lines[0])
        assertEquals("3,2,PRACTICE,PRACTICE_SIDE,LEFT,7,KNOCK,-1.235,45,44.53,0,61,16,1,1234", lines[1])
    }

    @Test fun midlineSideIsBlank() {
        val m = r.copy(trial = r.trial.copy(targetAzimuth = 180.0))
        assertEquals("", PilotCsv.row(m)[13])
    }

    @Test fun columnsMatchHeader() {
        assertEquals(PilotCsv.header.size, PilotCsv.row(r).size)
        assertTrue(PilotCsv.write(emptyList()).startsWith("participant,"))
    }
}
