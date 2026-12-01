package pl.gotowi.domain.rehearsal

import pl.gotowi.domain.Fixtures.carParkRef
import pl.gotowi.domain.Fixtures.completePlan
import pl.gotowi.domain.Fixtures.nearHomeKey
import pl.gotowi.domain.Fixtures.piotr
import pl.gotowi.domain.Fixtures.schoolGateRef
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.PlaceId
import pl.gotowi.domain.model.PlannedAnswer
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.QuestionSubject
import pl.gotowi.domain.model.QuestionTopic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ResolveTest {
    private val engine = DefaultRehearsalEngine()

    @Test
    fun resolveReplacesTheDecisionWithoutMutatingTheOriginal() {
        val resolved = engine.resolve(completePlan, nearHomeKey, carParkRef)

        assertEquals(carParkRef, resolved.decisions.single { it.question == nearHomeKey }.option)
        assertEquals(schoolGateRef, completePlan.decisions.single { it.question == nearHomeKey }.option)
        assertEquals(completePlan.decisions.size, resolved.decisions.size)
    }

    @Test
    fun resolveAddsAMissingDecision() {
        val plan = completePlan.copy(decisions = emptyList())

        val resolved = engine.resolve(plan, nearHomeKey, carParkRef)

        assertEquals(listOf(PlannedAnswer(nearHomeKey, carParkRef)), resolved.decisions)
        assertTrue(plan.decisions.isEmpty())
    }

    @Test
    fun resolveKeepsEverythingElseUntouched() {
        val resolved = engine.resolve(completePlan, nearHomeKey, carParkRef)

        assertEquals(completePlan.copy(decisions = resolved.decisions), resolved)
    }

    @Test
    fun resolveRejectsAnOptionThatIsNotAValidAnswer() {
        assertFailsWith<IllegalArgumentException> {
            engine.resolve(completePlan, nearHomeKey, OptionRef.MemberOption(piotr.id))
        }
    }

    @Test
    fun resolveRejectsAQuestionThePlanDoesNotHave() {
        val noSuchChild = QuestionKey(QuestionTopic.CHILD_PICKUP, QuestionSubject.Child(MemberId("nobody")))

        assertFailsWith<IllegalArgumentException> {
            engine.resolve(completePlan, noSuchChild, OptionRef.MemberOption(piotr.id))
        }
    }

    @Test
    fun pruneKeepsTheLastValidDuplicateLikeResolve() {
        val others = completePlan.decisions.filterNot { it.question == nearHomeKey }
        val plan =
            completePlan.copy(
                decisions =
                    listOf(PlannedAnswer(nearHomeKey, schoolGateRef)) + others +
                        PlannedAnswer(nearHomeKey, carParkRef),
            )

        val pruned = engine.pruneDecisions(plan)

        assertEquals(others + PlannedAnswer(nearHomeKey, carParkRef), pruned.decisions)
        assertEquals(engine.resolve(completePlan, nearHomeKey, carParkRef).decisions, pruned.decisions)
    }

    @Test
    fun pruneIgnoresAnInvalidLaterDuplicate() {
        val ghost = OptionRef.PlaceOption(PlaceId("deleted-place"))
        val plan = completePlan.copy(decisions = completePlan.decisions + PlannedAnswer(nearHomeKey, ghost))

        val pruned = engine.pruneDecisions(plan)

        assertEquals(schoolGateRef, pruned.decisions.single { it.question == nearHomeKey }.option)
        assertEquals(completePlan.decisions, pruned.decisions)
    }
}
