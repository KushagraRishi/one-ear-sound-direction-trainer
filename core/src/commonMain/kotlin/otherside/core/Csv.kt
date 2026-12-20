package otherside.core

/** The pilot log: one row per answered trial. analysis/pilot.py reads exactly these columns. */
object PilotCsv {
    val header = listOf(
        "participant", "day", "block", "condition", "muted_ear", "trial", "sound", "gain_db",
        "target_az", "rendered_az", "rendered_el", "answer_az", "error_deg", "side_correct", "response_ms",
    )

    fun row(r: TrialResult): List<String> = listOf(
        r.participant.toString(), r.day.toString(), r.kind.name, r.condition.name, r.muted.name,
        r.trial.index.toString(), r.trial.sound.name, fmt(r.trial.gainDb),
        fmt(r.trial.targetAzimuth), fmt(r.renderedAzimuth), fmt(r.renderedElevation), fmt(r.answerAzimuth),
        fmt(r.error), r.sideCorrect?.let { if (it) "1" else "0" } ?: "", r.responseMs.toString(),
    )

    fun write(results: List<TrialResult>): String =
        (listOf(header) + results.map { row(it) }).joinToString("\n") { line -> line.joinToString(",") { escape(it) } } + "\n"

    private fun fmt(v: Double): String {
        val r = kotlin.math.round(v * 1000) / 1000
        return if (r == kotlin.math.floor(r) && kotlin.math.abs(r) < 1e15) r.toLong().toString() else r.toString()
    }

    private fun escape(s: String): String =
        if (s.any { it == ',' || it == '"' || it == '\n' }) "\"" + s.replace("\"", "\"\"") + "\"" else s
}
