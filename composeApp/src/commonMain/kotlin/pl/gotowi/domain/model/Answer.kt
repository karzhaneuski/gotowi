package pl.gotowi.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** What a member answered to one question. A member who skipped a question has no [Answer] at all. */
@Serializable
sealed interface Answer {
    @Serializable
    @SerialName("chosen")
    data class Chosen(
        val option: OptionRef,
    ) : Answer

    @Serializable
    @SerialName("dont_know")
    data object DontKnow : Answer
}

/** One member's answer to one question during a rehearsal. */
@Serializable
data class MemberAnswer(
    val memberId: MemberId,
    val question: QuestionKey,
    val answer: Answer,
)

/** The plan's agreed answer to one question. */
@Serializable
data class PlannedAnswer(
    val question: QuestionKey,
    val option: OptionRef,
)
