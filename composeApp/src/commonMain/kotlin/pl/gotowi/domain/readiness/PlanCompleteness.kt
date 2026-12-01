package pl.gotowi.domain.readiness

import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.rehearsal.RehearsalEngine

/** The required plan elements from the gov.pl guide, each checked independently. */
internal class PlanCompleteness(
    private val engine: RehearsalEngine,
) {
    /** Fraction (0.0–1.0) of satisfied checks. */
    fun ratio(plan: Plan): Double {
        val checks = checks(plan)
        return checks.count { it }.toDouble() / checks.size
    }

    private fun checks(plan: Plan): List<Boolean> {
        val members = plan.household.members
        return listOf(
            members.isNotEmpty(),
            members.isNotEmpty() && members.all { it.phone.isNotBlank() },
            plan.hasPlace(PlaceKind.NEAR_HOME),
            plan.hasPlace(PlaceKind.OUTSIDE_TOWN),
            plan.hasPlace(PlaceKind.SHELTER),
            plan.contacts.any { it.isOutsideTown },
            allQuestionsDecided(plan),
        )
    }

    private fun allQuestionsDecided(plan: Plan): Boolean {
        val questions = engine.questionsFor(plan)
        return questions.isNotEmpty() &&
            questions.all { question ->
                val decided = plan.decisions.firstOrNull { it.question == question.key }?.option
                question.options.any { it.ref == decided }
            }
    }

    private fun Plan.hasPlace(kind: PlaceKind): Boolean = places.any { it.kind == kind }
}
