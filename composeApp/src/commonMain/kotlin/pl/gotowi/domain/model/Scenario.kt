package pl.gotowi.domain.model

import kotlinx.serialization.Serializable

/** A crisis situation that groups related rehearsal questions. */
@Serializable
enum class Scenario {
    /** Phones are down and the family is separated. */
    SEPARATED_WITHOUT_PHONES,

    /** The household must leave home. */
    EVACUATION,

    /** An air-raid or similar alert requires taking cover. */
    TAKE_COVER,
}

/**
 * What a rehearsal question asks about. The set of questions is derived from the plan:
 * per-child and per-pet topics produce one question per subject.
 */
@Serializable
enum class QuestionTopic(
    val scenario: Scenario,
    /** What kind of option answers this topic. */
    val answerKind: AnswerKind,
    /** True when one question is asked per child / per pet, see [QuestionKey.subject]. */
    val hasSubject: Boolean = false,
) {
    MEETING_POINT_NEAR_HOME(Scenario.SEPARATED_WITHOUT_PHONES, AnswerKind.PLACE),
    OUTSIDE_TOWN_CONTACT(Scenario.SEPARATED_WITHOUT_PHONES, AnswerKind.CONTACT),
    CHILD_PICKUP(Scenario.SEPARATED_WITHOUT_PHONES, AnswerKind.MEMBER, hasSubject = true),
    MEETING_POINT_OUTSIDE_TOWN(Scenario.EVACUATION, AnswerKind.PLACE),
    BACKPACK_LOCATION(Scenario.EVACUATION, AnswerKind.PLACE),
    PET_CARETAKER(Scenario.EVACUATION, AnswerKind.MEMBER, hasSubject = true),
    NEAREST_SHELTER(Scenario.TAKE_COVER, AnswerKind.PLACE),
}

/** The kind of plan element that can answer a [QuestionTopic]. */
@Serializable
enum class AnswerKind {
    PLACE,
    MEMBER,
    CONTACT,
}

/**
 * Identifies one concrete question, e.g. "Who picks up Zosia?" = (CHILD_PICKUP, Zosia's member id).
 * [subject] is [QuestionSubject.None] for household-wide topics.
 */
@Serializable
data class QuestionKey(
    val topic: QuestionTopic,
    val subject: QuestionSubject = QuestionSubject.None,
)
