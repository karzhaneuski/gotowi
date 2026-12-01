package pl.gotowi.domain.rehearsal

import pl.gotowi.domain.model.AnswerKind
import pl.gotowi.domain.model.AnswerOption
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.QuestionSubject
import pl.gotowi.domain.model.QuestionTopic

/**
 * Derives the rehearsal questions from a plan.
 *
 * Questions come in [QuestionTopic] declaration order (which groups them by scenario),
 * subjects in household order. A question with no possible option (e.g. no contacts yet)
 * is left out — the plan-completeness score already flags the gap.
 */
internal class QuestionFactory {
    fun questionsFor(plan: Plan): List<Question> =
        QuestionTopic.entries
            .flatMap { topic -> questionsForTopic(plan, topic) }
            .filter { it.options.isNotEmpty() }

    private fun questionsForTopic(
        plan: Plan,
        topic: QuestionTopic,
    ): List<Question> =
        if (topic.hasSubject) {
            subjectsFor(plan, topic).map { (subject, name) ->
                Question(QuestionKey(topic, subject), subjectName = name, options = optionsFor(plan, topic))
            }
        } else {
            listOf(Question(QuestionKey(topic), subjectName = null, options = optionsFor(plan, topic)))
        }

    private data class NamedSubject(
        val subject: QuestionSubject,
        val name: String,
    )

    private fun subjectsFor(
        plan: Plan,
        topic: QuestionTopic,
    ): List<NamedSubject> =
        when (topic) {
            QuestionTopic.CHILD_PICKUP ->
                plan.household.members
                    .filter { it.role == MemberRole.CHILD }
                    .map { NamedSubject(QuestionSubject.Child(it.id), it.name) }
            QuestionTopic.PET_CARETAKER -> plan.household.pets.map { NamedSubject(QuestionSubject.Pet(it.id), it.name) }
            else -> emptyList()
        }

    private fun optionsFor(
        plan: Plan,
        topic: QuestionTopic,
    ): List<AnswerOption> =
        when (topic.answerKind) {
            AnswerKind.PLACE -> plan.places.map { AnswerOption(OptionRef.PlaceOption(it.id), it.name) }
            AnswerKind.CONTACT -> plan.contacts.map { AnswerOption(OptionRef.ContactOption(it.id), it.name) }
            AnswerKind.MEMBER -> memberOptions(plan, adultsOnly = topic == QuestionTopic.CHILD_PICKUP)
        }

    private fun memberOptions(
        plan: Plan,
        adultsOnly: Boolean,
    ): List<AnswerOption> =
        plan.household.members
            .filter { !adultsOnly || it.role == MemberRole.ADULT }
            .map { AnswerOption(OptionRef.MemberOption(it.id), it.name) }
}
