package pl.gotowi.domain.readiness

/** Overall readiness (0–100) together with the parts it is made of, so the number is explainable. */
data class ReadinessScore(
    val components: List<ScoreComponent>,
) {
    val total: Int get() = components.sumOf { it.earned }
    val max: Int get() = components.sumOf { it.max }
}

/** One transparent part of the readiness score. */
data class ScoreComponent(
    val kind: ScoreComponentKind,
    val earned: Int,
    val max: Int,
)

/** The factors that make up readiness. */
enum class ScoreComponentKind {
    /** Required plan elements are filled in (members' phones, meeting points, shelter, decisions, …). */
    PLAN_COMPLETENESS,

    /** How well the household did in the most recent rehearsal. */
    LAST_REHEARSAL_RESULT,

    /** How recently the plan was rehearsed. */
    REHEARSAL_RECENCY,

    /** Share of checked items in the supply and backpack checklists. */
    SUPPLIES,
}
