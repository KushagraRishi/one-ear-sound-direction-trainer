package otherside.headset

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import otherside.core.HeadPose
import otherside.core.HeadTrackedVoice

/**
 * Streams the voice to the headphones as 32-bit float stereo. A thread asks for the newest head pose before every
 * block, so the sound stays put in the room while the head turns. Blocks are 256 samples (5.8 ms at 44.1 kHz).
 */
class AudioOut(private val voice: HeadTrackedVoice, private val sampleRate: Int, private val head: () -> HeadPose) {
    @Volatile private var running = false
    private var thread: Thread? = null
    private var track: AudioTrack? = null

    fun start() {
        if (running) return
        val min = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_FLOAT)
        val t = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_FLOAT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build())
            .setBufferSizeInBytes(maxOf(min, voice.blockSize * 2 * 4 * 4))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build()
        track = t
        running = true
        t.play()
        thread = Thread({
            val frame = FloatArray(voice.blockSize * 2)
            while (running) {
                val b = synchronized(voice) { voice.nextBlock(head()) }
                for (i in 0 until voice.blockSize) { frame[2 * i] = b.left[i]; frame[2 * i + 1] = b.right[i] }
                t.write(frame, 0, frame.size, AudioTrack.WRITE_BLOCKING)
            }
        }, "other-side-audio").apply { priority = Thread.MAX_PRIORITY; start() }
    }

    fun stop() {
        running = false
        thread?.join(500)
        thread = null
        track?.run { runCatching { stop() }; release() }
        track = null
    }
}
