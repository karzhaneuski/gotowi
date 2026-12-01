package pl.gotowi.domain.readiness

import pl.gotowi.domain.model.OutcomeType

/** All tunable numbers of the readiness score in one place, so the breakdown is easy to explain. */
object ReadinessWeights {
    const val PLAN_COMPLETENESS = 35
    const val LAST_REHEARSAL_RESULT = 25
    const val REHEARSAL_RECENCY = 20
    const val SUPPLIES = 20

    /** Rehearsed within this many days → full recency points. */
    const val FRESH_DAYS = 30L

    /** Rehearsed this many days ago or earlier → no recency points; linear in between. */
    const val STALE_DAYS = 180L

    /**
     * Share of a question's points in the last rehearsal. PLAN_MISSING_ANSWER earns 0.5:
     * agreed but not written down: better than disagreement, worse than a written plan.
     */
    fun creditFor(type: OutcomeType): Double =
        when (type) {
            OutcomeType.AGREED_AND_MATCHES_PLAN -> 1.0
            OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN -> 0.5
            OutcomeType.PLAN_MISSING_ANSWER -> 0.5
            OutcomeType.SOMEONE_DOESNT_KNOW -> 0.0
            OutcomeType.DISAGREEMENT -> 0.0
        }
}
