package pl.gotowi.ui.editor

import pl.gotowi.app.AppStore
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.AnswerOption
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionKey

sealed interface EditorIntent {
    data class Open(
        val section: Section,
    ) : EditorIntent

    data class Edit(
        val form: EntryForm,
    ) : EditorIntent

    data class Change(
        val form: EntryForm,
    ) : EditorIntent

    data object Save : EditorIntent

    data object Delete : EditorIntent

    data class Toggle(
        val form: EntryForm,
    ) : EditorIntent

    data class Decide(
        val key: QuestionKey,
        val option: AnswerOption,
    ) : EditorIntent

    data object Drill : EditorIntent

    data object Review : EditorIntent

    data object Readiness : EditorIntent
}

fun AppStore.reduce(
    state: Screen.Editor,
    intent: EditorIntent,
) {
    if (!accept(state)) return
    when (intent) {
        is EditorIntent.Open -> push(Screen.Editor(section = intent.section))
        is EditorIntent.Edit -> push(state.copy(form = intent.form))
        is EditorIntent.Change -> replace(state.copy(form = intent.form))
        EditorIntent.Save, EditorIntent.Delete -> {
            val form = state.form ?: return
            val section = state.section ?: return
            if (intent == EditorIntent.Save && form.name.isBlank()) return
            val updated = plan.applyEntry(section, form, delete = intent == EditorIntent.Delete)
            val questions = services.engine.questionsFor(updated).associateBy { it.key }
            val decisions =
                updated.decisions.filter { decision ->
                    questions[decision.question]?.options?.any { it.ref == decision.option } == true
                }
            save(updated.copy(decisions = decisions)) { pop() }
        }
        is EditorIntent.Toggle ->
            save(
                plan.applyEntry(Section.SUPPLIES, intent.form.copy(checked = !intent.form.checked)),
            ) {}
        is EditorIntent.Decide -> resolveOption(intent.key, intent.option) {}
        EditorIntent.Drill -> {
            val questions = services.engine.questionsFor(plan)
            if (questions.isNotEmpty() && plan.household.members.isNotEmpty()) push(Screen.Drill(questions))
        }
        EditorIntent.Review ->
            if (plan.rehearsals
                    .lastOrNull()
                    ?.outcomes
                    ?.isNotEmpty() == true
            ) {
                push(Screen.Reveal())
            }
        EditorIntent.Readiness -> dashboard()
    }
}

internal fun AppStore.resolveOption(
    key: QuestionKey,
    selection: AnswerOption,
    saved: () -> Unit,
) {
    val question: Question = services.engine.questionsFor(plan).firstOrNull { it.key == key } ?: return
    val option = question.options.firstOrNull { it.ref == selection.ref } ?: return
    save(services.engine.resolve(plan, question.key, option.ref), saved)
}
