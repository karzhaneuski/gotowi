package pl.gotowi.ui.rehearsal

import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.resources.Res
import pl.gotowi.resources.next_question
import pl.gotowi.resources.view_readiness
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RevealReducerTest {
    private val questions = DefaultRehearsalEngine().questionsFor(Fixtures.completePlan).take(2)
    private val summary = Screen.Reveal(questions.map { it.key }, questions)
    private val first = summary.copy(index = 1)
    private val last = summary.copy(index = 2)

    @Test
    fun summaryLinksOpenAnyQuestionAndDetailsReturnToSummary() {
        assertNull(summary.detailIndex)
        assertEquals(Effect.Push(last), reduce(summary, RevealIntent.Show(1)).effect)
        assertEquals(first, reduce(last, RevealIntent.Show(0)).state)
        assertEquals(last, reduce(first, RevealIntent.Show(1)).state)
        assertEquals(Effect.Back, reduce(last, RevealIntent.Summary).effect)
        assertEquals(last, reduce(last, RevealIntent.Show(2)).state)
        assertEquals(first, reduce(first, RevealIntent.Show(-1)).state)
    }

    @Test
    fun primaryAdvancesUntilTheLastQuestionIncludingSingleQuestionReviews() {
        assertEquals(ReviewAction(Res.string.next_question, RevealIntent.Show(1)), primaryAction(0, 1))
        assertEquals(ReviewAction(Res.string.view_readiness, RevealIntent.Readiness), primaryAction(1, 1))
        assertEquals(primaryAction(1, 1), primaryAction(0, 0))
        assertNull(reduce(first, RevealIntent.Readiness).effect)
        assertEquals(Effect.OpenDashboard, reduce(last, RevealIntent.Readiness).effect)
    }

    @Test
    fun resolutionUsesTheCurrentQuestionAndMarksItSavedOnlyAfterSuccess() {
        val q = questions.last()
        val option = q.options.first()
        val result = reduce(last, RevealIntent.Agree(option, 1))
        assertEquals(last, result.state)
        val effect = assertIs<Effect.Resolve>(result.effect)
        assertEquals(q.key, effect.key)
        assertEquals(option.ref, effect.option)
        assertEquals(Effect.Replace(last.copy(saved = setOf(q.key))), effect.onSuccess)
        assertNull(reduce(last, RevealIntent.Agree(option, 0)).effect)
        assertNull(reduce(first, RevealIntent.Agree(option, 0)).effect)
        assertNull(reduce(last.copy(questions = emptyList()), RevealIntent.Agree(option, 1)).effect)
    }

    @Test
    fun confirmationRequiresEveryConflictToBeSavedAndRestartsWithSelectedMembers() {
        val members = listOf(Fixtures.anna)
        val again = RevealIntent.RehearseAgain(members)
        val page = first.copy(conflicts = questions.map { it.key }.toSet())
        assertFalse(first.readyToConfirm)
        assertNull(reduce(page, again).effect)

        fun save(
            state: Screen.Reveal,
            position: Int,
        ): Screen.Reveal {
            val detail = state.copy(index = position + 1)
            val update = reduce(detail, RevealIntent.Agree(questions[position].options.first()))
            assertEquals(detail, update.state)
            val success = assertIs<Effect.Resolve>(update.effect).onSuccess
            return assertIs<Screen.Reveal>(assertIs<Effect.Replace>(success).screen)
        }
        val partial = save(page, 1)
        assertFalse(partial.readyToConfirm)
        val complete = save(partial, 0)
        assertTrue(complete.readyToConfirm)
        assertNull(reduce(complete, RevealIntent.RehearseAgain(emptyList())).effect)
        assertEquals(Effect.RestartDrill(Screen.Drill(members, questions)), reduce(complete, again).effect)
    }
}
