package otherside.core

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Who is training. Someone deaf in one ear hears through both channels (their deaf ear hears nothing anyway);
 * someone with two hearing ears turns one channel off to hear the way a one-eared person does.
 */
data class HearingSetup(val deafEar: Ear, val simulate: Boolean) {
    /** The channel that is silenced, or null when both channels play. */
    val mutedChannel: Ear? get() = if (simulate) deafEar else null
}

/**
 * The ring of sound spots around the person: 12 spots every 30 degrees, starting 15 degrees off the nose, so no spot
 * sits on the midline and every spot is on a side. Azimuth 0 is ahead and 90 is to the left, as in [HeadPose.relative].
 */
object Ring {
    const val SPOTS = 12
    const val RADIUS_M = 1.6
    const val SPACING = 30.0

    fun azimuth(spot: Int): Double {
        require(spot in 0 until SPOTS) { "spot $spot" }
        return 15.0 + SPACING * spot
    }

    fun nearestSpot(azimuth: Double): Int =
        ((Angles.wrap360(azimuth - 15.0) / SPACING).roundToInt()) % SPOTS

    /** Where [spot] is in the room, for a ring centred on [centre] whose front faces [yawDeg] (a left turn is positive). */
    fun position(centre: Vec3, yawDeg: Double, spot: Int, radius: Double = RADIUS_M): Vec3 =
        pointAt(centre, yawDeg + azimuth(spot), radius)

    fun pointAt(centre: Vec3, worldAzimuthDeg: Double, radius: Double): Vec3 {
        val a = Angles.toRad(worldAzimuthDeg)
        return Vec3(centre.x - sin(a) * radius, centre.y, centre.z - cos(a) * radius)
    }
}

/** The way the head faces, in degrees, a left turn positive, measured like [HeadPose.fromYawPitch]. */
fun HeadPose.yawDeg(): Double = Angles.wrap360(Angles.toDeg(atan2(-forward.x, -forward.z)))

/** How far the head turned during one trial: the widest swing either way from where it started. */
class HeadTurn {
    private var start: Double? = null
    private var most = 0.0

    fun reset() { start = null; most = 0.0 }

    fun see(yawDeg: Double) {
        val s = start ?: yawDeg.also { start = it }
        val d = abs(signedDiff(yawDeg, s))
        if (d > most) most = d
    }

    val degrees: Double get() = most

    private fun signedDiff(a: Double, b: Double): Double {
        val d = Angles.wrap360(a - b)
        return if (d > 180) d - 360 else d
    }
}

data class HeadsetResult(
    val session: Int,
    val index: Int,
    val sound: SoundId,
    val gainDb: Double,
    val targetAzimuth: Double,
    val answerAzimuth: Double,
    val deafEar: Ear,
    val simulated: Boolean,
    val responseMs: Long,
    val headTurnDeg: Double,
    val plays: Int,
) {
    val error: Double get() = Angles.azimuthError(targetAzimuth, answerAzimuth)
    val sideCorrect: Boolean get() = Sides.correct(targetAzimuth, answerAzimuth, deafEar) ?: false
    val exact: Boolean get() = Ring.nearestSpot(targetAzimuth) == Ring.nearestSpot(answerAzimuth)
    val frontBackConfusion: Boolean get() = Angles.isFrontBackConfusion(targetAzimuth, answerAzimuth)
    val onDeafSide: Boolean get() = Sides.of(targetAzimuth, deafEar) == Side.DEAF
}

/** One plain sentence after each answer. A miss always says where the sound was, since it may be out of view. */
object FeedbackText {
    fun of(r: HeadsetResult): String = when {
        r.exact -> "Spot on."
        r.sideCorrect -> "Correct side. The sound was ${where(r.targetAzimuth)}."
        r.onDeafSide -> "Wrong side: it was ${where(r.targetAzimuth)}, your deaf side."
        else -> "Wrong side: it was ${where(r.targetAzimuth)}, your hearing side."
    }

    /** "ahead on your left", "behind you on your right", or "on your left" beside the ear. */
    fun where(azimuth: Double): String {
        val side = if (Angles.wrap360(azimuth) < 180.0) "on your left" else "on your right"
        return when {
            Angles.isFront(azimuth, 30.0) -> "ahead $side"
            Angles.isBack(azimuth, 30.0) -> "behind you $side"
            else -> side
        }
    }
}

sealed interface Phase {
    data object Ready : Phase
    data class Listening(val trial: Trial, val startedMs: Long) : Phase
    data class Feedback(val result: HeadsetResult) : Phase
    data class Done(val summary: Summary, val deafSide: Double, val hearingSide: Double) : Phase
}

/**
 * One training session in the headset: [trials] sounds from the ring, picked by the [AdaptiveScheduler] so weak spots
 * come up more often. Earlier results warm the picker up, so a new session starts where the last one left off.
 */
class HeadsetSession(
    val setup: HearingSetup,
    val number: Int,
    val trials: Int = DEFAULT_TRIALS,
    earlier: List<HeadsetResult> = emptyList(),
) {
    private val rng = Rng(Rng.seedOf("headset/$number/${setup.deafEar}/${setup.simulate}"))
    private val scheduler = AdaptiveScheduler(targets = List(Ring.SPOTS) { Ring.azimuth(it) }, seed = rng.nextLong())
    private val done = ArrayList<HeadsetResult>()
    var phase: Phase = Phase.Ready
        private set

    init {
        require(trials > 0)
        for (r in earlier) scheduler.record(Ring.nearestSpot(r.targetAzimuth), r.error)
    }

    val results: List<HeadsetResult> get() = done
    val answered: Int get() = done.size

    fun start(nowMs: Long): Phase {
        check(phase == Phase.Ready) { "already started" }
        return listen(nowMs)
    }

    /** The person picked [spot] on the ring. */
    fun answer(spot: Int, nowMs: Long, headTurnDeg: Double, plays: Int): HeadsetResult {
        val p = phase
        check(p is Phase.Listening) { "not listening" }
        val r = HeadsetResult(
            session = number, index = p.trial.index, sound = p.trial.sound, gainDb = p.trial.gainDb,
            targetAzimuth = p.trial.targetAzimuth, answerAzimuth = Ring.azimuth(spot), deafEar = setup.deafEar,
            simulated = setup.simulate, responseMs = (nowMs - p.startedMs).coerceAtLeast(0), headTurnDeg = headTurnDeg,
            plays = plays,
        )
        done.add(r)
        scheduler.record(Ring.nearestSpot(r.targetAzimuth), r.error)
        phase = Phase.Feedback(r)
        return r
    }

    fun next(nowMs: Long): Phase {
        check(phase is Phase.Feedback) { "answer first" }
        if (done.size >= trials) {
            val s = Scoring.summariseHeadset(done)
            phase = Phase.Done(s, Progress.sideAccuracy(done.filter { it.onDeafSide }), Progress.sideAccuracy(done.filter { !it.onDeafSide }))
            return phase
        }
        return listen(nowMs)
    }

    private fun listen(nowMs: Long): Phase {
        val i = done.size
        val spot = scheduler.next()
        val gain = (rng.nextGaussian() * PilotProtocol.GAIN_SD_DB).coerceIn(-PilotProtocol.GAIN_LIMIT_DB, PilotProtocol.GAIN_LIMIT_DB)
        val sound = SoundId.entries[(i + number) % SoundId.entries.size]
        phase = Phase.Listening(Trial(i, scheduler.targets[spot], sound, gain), nowMs)
        return phase
    }

    companion object {
        const val DEFAULT_TRIALS = 36
    }
}

fun Scoring.summariseHeadset(results: List<HeadsetResult>): Summary {
    if (results.isEmpty()) return Summary(0, 0, 0, Double.NaN, 0)
    return Summary(
        trials = results.size,
        sidedTrials = results.size,
        sideCorrect = results.count { it.sideCorrect },
        meanError = results.sumOf { it.error } / results.size,
        frontBackConfusions = results.count { it.frontBackConfusion },
    )
}

data class SessionPoint(val session: Int, val trials: Int, val sideAccuracy: Double, val meanError: Double, val deafSide: Double)

/** Progress across sessions, for the chart on the home window. */
object Progress {
    fun sideAccuracy(rs: List<HeadsetResult>): Double = if (rs.isEmpty()) Double.NaN else rs.count { it.sideCorrect }.toDouble() / rs.size

    fun bySession(rs: List<HeadsetResult>): List<SessionPoint> =
        rs.groupBy { it.session }.entries.sortedBy { it.key }.map { (n, list) ->
            SessionPoint(n, list.size, sideAccuracy(list), list.sumOf { it.error } / list.size, sideAccuracy(list.filter { it.onDeafSide }))
        }

    /** Side accuracy for each of the 12 spots, NaN where a spot has not come up. */
    fun bySpot(rs: List<HeadsetResult>): DoubleArray {
        val ok = IntArray(Ring.SPOTS); val n = IntArray(Ring.SPOTS)
        for (r in rs) { val k = Ring.nearestSpot(r.targetAzimuth); n[k]++; if (r.sideCorrect) ok[k]++ }
        return DoubleArray(Ring.SPOTS) { if (n[it] == 0) Double.NaN else ok[it].toDouble() / n[it] }
    }

    fun nextSession(rs: List<HeadsetResult>): Int = (rs.maxOfOrNull { it.session } ?: 0) + 1
}

/** Saves results as CSV lines, so the app keeps them between sessions and they can be shared. */
object HeadsetCsv {
    const val HEADER = "session,trial,sound,gain_db,target_az,answer_az,deaf_ear,simulated,error_deg,side_correct,response_ms,head_turn_deg,plays"

    fun line(r: HeadsetResult): String = listOf(
        r.session, r.index, r.sound.name, fmt(r.gainDb), fmt(r.targetAzimuth), fmt(r.answerAzimuth), r.deafEar.name,
        if (r.simulated) 1 else 0, fmt(r.error), if (r.sideCorrect) 1 else 0, r.responseMs, fmt(r.headTurnDeg), r.plays,
    ).joinToString(",")

    fun write(rs: List<HeadsetResult>): String = buildString {
        append(HEADER).append('\n')
        for (r in rs) append(line(r)).append('\n')
    }

    /** Reads what [write] wrote; lines that do not parse are skipped, so one bad line never loses the rest. */
    fun read(text: String): List<HeadsetResult> =
        text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() && it != HEADER }.mapNotNull { parse(it) }.toList()

    private fun parse(line: String): HeadsetResult? = runCatching {
        val f = line.split(',')
        require(f.size == 13)
        HeadsetResult(
            session = f[0].toInt(), index = f[1].toInt(), sound = SoundId.valueOf(f[2]), gainDb = f[3].toDouble(),
            targetAzimuth = f[4].toDouble(), answerAzimuth = f[5].toDouble(), deafEar = Ear.valueOf(f[6]),
            simulated = f[7] == "1", responseMs = f[10].toLong(), headTurnDeg = f[11].toDouble(), plays = f[12].toInt(),
        )
    }.getOrNull()

    private fun fmt(d: Double): String {
        val r = (d * 100).roundToInt() / 100.0
        return if (r == r.toLong().toDouble()) r.toLong().toString() else r.toString()
    }
}

/**
 * Plays one sound from a fixed spot in the room, block by block, re-aiming it at every block from the latest head
 * pose. The sound repeats every [periodMs] until the person answers or [maxPlays] is reached, so they can turn their
 * head to find it: with one ear, turning the good ear toward a sound makes it louder, which is the cue they learn.
 */
class HeadTrackedVoice(filters: EarFilterSet, muted: Ear?, val blockSize: Int = 256) {
    private val renderer = StreamingRenderer(filters, muted)
    private val rate = filters.sampleRate.toInt()
    private var sound: FloatArray? = null
    private var source = Vec3(0.0, 0.0, 0.0)
    private var t = 0
    private var period = 1
    private var maxPlays = 0
    private val silence = FloatArray(blockSize)

    var muted: Ear?
        get() = renderer.muted
        set(v) { renderer.muted = v }

    var plays = 0
        private set
    var lastRendered: HeadRelative? = null
        private set

    val playing: Boolean get() = sound != null

    fun play(sound: FloatArray, source: Vec3, gainDb: Double, periodMs: Int = 1000, maxPlays: Int = 8) {
        require(periodMs * rate / 1000 >= sound.size) { "the period is shorter than the sound" }
        val g = dbToGain(gainDb).toFloat()
        this.sound = FloatArray(sound.size) { sound[it] * g }
        this.source = source
        this.period = periodMs * rate / 1000
        this.maxPlays = maxPlays
        t = 0
        plays = 0
        renderer.reset()
    }

    fun stop() { sound = null }

    /** The next [blockSize] samples, aimed from [head]. Silence when nothing is playing. */
    fun nextBlock(head: HeadPose): Stereo {
        val s = sound
        if (s == null) return Stereo(silence.copyOf(), silence.copyOf())
        val block = FloatArray(blockSize)
        for (i in 0 until blockSize) {
            val k = t + i
            val within = k % period
            val play = k / period
            if (play < maxPlays && within < s.size) block[i] = s[within]
        }
        plays = ((t + blockSize - 1) / period + 1).coerceAtMost(maxPlays)
        t += blockSize
        val rel = head.relative(source)
        lastRendered = rel
        val out = renderer.process(block, rel.azimuth, rel.elevation)
        if (t >= period * maxPlays) sound = null
        return out
    }
}
