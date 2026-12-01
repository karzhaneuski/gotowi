package pl.gotowi.ui.rehearsal

import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.OutcomeType
import pl.gotowi.domain.model.QuestionTopic
import pl.gotowi.domain.readiness.DefaultReadinessScorer
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.ui.onboarding.demoPlan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DemoReviewTest {
    private val engine = DefaultRehearsalEngine()
    private val now = Fixtures.day(300)
    private val plan = demoPlan(engine, now)
    private val outcomes = plan.rehearsals.single().outcomes
    private val members = plan.household.members

    @Test
    fun summaryCountsEachQuestionOnceAndGroupsAllThreeAgreementOutcomes() {
        assertEquals("2 different answers · 1 unsure · 4 agreed", outcomeCounts(outcomes).label())
        val everyBadge = OutcomeType.entries.map { outcomes.first().copy(type = it) }
        assertEquals(OutcomeCounts(1, 1, 3, differedFromPlan = 1, missingFromPlan = 1), outcomeCounts(everyBadge))
    }

    @Test
    fun consequencesUseTheMembersWhoSplitOrDidNotKnowAndTheQuestionTopic() {
        fun line(topic: QuestionTopic) = consequence(outcomes.single { it.question.topic == topic }, members, null)
        assertEquals(
            "Today Anna and Piotr would wait in different places.",
            line(QuestionTopic.MEETING_POINT_NEAR_HOME),
        )
        assertEquals("Today Anna and Piotr would call different contacts.", line(QuestionTopic.OUTSIDE_TOWN_CONTACT))
        assertEquals("Zosia wouldn't know where to go.", line(QuestionTopic.NEAREST_SHELTER))
        assertNull(line(QuestionTopic.PET_CARETAKER))
        val unsure = outcomes.single { it.question.topic == QuestionTopic.NEAREST_SHELTER }
        val renamed = members.map { it.copy(name = "Guest ${it.name}") }
        assertEquals("Guest Zosia wouldn't know where to go.", consequence(unsure, renamed, null))
    }

    @Test
    fun resolvingAndRehearsingAgainRaisesTheRealScore() {
        val scorer = DefaultReadinessScorer(engine)
        assertEquals(64, scorer.score(plan, now).total)
        val questions = engine.questionsFor(plan)
        var resolved = plan
        for (outcome in outcomes.filter { it.type == OutcomeType.DISAGREEMENT }) {
            val question = questions.single { it.key == outcome.question }
            val agreed = question.options.single { it.ref == outcome.chosenOptions.last() }
            resolved = engine.resolve(resolved, question.key, agreed.ref)
        }
        assertEquals(64, scorer.score(resolved, now).total)
        val answers =
            members.flatMap { member ->
                resolved.decisions.map { MemberAnswer(member.id, it.question, Answer.Chosen(it.option)) }
            }
        val next = engine.evaluate(resolved, members.map { it.id }, answers, now)
        val after = resolved.copy(rehearsals = resolved.rehearsals + next)
        assertEquals(OutcomeCounts(0, 0, 7), outcomeCounts(next.outcomes))
        assertEquals(93, scorer.score(after, now).total)
    }
}
