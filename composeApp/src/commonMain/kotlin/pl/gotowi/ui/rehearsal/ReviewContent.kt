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
) {
    fun label(): String {
        val differences = if (different == 1) "1 different answer" else "$different different answers"
        return "$differences · $unsure unsure · $agreed agreed"
    }
}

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

internal fun List<Member>.nameOf(id: MemberId): String = firstOrNull { it.id == id }?.name ?: "Former member"

internal fun absentMembers(
    members: List<Member>,
    participants: List<MemberId>,
): List<Member> = members.filterNot { it.id in participants }

private fun List<String>.people(): String =
    when (size) {
        0 -> ""
        1 -> single()
        else -> dropLast(1).joinToString(", ") + " and " + last()
    }

internal fun consequence(
    outcome: QuestionOutcome,
    members: List<Member>,
    subject: String?,
): String? {
    val affected =
        when (outcome.type) {
            OutcomeType.DISAGREEMENT -> outcome.answers.filter { it.answer is Answer.Chosen }.distinctBy { it.answer }
            OutcomeType.SOMEONE_DOESNT_KNOW -> outcome.answers.filter { it.answer == Answer.DontKnow }
            else -> return null
        }
    val names = affected.map { members.nameOf(it.memberId) }.people()
    val topic = outcome.question.topic
    return if (outcome.type == OutcomeType.DISAGREEMENT) {
        "Today $names would ${splitAction(topic, subject)}."
    } else {
        "$names wouldn't know ${unknownAction(topic, subject)}."
    }
}

private fun splitAction(
    topic: QuestionTopic,
    subject: String?,
): String =
    when (topic) {
        QuestionTopic.MEETING_POINT_NEAR_HOME, QuestionTopic.MEETING_POINT_OUTSIDE_TOWN -> "wait in different places"
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> "call different contacts"
        QuestionTopic.CHILD_PICKUP -> "expect different people to pick up ${subject ?: "the child"}"
        QuestionTopic.BACKPACK_LOCATION -> "look for the backpack in different places"
        QuestionTopic.PET_CARETAKER -> "expect different people to take ${subject ?: "the pet"}"
        QuestionTopic.NEAREST_SHELTER -> "head to different shelters"
    }

private fun unknownAction(
    topic: QuestionTopic,
    subject: String?,
): String =
    when (topic) {
        QuestionTopic.MEETING_POINT_NEAR_HOME, QuestionTopic.MEETING_POINT_OUTSIDE_TOWN,
        QuestionTopic.NEAREST_SHELTER,
        -> "where to go"
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> "who to call"
        QuestionTopic.CHILD_PICKUP -> "who would pick up ${subject ?: "the child"}"
        QuestionTopic.BACKPACK_LOCATION -> "where to find the backpack"
        QuestionTopic.PET_CARETAKER -> "who would take ${subject ?: "the pet"}"
    }
