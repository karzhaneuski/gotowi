package pl.gotowi.domain.readiness

import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.Timestamp

/** Computes the household's readiness score. Pure and deterministic for a given [now]. */
interface ReadinessScorer {
    /** Component maxima always add up to 100. */
    fun score(
        plan: Plan,
        now: Timestamp,
    ): ReadinessScore
}
