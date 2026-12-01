package pl.gotowi.domain.model

import kotlinx.serialization.Serializable

/** The evaluated outcome of one completed rehearsal, kept in the plan's history. */
@Serializable
data class RehearsalResult(
    val performedAt: Timestamp,
    /** Members who took part; members of the household not listed here were skipped. */
    val participants: List<MemberId>,
    val outcomes: List<QuestionOutcome>,
)

/**
 * How the household did on one question, with everything the reveal screen needs.
 *
 * [answers] holds exactly one entry per participant, in participant order. A skipped question
 * or an answer referencing an option missing from the plan is recorded as [Answer.DontKnow].
 */
@Serializable
data class QuestionOutcome(
    val question: QuestionKey,
    val type: OutcomeType,
    val answers: List<MemberAnswer>,
    /** The plan's answer at the time of the rehearsal, null if the plan had none. */
    val planned: OptionRef?,
) {
    /** True if at least one participant did not know — even when [type] is [OutcomeType.DISAGREEMENT]. */
    val hasDontKnow: Boolean get() = answers.any { it.answer is Answer.DontKnow }

    /** Distinct concrete options participants chose, in first-seen order. */
    val chosenOptions: List<OptionRef>
        get() = answers.mapNotNull { (it.answer as? Answer.Chosen)?.option }.distinct()
}

/**
 * Result category of a single question.
 *
 * When several apply, the first one in declaration order wins: two different concrete
 * answers mean the family would split up, which is worse than someone not knowing.
 */
@Serializable
enum class OutcomeType {
    /** Participants chose at least two different concrete options. */
    DISAGREEMENT,

    /** At least one participant answered "I don't know" (or skipped the question). */
    SOMEONE_DOESNT_KNOW,

    /** Everyone agrees, but the plan has no answer for this question yet. */
    PLAN_MISSING_ANSWER,

    /** Everyone agrees, but on something other than what the plan says. */
    AGREED_BUT_DIFFERS_FROM_PLAN,

    /** Everyone agrees and it matches the plan. */
    AGREED_AND_MATCHES_PLAN,
}
