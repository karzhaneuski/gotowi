package pl.gotowi.ui.editor

import pl.gotowi.app.Effect
import pl.gotowi.app.Reduction
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.AnswerOption
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.SupplyCategory

/** Household editor actions, including edits to the currently open form. */
sealed interface EditorIntent {
    /** Open the list for one part of the plan. */
    data class Open(
        val section: Section,
    ) : EditorIntent

    /** Open a draft for a new or existing entry. */
    data class Edit(
        val form: EntryForm,
    ) : EditorIntent

    /** Patch only the supplied fields so rapid edits compose against the current draft. */
    data class Change(
        val name: String? = null,
        val detail: String? = null,
        val role: MemberRole? = null,
        val kind: PlaceKind? = null,
        val outside: Boolean? = null,
        val category: SupplyCategory? = null,
    ) : EditorIntent {
        fun applyTo(form: EntryForm): EntryForm =
            form.copy(
                name = name ?: form.name,
                detail = detail ?: form.detail,
                role = role ?: form.role,
                kind = kind ?: form.kind,
                outside = outside ?: form.outside,
                category = category ?: form.category,
            )
    }

    /** Persist the draft and return to the list after success. */
    data object Save : EditorIntent

    /** Remove the existing entry and any decisions it invalidates. */
    data object Delete : EditorIntent

    /** Invert a supply item’s checked state. */
    data class Toggle(
        val form: EntryForm,
    ) : EditorIntent

    /** Set the agreed option for a current plan question. */
    data class Decide(
        val key: QuestionKey,
        val option: AnswerOption,
    ) : EditorIntent

    /** Begin the first private turn for the selected household members, in household order. */
    data class StartWith(
        val participants: List<Member>,
        val questions: List<Question>,
    ) : EditorIntent

    /** Open the most recent completed rehearsal. */
    data object Review : EditorIntent

    /** Show the household’s readiness score. */
    data object Readiness : EditorIntent
}

/** Updates the local form or requests a plan operation. Saving an entry prunes obsolete decisions. */
fun reduce(
    state: Screen.Editor,
    intent: EditorIntent,
): Reduction<Screen.Editor, Effect> {
    val effect =
        when (intent) {
            is EditorIntent.Open -> Effect.Push(Screen.Editor(section = intent.section))
            is EditorIntent.Edit -> Effect.Push(state.copy(form = intent.form))
            is EditorIntent.Change -> return Reduction(state.copy(form = state.form?.let(intent::applyTo)))
            EditorIntent.Save, EditorIntent.Delete -> {
                val form = state.form ?: return Reduction(state)
                val section = state.section ?: return Reduction(state)
                val delete = intent == EditorIntent.Delete
                if (section == Section.DECISIONS ||
                    (delete && form.id == null) ||
                    (!delete && form.name.isBlank())
                ) {
                    return Reduction(state)
                }
                Effect.SaveEntry(section, form, delete, Effect.Back)
            }
            is EditorIntent.Toggle ->
                Effect.SaveEntry(
                    Section.SUPPLIES,
                    intent.form.copy(checked = !intent.form.checked),
                )
            is EditorIntent.Decide -> Effect.Resolve(intent.key, intent.option.ref)
            is EditorIntent.StartWith -> {
                if (intent.participants.isEmpty() || intent.questions.isEmpty()) return Reduction(state)
                Effect.Push(Screen.Drill(intent.participants, intent.questions))
            }
            EditorIntent.Review -> Effect.Review
            EditorIntent.Readiness -> Effect.OpenDashboard
        }
    return Reduction(state, effect)
}
