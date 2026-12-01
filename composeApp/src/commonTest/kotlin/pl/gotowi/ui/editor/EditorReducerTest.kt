package pl.gotowi.ui.editor

import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.model.AnswerOption
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EditorReducerTest {
    private val root = Screen.Editor()
    private val members = Screen.Editor(Section.MEMBERS)
    private val entry = Fixtures.completePlan.entries(Section.MEMBERS).first()
    private val editing = members.copy(form = entry)

    @Test
    fun memberRemovalRequestsPrunedPersistenceBeforeLeavingForm() {
        assertEquals(
            Effect.SaveEntry(Section.MEMBERS, entry, delete = true, onSuccess = Effect.Back),
            reduce(editing, EditorIntent.Delete).effect,
        )
        assertNull(reduce(editing.copy(form = EntryForm(name = "Unsaved")), EditorIntent.Delete).effect)
    }

    @Test
    fun editsStayLocalUntilAValidFormIsSaved() {
        assertEquals(Effect.Push(members), reduce(root, EditorIntent.Open(Section.MEMBERS)).effect)
        assertEquals(Effect.Push(editing), reduce(members, EditorIntent.Edit(entry)).effect)
        val blank = reduce(editing, EditorIntent.Change(entry.copy(name = "")))
        assertNull(blank.effect)
        assertNull(reduce(blank.state, EditorIntent.Save).effect)
        assertNull(reduce(root, EditorIntent.Save).effect)
        assertNull(reduce(Screen.Editor(form = entry), EditorIntent.Save).effect)
        assertNull(reduce(Screen.Editor(Section.DECISIONS, entry), EditorIntent.Save).effect)
        assertEquals(
            Effect.SaveEntry(Section.MEMBERS, entry, onSuccess = Effect.Back),
            reduce(editing, EditorIntent.Save).effect,
        )
    }

    @Test
    fun checklistChoicesAndEditorDestinationsEmitTheirCommands() {
        val item = EntryForm(id = "water", name = "Water")
        assertEquals(
            Effect.SaveEntry(Section.SUPPLIES, item.copy(checked = true)),
            reduce(root, EditorIntent.Toggle(item)).effect,
        )
        val option = AnswerOption(Fixtures.carParkRef, "Car park")
        val key = Fixtures.nearHomeKey
        assertEquals(Effect.Resolve(key, option.ref), reduce(root, EditorIntent.Decide(key, option)).effect)
        assertEquals(Effect.StartDrill, reduce(root, EditorIntent.Drill).effect)
        assertEquals(Effect.Review, reduce(root, EditorIntent.Review).effect)
        assertEquals(Effect.OpenDashboard, reduce(root, EditorIntent.Readiness).effect)
    }
}
