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

/** How the household did on one question. */
@Serializable
data class QuestionOutcome(
    val question: QuestionKey,
    val type: OutcomeType,
    val answers: List<MemberAnswer>,
    /** The plan's answer at the time of the rehearsal, null if the plan had none. */
    val planned: OptionRef?,
)

/**
 * Result category of a single question.
 *
 * When several apply, the first one in declaration order wins
 * (an unknown answer is the most urgent thing to fix, a full match the least).
 */
@Serializable
enum class OutcomeType {
    /** At least one participant answered "I don't know" (or skipped the question). */
    SOMEONE_DOESNT_KNOW,

    /** Participants gave different answers. */
    DISAGREEMENT,

    /** Everyone agrees, but the plan has no answer for this question yet. */
    PLAN_MISSING_ANSWER,

    /** Everyone agrees, but on something other than what the plan says. */
    AGREED_BUT_DIFFERS_FROM_PLAN,

    /** Everyone agrees and it matches the plan. */
    AGREED_AND_MATCHES_PLAN,
}
