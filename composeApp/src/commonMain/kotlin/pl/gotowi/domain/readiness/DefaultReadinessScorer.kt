package pl.gotowi.domain.readiness

import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.RehearsalResult
import pl.gotowi.domain.model.Timestamp
import pl.gotowi.domain.readiness.ReadinessWeights.FRESH_DAYS
import pl.gotowi.domain.readiness.ReadinessWeights.STALE_DAYS
import pl.gotowi.domain.rehearsal.RehearsalEngine
import kotlin.math.roundToInt

/**
 * Default [ReadinessScorer]. Each component is `round(max × ratio)` where the ratio is:
 *
 * - plan completeness: share of satisfied required-element checks;
 * - last rehearsal: average outcome credit × share of current members who took part;
 * - recency: 1.0 up to [FRESH_DAYS] days, falling linearly to 0.0 at [STALE_DAYS];
 * - supplies: share of checked checklist items.
 *
 * The last rehearsal is judged by its stored outcomes, so later plan edits (e.g. a deleted
 * place) do not rewrite history.
 */
class DefaultReadinessScorer(
    engine: RehearsalEngine,
) : ReadinessScorer {
    private val completeness = PlanCompleteness(engine)

    override fun score(
        plan: Plan,
        now: Timestamp,
    ): ReadinessScore {
        val last = plan.rehearsals.maxByOrNull { it.performedAt }
        return ReadinessScore(
            listOf(
                component(ScoreComponentKind.PLAN_COMPLETENESS, completeness.ratio(plan)),
                component(ScoreComponentKind.LAST_REHEARSAL_RESULT, last?.let { resultRatio(plan, it) } ?: 0.0),
                component(ScoreComponentKind.REHEARSAL_RECENCY, last?.let { recencyRatio(it, now) } ?: 0.0),
                component(ScoreComponentKind.SUPPLIES, suppliesRatio(plan)),
            ),
        )
    }

    private fun component(
        kind: ScoreComponentKind,
        ratio: Double,
    ): ScoreComponent {
        val max = maxPointsFor(kind)
        return ScoreComponent(kind, earned = (max * ratio.coerceIn(0.0, 1.0)).roundToInt(), max = max)
    }

    private fun maxPointsFor(kind: ScoreComponentKind): Int =
        when (kind) {
            ScoreComponentKind.PLAN_COMPLETENESS -> ReadinessWeights.PLAN_COMPLETENESS
            ScoreComponentKind.LAST_REHEARSAL_RESULT -> ReadinessWeights.LAST_REHEARSAL_RESULT
            ScoreComponentKind.REHEARSAL_RECENCY -> ReadinessWeights.REHEARSAL_RECENCY
            ScoreComponentKind.SUPPLIES -> ReadinessWeights.SUPPLIES
        }

    private fun resultRatio(
        plan: Plan,
        result: RehearsalResult,
    ): Double {
        if (result.outcomes.isEmpty()) return 0.0
        val quality = result.outcomes.sumOf { ReadinessWeights.creditFor(it.type) } / result.outcomes.size
        return quality * participationRatio(plan, result)
    }

    private fun participationRatio(
        plan: Plan,
        result: RehearsalResult,
    ): Double {
        val members =
            plan.household.members
                .map { it.id }
                .toSet()
        if (members.isEmpty()) return 0.0
        return result.participants.count { it in members }.toDouble() / members.size
    }

    private fun recencyRatio(
        result: RehearsalResult,
        now: Timestamp,
    ): Double {
        val days = result.performedAt.daysUntil(now)
        return when {
            days <= FRESH_DAYS -> 1.0
            days >= STALE_DAYS -> 0.0
            else -> (STALE_DAYS - days).toDouble() / (STALE_DAYS - FRESH_DAYS)
        }
    }

    private fun suppliesRatio(plan: Plan): Double {
        if (plan.supplies.isEmpty()) return 0.0
        return plan.supplies.count { it.isChecked }.toDouble() / plan.supplies.size
    }
}
