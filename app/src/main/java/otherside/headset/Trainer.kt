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
 * The app's state: the setup, every saved result, and the session in progress. Sessions are saved when they end,
 * including a session left early, so no answer is ever thrown away.
 */
class Trainer(private val store: ResultStore, private val setups: SetupStore) {
    private val _setup = MutableStateFlow(setups.load())
    val setup: StateFlow<HearingSetup?> = _setup.asStateFlow()
    private val _results = MutableStateFlow(store.load())
    val results: StateFlow<List<HeadsetResult>> = _results.asStateFlow()
    private val _ring = MutableStateFlow<RingUi?>(null)
    val ring: StateFlow<RingUi?> = _ring.asStateFlow()
    private var session: HeadsetSession? = null
    private var saved = 0

    fun choose(s: HearingSetup) {
        setups.save(s)
        _setup.value = s
    }

    /** Starts a session for the current setup. Earlier answers with the same deaf ear warm the trial picker up. */
    fun begin(nowMs: Long, trials: Int = HeadsetSession.DEFAULT_TRIALS): HeadsetSession {
        val s = _setup.value ?: HearingSetup(otherside.core.Ear.LEFT, simulate = true).also { choose(it) }
        end()
        val earlier = _results.value.filter { it.deafEar == s.deafEar }
        val n = HeadsetSession(s, Progress.nextSession(_results.value), trials, earlier)
        session = n
        saved = 0
        publish(n.start(nowMs), null)
        return n
    }

    fun answer(spot: Int, nowMs: Long, headTurnDeg: Double, plays: Int): HeadsetResult? {
        val s = session ?: return null
        if (s.phase !is Phase.Listening) return null
        val r = s.answer(spot, nowMs, headTurnDeg, plays)
        publish(s.phase, r, spot)
        return r
    }

    fun next(nowMs: Long): Phase? {
        val s = session ?: return null
        if (s.phase !is Phase.Feedback) return s.phase
        val p = s.next(nowMs)
        publish(p, null)
        if (p is Phase.Done) save()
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
            is Phase.Listening -> RingUi(p, s.answered, s.trials, LISTEN)
            is Phase.Feedback -> RingUi(p, s.answered, s.trials, FeedbackText.of(p.result), Ring.nearestSpot(p.result.targetAzimuth), chosen)
            is Phase.Done -> RingUi(p, s.answered, s.trials, doneText(p))
            Phase.Ready -> RingUi(p, 0, s.trials, LISTEN)
        }
    }

    companion object {
        const val LISTEN = "Listen. Turn your head if it helps. Then tap where the sound is."

        fun pct(x: Double): String = if (x.isNaN()) "-" else "${Math.round(x * 100)}%"

        fun doneText(d: Phase.Done): String =
            "Right side ${pct(d.summary.sideAccuracy)} of the time. On your deaf side: ${pct(d.deafSide)}. On your hearing side: ${pct(d.hearingSide)}."
    }
}
