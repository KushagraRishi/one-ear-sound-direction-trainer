package otherside.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RendererTest {
    private val set = Fixtures.ring()
    private val sound = SoundBank.make(SoundId.NOISE)

    @Test fun mutedChannelIsExactSilence() {
        for (muted in Ear.entries) for (az in listOf(30.0, 200.0)) {
            val s = OneEarRenderer.render(sound, set.nearest(az), muted)
            val silent = if (muted == Ear.LEFT) s.left else s.right
            assertTrue(silent.all { it == 0f })
            val live = if (muted == Ear.LEFT) s.right else s.left
            assertTrue(live.any { it != 0f })
        }
    }

    @Test fun hearingChannelIsTheConvolution() {
        val f = set.nearest(60.0)
        val s = OneEarRenderer.render(sound, f, Ear.LEFT)
        val ref = Convolution.direct(sound, f.right)
        for (i in ref.indices) assertEquals(ref[i], s.right[i], 1e-4f)
    }

    @Test fun gainInDecibels() {
        val f = set.nearest(90.0)
        val a = OneEarRenderer.render(sound, f, Ear.RIGHT, 0.0)
        val b = OneEarRenderer.render(sound, f, Ear.RIGHT, -6.0)
        val ratio = SoundBank.rmsDb(b.left) - SoundBank.rmsDb(a.left)
        assertEquals(-6.0, ratio, 1e-3)
        assertEquals(2.0, dbToGain(6.0206), 1e-3)
    }

    @Test fun bothEarsRender() {
        val s = OneEarRenderer.renderBoth(sound, set.nearest(90.0))
        assertTrue(SoundBank.rmsDb(s.left) > SoundBank.rmsDb(s.right)) // a left source is louder in the left ear
    }

    @Test fun streamingMatchesOneShotForAFixedDirection() {
        val f = set.nearest(45.0)
        val ref = OneEarRenderer.renderBoth(sound, f)
        val r = StreamingRenderer(set, null)
        val out = FloatArray(sound.size); val outR = FloatArray(sound.size)
        var p = 0
        while (p < sound.size) {
            val n = minOf(128, sound.size - p)
            val s = r.process(sound.copyOfRange(p, p + n), 45.0, 0.0)
            s.left.copyInto(out, p); s.right.copyInto(outR, p); p += n
        }
        for (i in out.indices) { assertEquals(ref.left[i], out[i], 1e-4f); assertEquals(ref.right[i], outR[i], 1e-4f) }
    }

    @Test fun crossfadeHasNoJump() {
        val tone = FloatArray(2048) { kotlin.math.sin(2 * kotlin.math.PI * 300 * it / 44100).toFloat() }
        val r = StreamingRenderer(set, null)
        val a = r.process(tone.copyOfRange(0, 256), 90.0, 0.0)
        val b = r.process(tone.copyOfRange(256, 512), 270.0, 0.0)
        val jump = abs(b.left[0] - a.left[255])
        val typical = (1 until 256).maxOf { abs(a.left[it] - a.left[it - 1]) }
        assertTrue(jump <= 2 * typical + 1e-3f, "jump $jump typical $typical")
    }

    @Test fun streamingMutesTheChosenEar() {
        val r = StreamingRenderer(set, Ear.RIGHT)
        val s = r.process(sound.copyOfRange(0, 512), 300.0, 0.0)
        assertTrue(s.right.all { it == 0f }); assertTrue(s.left.any { it != 0f })
        r.muted = Ear.LEFT
        val t = r.process(sound.copyOfRange(512, 1024), 300.0, 0.0)
        assertTrue(t.left.all { it == 0f })
    }

    @Test fun resetClearsHistory() {
        val r = StreamingRenderer(set, null)
        r.process(sound.copyOfRange(0, 256), 10.0, 0.0)
        r.reset()
        val s = r.process(FloatArray(64), 10.0, 0.0)
        assertTrue(s.left.all { it == 0f } && s.right.all { it == 0f })
    }
}
