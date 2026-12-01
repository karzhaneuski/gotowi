package pl.gotowi.ui.rehearsal

import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.ui.editor.EditorIntent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import pl.gotowi.ui.editor.reduce as edit

class AttendanceTest {
    private val engine = DefaultRehearsalEngine()
    private val plan = Fixtures.completePlan
    private val members = plan.household.members
    private val questions = engine.questionsFor(plan).take(1)

    @Test
    fun allMembersStartSelectedAndEmptyAttendanceCannotBegin() {
        val all = Attendance(members)
        assertEquals(members, all.participants)
        val none = members.fold(all) { selection, member -> selection.toggle(member.id) }
        assertTrue(none.participants.isEmpty())
        assertNull(edit(Screen.Editor(), EditorIntent.StartWith(none.participants, questions)).effect)
        assertEquals(all, all.toggle(Fixtures.anna.id).toggle(Fixtures.anna.id))
    }

    @Test
    fun unselectedMemberGetsNoTurnAndNoUnknownAnswer() {
        val attending = Attendance(members).toggle(Fixtures.piotr.id).participants
        val push = assertIs<Effect.Push>(edit(Screen.Editor(), EditorIntent.StartWith(attending, questions)).effect)
        var drill = assertIs<Screen.Drill>(push.screen)
        for (person in attending) {
            assertEquals(person.name, assertIs<Turn.Handoff>(drill.visibleTurn()).name)
            drill = reduce(drill, DrillIntent.Ready).state
            val change = reduce(drill, DrillIntent.DontKnow)
            if (person == attending.last()) {
                val finish = assertIs<Effect.FinishDrill>(change.effect)
                val result = engine.evaluate(plan, finish.participants, finish.answers, Fixtures.day(1))
                assertEquals(listOf(Fixtures.anna.id, Fixtures.ola.id), result.participants)
                assertEquals(listOf(Fixtures.piotr), absentMembers(members, result.participants))
                assertTrue(result.outcomes.all { outcome -> outcome.answers.none { it.memberId == Fixtures.piotr.id } })
            } else {
                drill = change.state
            }
        }
    }
}
