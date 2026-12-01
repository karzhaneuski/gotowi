package pl.gotowi.domain.rehearsal

import pl.gotowi.domain.Fixtures.anna
import pl.gotowi.domain.Fixtures.carParkRef
import pl.gotowi.domain.Fixtures.completePlan
import pl.gotowi.domain.Fixtures.day
import pl.gotowi.domain.Fixtures.nearHomeKey
import pl.gotowi.domain.Fixtures.ola
import pl.gotowi.domain.Fixtures.piotr
import pl.gotowi.domain.Fixtures.schoolGate
import pl.gotowi.domain.Fixtures.schoolGateRef
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.OutcomeType
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.QuestionOutcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RehearsalEvaluationTest {
    private val engine = DefaultRehearsalEngine()
    private val everyone = listOf(anna, piotr, ola)

    private fun chosen(option: OptionRef) = Answer.Chosen(option)

    /** Evaluates only the near-home meeting point question with the given answers. */
    private fun nearHome(
        answers: Map<Member, Answer?>,
        plan: Plan = completePlan,
    ): QuestionOutcome {
        val given = answers.mapNotNull { (member, answer) -> answer?.let { MemberAnswer(member.id, nearHomeKey, it) } }
        val result = engine.evaluate(plan, answers.keys.map { it.id }, given, day(1))
        return result.outcomes.first { it.question == nearHomeKey }
    }

    @Test
    fun everyoneAgreesWithThePlan() {
        val outcome = nearHome(everyone.associateWith { chosen(schoolGateRef) })

        assertEquals(OutcomeType.AGREED_AND_MATCHES_PLAN, outcome.type)
        assertEquals(schoolGateRef, outcome.planned)
    }

    @Test
    fun everyoneAgreesButNotWithThePlan() {
        val outcome = nearHome(everyone.associateWith { chosen(carParkRef) })

        assertEquals(OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN, outcome.type)
    }

    @Test
    fun twoDifferentAnswersAreADisagreement() {
        val outcome = nearHome(mapOf(anna to chosen(schoolGateRef), piotr to chosen(carParkRef)))

        assertEquals(OutcomeType.DISAGREEMENT, outcome.type)
        assertEquals(listOf(schoolGateRef, carParkRef), outcome.chosenOptions)
    }

    @Test
    fun aDontKnowIsReported() {
        val outcome = nearHome(mapOf(anna to chosen(schoolGateRef), ola to Answer.DontKnow))

        assertEquals(OutcomeType.SOMEONE_DOESNT_KNOW, outcome.type)
        assertTrue(outcome.hasDontKnow)
    }

    @Test
    fun agreementWithoutAPlannedAnswerIsPlanMissing() {
        val plan = completePlan.copy(decisions = emptyList())

        val outcome = nearHome(everyone.associateWith { chosen(carParkRef) }, plan)

        assertEquals(OutcomeType.PLAN_MISSING_ANSWER, outcome.type)
        assertNull(outcome.planned)
    }

    @Test
    fun disagreementWinsOverDontKnowAndKeepsEveryAnswer() {
        val outcome =
            nearHome(mapOf(anna to chosen(schoolGateRef), piotr to chosen(carParkRef), ola to Answer.DontKnow))

        assertEquals(OutcomeType.DISAGREEMENT, outcome.type)
        assertTrue(outcome.hasDontKnow)
        assertEquals(
            listOf(chosen(schoolGateRef), chosen(carParkRef), Answer.DontKnow),
            outcome.answers.map { it.answer },
        )
        assertEquals(listOf(anna.id, piotr.id, ola.id), outcome.answers.map { it.memberId })
    }

    @Test
    fun dontKnowWinsOverMissingPlanAnswer() {
        val plan = completePlan.copy(decisions = emptyList())

        val outcome = nearHome(mapOf(anna to chosen(schoolGateRef), ola to Answer.DontKnow), plan)

        assertEquals(OutcomeType.SOMEONE_DOESNT_KNOW, outcome.type)
    }

    @Test
    fun nobodyKnowingWinsOverMissingPlanAnswer() {
        val plan = completePlan.copy(decisions = emptyList())

        val outcome = nearHome(everyone.associateWith { Answer.DontKnow }, plan)

        assertEquals(OutcomeType.SOMEONE_DOESNT_KNOW, outcome.type)
        assertTrue(outcome.chosenOptions.isEmpty())
    }

    @Test
    fun disagreementWinsOverMissingPlanAnswer() {
        val plan = completePlan.copy(decisions = emptyList())

        val outcome = nearHome(mapOf(anna to chosen(schoolGateRef), piotr to chosen(carParkRef)), plan)

        assertEquals(OutcomeType.DISAGREEMENT, outcome.type)
    }

    @Test
    fun singleParticipantIsComparedWithThePlanOnly() {
        assertEquals(OutcomeType.AGREED_AND_MATCHES_PLAN, nearHome(mapOf(anna to chosen(schoolGateRef))).type)
        assertEquals(OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN, nearHome(mapOf(anna to chosen(carParkRef))).type)
        assertEquals(OutcomeType.SOMEONE_DOESNT_KNOW, nearHome(mapOf(anna to Answer.DontKnow)).type)
    }

    @Test
    fun skippedAnswerIsRecordedAsDontKnow() {
        val outcome = nearHome(mapOf(anna to chosen(schoolGateRef), piotr to null))

        assertEquals(OutcomeType.SOMEONE_DOESNT_KNOW, outcome.type)
        assertEquals(MemberAnswer(piotr.id, nearHomeKey, Answer.DontKnow), outcome.answers[1])
    }

    @Test
    fun skippedMemberIsNotAParticipant() {
        val answers = listOf(MemberAnswer(anna.id, nearHomeKey, chosen(schoolGateRef)))

        val result = engine.evaluate(completePlan, listOf(anna.id), answers, day(1))

        assertEquals(listOf(anna.id), result.participants)
        assertTrue(result.outcomes.all { outcome -> outcome.answers.all { it.memberId == anna.id } })
    }

    @Test
    fun answerReferencingADeletedOptionCountsAsDontKnow() {
        val plan = completePlan.copy(places = completePlan.places - schoolGate)

        val outcome = nearHome(mapOf(anna to chosen(schoolGateRef), piotr to chosen(carParkRef)), plan)

        assertEquals(OutcomeType.SOMEONE_DOESNT_KNOW, outcome.type)
        assertEquals(Answer.DontKnow, outcome.answers.first().answer)
    }

    @Test
    fun plannedAnswerReferencingADeletedOptionCountsAsMissing() {
        val plan = completePlan.copy(places = completePlan.places - schoolGate)

        val outcome = nearHome(everyone.associateWith { chosen(carParkRef) }, plan)

        assertEquals(OutcomeType.PLAN_MISSING_ANSWER, outcome.type)
        assertNull(outcome.planned)
    }

    @Test
    fun optionOfTheWrongKindCountsAsDontKnow() {
        val outcome = nearHome(mapOf(anna to chosen(OptionRef.MemberOption(piotr.id))))

        assertEquals(OutcomeType.SOMEONE_DOESNT_KNOW, outcome.type)
    }

    @Test
    fun lastAnswerWinsWhenAMemberChangedTheirMind() {
        val answers =
            listOf(
                MemberAnswer(anna.id, nearHomeKey, chosen(carParkRef)),
                MemberAnswer(anna.id, nearHomeKey, chosen(schoolGateRef)),
            )

        val result = engine.evaluate(completePlan, listOf(anna.id), answers, day(1))

        assertEquals(OutcomeType.AGREED_AND_MATCHES_PLAN, result.outcomes.first { it.question == nearHomeKey }.type)
    }

    @Test
    fun resultCoversEveryQuestionAndKeepsTimestampAndParticipants() {
        val result = engine.evaluate(completePlan, listOf(anna.id, anna.id, piotr.id), emptyList(), day(7))

        assertEquals(engine.questionsFor(completePlan).map { it.key }, result.outcomes.map { it.question })
        assertEquals(listOf(anna.id, piotr.id), result.participants)
        assertEquals(day(7), result.performedAt)
    }

    @Test
    fun rehearsalWithoutParticipantsIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            engine.evaluate(completePlan, emptyList(), emptyList(), day(1))
        }
    }

    @Test
    fun outcomeWithoutDontKnowReportsSo() {
        val outcome = nearHome(mapOf(anna to chosen(schoolGateRef), piotr to chosen(schoolGateRef)))

        assertFalse(outcome.hasDontKnow)
        assertEquals(listOf<OptionRef>(schoolGateRef), outcome.chosenOptions)
    }

    @Test
    fun unknownParticipantIdStillGetsAnAnswerSlot() {
        val stranger = MemberId("stranger")

        val result = engine.evaluate(completePlan, listOf(stranger), emptyList(), day(1))

        assertTrue(result.outcomes.all { it.type == OutcomeType.SOMEONE_DOESNT_KNOW })
    }
}
