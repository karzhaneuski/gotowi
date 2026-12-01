package pl.gotowi.ui.rehearsal

import pl.gotowi.app.AppStore
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.AnswerOption
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.ui.editor.resolveOption

sealed interface DrillIntent {
    data object Ready : DrillIntent

    data class Choose(
        val option: AnswerOption,
    ) : DrillIntent

    data object DontKnow : DrillIntent
}

fun AppStore.reduce(
    state: Screen.Drill,
    intent: DrillIntent,
) {
    if (!accept(state)) return
    if (intent == DrillIntent.Ready) {
        if (state.handoff) replace(state.copy(handoff = false))
        return
    }
    if (state.handoff) return
    val question = state.questions[state.questionIndex]
    val members = plan.household.members
    val answer =
        if (intent is DrillIntent.Choose) {
            val option = question.options.firstOrNull { it == intent.option } ?: return
            Answer.Chosen(option.ref)
        } else {
            Answer.DontKnow
        }
    val answers = state.answers + MemberAnswer(members[state.memberIndex].id, question.key, answer)
    when {
        state.questionIndex < state.questions.lastIndex ->
            replace(state.copy(questionIndex = state.questionIndex + 1, answers = answers))
        state.memberIndex < members.lastIndex ->
            replace(Screen.Drill(state.questions, memberIndex = state.memberIndex + 1, answers = answers))
        else -> {
            val result = services.engine.evaluate(plan, members.map { it.id }, answers, services.clock.now())
            save(plan.copy(rehearsals = plan.rehearsals + result)) { replace(Screen.Reveal()) }
        }
    }
}

sealed interface RevealIntent {
    data class Show(
        val index: Int,
    ) : RevealIntent

    data class Agree(
        val option: AnswerOption,
    ) : RevealIntent

    data object Readiness : RevealIntent
}

fun AppStore.reduce(
    state: Screen.Reveal,
    intent: RevealIntent,
) {
    if (!accept(state)) return
    val outcomes = plan.rehearsals.last().outcomes
    when (intent) {
        is RevealIntent.Show -> if (intent.index in outcomes.indices) replace(state.copy(index = intent.index))
        is RevealIntent.Agree -> {
            val key = outcomes[state.index].question
            resolveOption(key, intent.option) { replace(state.copy(saved = state.saved + key)) }
        }
        RevealIntent.Readiness -> dashboard()
    }
}
