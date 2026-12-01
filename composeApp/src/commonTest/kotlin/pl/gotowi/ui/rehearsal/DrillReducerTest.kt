package pl.gotowi.ui.rehearsal

import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DrillReducerTest {
    private val members = listOf(Fixtures.anna, Fixtures.piotr)
    private val questions = DefaultRehearsalEngine().questionsFor(Fixtures.completePlan).take(2)
    private val start = Screen.Drill(members, questions)

    @Test
    fun membersAnswerInOrderAndPrivateHandoffOnlyExposesNextNameAndProgress() {
        var state = start
        val expected = mutableListOf<MemberAnswer>()
        for ((index, member) in members.withIndex()) {
            assertEquals(Turn.Handoff(member.name, index + 1, 2), state.visibleTurn())
            assertEquals(state, reduce(state, DrillIntent.DontKnow).state)
            state = reduce(state, DrillIntent.Ready).state
            for ((q, question) in questions.withIndex()) {
                assertEquals(Turn.Answering(member.name, question, q + 1, 2), state.visibleTurn())
                val option = question.options.first()
                val intent = if (q == 0) DrillIntent.Choose(option) else DrillIntent.DontKnow
                expected +=
                    MemberAnswer(member.id, question.key, if (q == 0) Answer.Chosen(option.ref) else Answer.DontKnow)
                val result = reduce(state, intent)
                if (index == members.lastIndex && q == questions.lastIndex) {
                    assertEquals(Effect.FinishDrill(members.map { it.id }, expected), result.effect)
                    assertEquals(state, result.state)
                } else {
                    assertNull(result.effect)
                    state = result.state
                }
            }
        }
    }

    @Test
    fun endingRequiresConfirmationAndCanBeCancelledWithoutLosingProgress() {
        val active = reduce(reduce(start, DrillIntent.Ready).state, DrillIntent.DontKnow).state
        val prompt = reduce(active, DrillIntent.End).state
        assertTrue(prompt.confirmingEnd)
        assertEquals(prompt, reduce(prompt, DrillIntent.DontKnow).state)
        assertEquals(active, reduce(prompt, DrillIntent.Continue).state)
        assertEquals(Effect.Back, reduce(prompt, DrillIntent.ConfirmEnd).effect)
        assertFalse(active.confirmingEnd)
    }

    @Test
    fun invalidChoiceAndOutOfSequenceConfirmationAreIgnored() {
        val active = reduce(start, DrillIntent.Ready).state
        assertIs<Turn.Answering>(active.visibleTurn())
        val wrongOption = questions.last().options.first()
        for (intent in listOf(DrillIntent.Choose(wrongOption), DrillIntent.ConfirmEnd)) {
            val result = reduce(active, intent)
            assertEquals(active, result.state)
            assertNull(result.effect)
        }
    }
}
