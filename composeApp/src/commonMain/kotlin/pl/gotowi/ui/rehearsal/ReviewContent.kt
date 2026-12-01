package pl.gotowi.ui.rehearsal

import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.OutcomeType
import pl.gotowi.domain.model.QuestionOutcome
import pl.gotowi.domain.model.QuestionTopic

internal data class OutcomeCounts(
    val different: Int,
    val unsure: Int,
    val agreed: Int,
    val differedFromPlan: Int = 0,
    val missingFromPlan: Int = 0,
)

internal fun outcomeCounts(outcomes: List<QuestionOutcome>): OutcomeCounts {
    val different = outcomes.count { it.type == OutcomeType.DISAGREEMENT }
    val unsure = outcomes.count { it.type == OutcomeType.SOMEONE_DOESNT_KNOW }
    return OutcomeCounts(
        different,
        unsure,
        outcomes.size - different - unsure,
        differedFromPlan = outcomes.count { it.type == OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN },
        missingFromPlan = outcomes.count { it.type == OutcomeType.PLAN_MISSING_ANSWER },
    )
}

internal fun List<Member>.nameOf(
    id: MemberId,
    former: String,
): String = firstOrNull { it.id == id }?.name ?: former

internal fun absentMembers(
    members: List<Member>,
    participants: List<MemberId>,
): List<Member> = members.filterNot { it.id in participants }

/** Who would act differently today and why; rendered into a sentence by [ConsequenceText]. */
internal data class Consequence(
    val kind: Kind,
    val topic: QuestionTopic,
    val people: List<String>,
) {
    enum class Kind { SPLIT, UNSURE }
}

internal fun consequence(
    outcome: QuestionOutcome,
    members: List<Member>,
    former: String,
): Consequence? {
    val (kind, affected) =
        when (outcome.type) {
            OutcomeType.DISAGREEMENT ->
                Consequence.Kind.SPLIT to outcome.answers.filter { it.answer is Answer.Chosen }.distinctBy { it.answer }
            OutcomeType.SOMEONE_DOESNT_KNOW ->
                Consequence.Kind.UNSURE to outcome.answers.filter { it.answer == Answer.DontKnow }
            else -> return null
        }
    return Consequence(kind, outcome.question.topic, affected.map { members.nameOf(it.memberId, former) })
}
