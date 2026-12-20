package otherside.core

/** One answered trial. */
data class TrialResult(
    val participant: Int,
    val day: Int,
    val kind: BlockKind,
    val condition: Condition,
    val muted: Ear,
    val trial: Trial,
    val renderedAzimuth: Double,
    val renderedElevation: Double,
    val answerAzimuth: Double,
    val responseMs: Long,
) {
    val error: Double get() = Angles.azimuthError(trial.targetAzimuth, answerAzimuth)
    val sideCorrect: Boolean? get() = Sides.correct(trial.targetAzimuth, answerAzimuth, muted)
    val frontBackConfusion: Boolean get() = Angles.isFrontBackConfusion(trial.targetAzimuth, answerAzimuth)
}

data class Summary(
    val trials: Int,
    val sidedTrials: Int,
    val sideCorrect: Int,
    val meanError: Double,
    val frontBackConfusions: Int,
) {
    val sideAccuracy: Double get() = if (sidedTrials == 0) Double.NaN else sideCorrect.toDouble() / sidedTrials
}

object Scoring {
    fun summarise(results: List<TrialResult>): Summary {
        val sided = results.mapNotNull { it.sideCorrect }
        return Summary(
            trials = results.size,
            sidedTrials = sided.size,
            sideCorrect = sided.count { it },
            meanError = if (results.isEmpty()) Double.NaN else results.sumOf { it.error } / results.size,
            frontBackConfusions = results.count { it.frontBackConfusion },
        )
    }

    /**
     * The "side map": 12 sectors of 30 degrees, measured from the person's deaf ear side.
     * Sector k covers azimuths [k*30, k*30+30). Returns side accuracy per sector (NaN when empty).
     */
    fun sideMap(results: List<TrialResult>): DoubleArray {
        val ok = IntArray(12); val n = IntArray(12)
        for (r in results) {
            val c = r.sideCorrect ?: continue
            val k = (Angles.wrap360(r.trial.targetAzimuth) / 30.0).toInt().coerceIn(0, 11)
            n[k]++; if (c) ok[k]++
        }
        return DoubleArray(12) { if (n[it] == 0) Double.NaN else ok[it].toDouble() / n[it] }
    }
}
