package pl.gotowi.ui.rehearsal

import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RevealReducerTest {
    private val questions = DefaultRehearsalEngine().questionsFor(Fixtures.completePlan).take(2)
    private val first = Screen.Reveal(questions.map { it.key }, questions)

    @Test
    fun nextPreviousAndBounds() {
        val second = reduce(first, RevealIntent.Show(1)).state
        assertEquals(1, second.index)
        assertEquals(first, reduce(second, RevealIntent.Show(0)).state)
        assertEquals(first, reduce(first, RevealIntent.Show(-1)).state)
        assertEquals(second, reduce(second, RevealIntent.Show(2)).state)
        assertEquals(Effect.OpenDashboard, reduce(second, RevealIntent.Readiness).effect)
    }

    @Test
    fun resolutionUsesTheCurrentQuestionAndMarksItSavedOnlyAfterSuccess() {
        val q = questions.first()
        val option = q.options.first()
        val result = reduce(first, RevealIntent.Agree(option))
        assertEquals(first, result.state)
        assertEquals(Effect.Resolve(q.key, option.ref, Effect.Replace(first.copy(saved = setOf(q.key)))), result.effect)
        assertNull(reduce(first, RevealIntent.Agree(questions.last().options.first())).effect)
        assertNull(reduce(first.copy(questions = emptyList()), RevealIntent.Agree(option)).effect)
    }
}
