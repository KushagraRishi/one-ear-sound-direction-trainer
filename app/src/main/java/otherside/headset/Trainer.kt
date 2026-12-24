package otherside.headset

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import otherside.core.FeedbackText
import otherside.core.HeadsetResult
import otherside.core.HeadsetSession
import otherside.core.HearingSetup
import otherside.core.Phase
import otherside.core.Progress
import otherside.core.Ring

/** What the ring shows: whose turn it is, the last answer, and which spots to light up. */
data class RingUi(
    val phase: Phase,
    val answered: Int,
    val total: Int,
    val message: String,
    val target: Int? = null,
    val chosen: Int? = null,
)

/**
 * The app's state: the setup, every saved result, and the session in progress. Each answer is saved as it is given,
 * so leaving the app in any way loses nothing.
 */
class Trainer(private val store: ResultStore, private val setups: SetupStore) {
    private val _setup = MutableStateFlow(setups.load())
    val setup: StateFlow<HearingSetup?> = _setup.asStateFlow()
    private val _results = MutableStateFlow(store.load())
    val results: StateFlow<List<HeadsetResult>> = _results.asStateFlow()
    private val _ring = MutableStateFlow<RingUi?>(null)
    val ring: StateFlow<RingUi?> = _ring.asStateFlow()
    private val _starts = MutableStateFlow(0)
    /** Goes up each time the person presses Start. The ring begins a new session for each one, even if it was still open. */
    val starts: StateFlow<Int> = _starts.asStateFlow()
    private var session: HeadsetSession? = null
    private var saved = 0
    private var firstEver = false

    fun choose(s: HearingSetup) {
        setups.save(s)
        _setup.value = s
    }

    /** The person pressed Start: any session left open is over, and the ring should begin a new one. */
    fun requestStart() {
        end()
        _starts.value += 1
    }

    /** Starts a session for the current setup. Earlier answers with the same deaf ear warm the trial picker up. */
    fun begin(nowMs: Long, trials: Int = HeadsetSession.DEFAULT_TRIALS): HeadsetSession {
        val s = _setup.value ?: HearingSetup(otherside.core.Ear.LEFT, simulate = true).also { choose(it) }
        end()
        val earlier = _results.value.filter { it.deafEar == s.deafEar }
        val n = HeadsetSession(s, Progress.nextSession(_results.value), trials, earlier)
        session = n
        saved = 0
        firstEver = _results.value.isEmpty()
        publish(n.start(nowMs), null)
        return n
    }

    fun answer(spot: Int, nowMs: Long, headTurnDeg: Double, plays: Int): HeadsetResult? {
        val s = session ?: return null
        if (s.phase !is Phase.Listening) return null
        val r = s.answer(spot, nowMs, headTurnDeg, plays)
        save()
        publish(s.phase, r, spot)
        return r
    }

    fun next(nowMs: Long): Phase? {
        val s = session ?: return null
        if (s.phase !is Phase.Feedback) return s.phase
        val p = s.next(nowMs)
        publish(p, null)
        return p
    }

    /** Leaves the ring. Whatever was answered is saved. */
    fun end() {
        save()
        session = null
        _ring.value = null
    }

    fun clearHistory() {
        store.clear()
        _results.value = emptyList()
    }

    fun csv(): String = store.csv()

    private fun save() {
        val s = session ?: return
        val fresh = s.results.drop(saved)
        if (fresh.isEmpty()) return
        store.append(fresh)
        saved = s.results.size
        _results.value = _results.value + fresh
    }

    private fun publish(p: Phase, r: HeadsetResult?, chosen: Int? = null) {
        val s = session ?: return
        _ring.value = when (p) {
            is Phase.Listening -> RingUi(p, s.answered, s.trials, if (firstEver && s.answered == 0) FIRST else LISTEN)
            is Phase.Feedback -> RingUi(p, s.answered, s.trials, FeedbackText.of(p.result), Ring.nearestSpot(p.result.targetAzimuth), chosen)
            is Phase.Done -> RingUi(p, s.answered, s.trials, doneText(p))
            Phase.Ready -> RingUi(p, 0, s.trials, LISTEN)
        }
    }

    companion object {
        const val LISTEN = "Listen. Turn your head if it helps. Then tap where the sound is."

        /** Shown for the very first sound a person ever hears in the app: it teaches the cue. */
        const val FIRST = "Turn your head slowly. The sound gets louder when your hearing ear faces it. Then tap where it is."

        fun pct(x: Double): String = if (x.isNaN()) "-" else "${Math.round(x * 100)}%"

        fun doneText(d: Phase.Done): String =
            "Correct side ${pct(d.summary.sideAccuracy)} of the time. On your deaf side: ${pct(d.deafSide)}. On your hearing side: ${pct(d.hearingSide)}."
    }
}
