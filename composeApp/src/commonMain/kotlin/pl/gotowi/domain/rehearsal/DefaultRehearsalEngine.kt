package pl.gotowi.domain.rehearsal

import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.PlannedAnswer
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.QuestionOutcome
import pl.gotowi.domain.model.RehearsalResult
import pl.gotowi.domain.model.Timestamp

/** Default, pure implementation of [RehearsalEngine]. */
class DefaultRehearsalEngine : RehearsalEngine {
    private val questionFactory = QuestionFactory()

    override fun questionsFor(plan: Plan): List<Question> = questionFactory.questionsFor(plan)

    override fun evaluate(
        plan: Plan,
        participants: List<MemberId>,
        answers: List<MemberAnswer>,
        performedAt: Timestamp,
    ): RehearsalResult {
        require(participants.isNotEmpty()) { "A rehearsal needs at least one participant" }
        val memberIds =
            plan.household.members
                .map { it.id }
                .toSet()
        require(memberIds.containsAll(participants)) { "All participants must belong to the household" }
        val uniqueParticipants = participants.distinct()
        val outcomes = questionsFor(plan).map { outcomeFor(plan, it, uniqueParticipants, answers) }
        return RehearsalResult(performedAt, uniqueParticipants, outcomes)
    }

    override fun pruneDecisions(plan: Plan): Plan {
        val questions = questionsFor(plan).associateBy { it.key }
        val valid =
            plan.decisions
                .filter { decision ->
                    questions[decision.question]?.options?.any { it.ref == decision.option } == true
                }.asReversed()
                .distinctBy { it.question }
                .asReversed()
        return plan.copy(decisions = valid)
    }

    override fun resolve(
        plan: Plan,
        question: QuestionKey,
        option: OptionRef,
    ): Plan {
        require(option in validOptions(plan, question)) { "$option is not a valid answer to $question" }
        val otherDecisions = plan.decisions.filterNot { it.question == question }
        return pruneDecisions(plan.copy(decisions = otherDecisions + PlannedAnswer(question, option)))
    }

    private fun outcomeFor(
        plan: Plan,
        question: Question,
        participants: List<MemberId>,
        answers: List<MemberAnswer>,
    ): QuestionOutcome {
        val valid = question.options.map { it.ref }.toSet()
        val perMember = participants.map { member -> normalisedAnswer(member, question.key, answers, valid) }
        val planned = plan.decisionFor(question.key)?.takeIf { it in valid }
        val type = OutcomeClassifier.classify(perMember.map { it.answer }, planned)
        return QuestionOutcome(question.key, type, perMember, planned)
    }

    /** A skipped question or a no-longer-valid option becomes "I don't know". */
    private fun normalisedAnswer(
        member: MemberId,
        key: QuestionKey,
        answers: List<MemberAnswer>,
        validOptions: Set<OptionRef>,
    ): MemberAnswer {
        val given = answers.lastOrNull { it.memberId == member && it.question == key }?.answer
        val answer = if (given is Answer.Chosen && given.option in validOptions) given else Answer.DontKnow
        return MemberAnswer(member, key, answer)
    }

    private fun validOptions(
        plan: Plan,
        key: QuestionKey,
    ): Set<OptionRef> =
        questionsFor(plan)
            .firstOrNull { it.key == key }
            ?.options
            ?.map { it.ref }
            ?.toSet()
            .orEmpty()

    private fun Plan.decisionFor(key: QuestionKey): OptionRef? = decisions.firstOrNull { it.question == key }?.option
}
