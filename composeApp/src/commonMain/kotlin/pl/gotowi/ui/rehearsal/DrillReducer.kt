package pl.gotowi.ui.rehearsal

import pl.gotowi.app.Effect
import pl.gotowi.app.Reduction
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.AnswerOption
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.Question

/** Private turn input and the two-step action for ending an unfinished rehearsal. */
sealed interface DrillIntent {
    /** Begin answering after the named member receives the device. */
    data object Ready : DrillIntent

    /** Answer the visible question with one of its offered options. */
    data class Choose(
        val option: AnswerOption,
    ) : DrillIntent

    /** Record an explicit unknown answer. */
    data object DontKnow : DrillIntent

    /** Ask for confirmation before discarding this rehearsal. */
    data object End : DrillIntent

    /** Return to the editor and discard the unfinished rehearsal. */
    data object ConfirmEnd : DrillIntent

    /** Dismiss the confirmation and resume the same turn. */
    data object Continue : DrillIntent
}

/** Exactly the information the next person may see. Neither presentation exposes stored answers. */
sealed interface Turn {
    data class Handoff(
        val name: String,
        val number: Int,
        val total: Int,
    ) : Turn

    data class Answering(
        val name: String,
        val question: Question,
        val number: Int,
        val total: Int,
    ) : Turn
}

fun Screen.Drill.visibleTurn(): Turn {
    val name = members[memberIndex].name
    return if (handoff) {
        Turn.Handoff(name, memberIndex + 1, members.size)
    } else {
        Turn.Answering(name, questions[questionIndex], questionIndex + 1, questions.size)
    }
}

/** Advances one private turn. Evaluation and persistence happen only after the final answer. */
fun reduce(
    state: Screen.Drill,
    intent: DrillIntent,
): Reduction<Screen.Drill, Effect> {
    if (state.confirmingEnd) {
        return when (intent) {
            DrillIntent.ConfirmEnd -> Reduction(state, Effect.Back)
            DrillIntent.Continue -> Reduction(state.copy(confirmingEnd = false))
            else -> Reduction(state)
        }
    }
    if (intent == DrillIntent.End) return Reduction(state.copy(confirmingEnd = true))
    if (intent == DrillIntent.Ready) return Reduction(state.copy(handoff = false))
    if (state.handoff) return Reduction(state)
    val question = state.questions[state.questionIndex]
    val answer =
        when (intent) {
            DrillIntent.DontKnow -> Answer.DontKnow
            is DrillIntent.Choose -> {
                val option = question.options.firstOrNull { it == intent.option } ?: return Reduction(state)
                Answer.Chosen(option.ref)
            }
            else -> return Reduction(state)
        }
    val answers = state.answers + MemberAnswer(state.members[state.memberIndex].id, question.key, answer)
    return when {
        state.questionIndex < state.questions.lastIndex ->
            Reduction(state.copy(questionIndex = state.questionIndex + 1, answers = answers))
        state.memberIndex < state.members.lastIndex ->
            Reduction(
                state.copy(memberIndex = state.memberIndex + 1, questionIndex = 0, handoff = true, answers = answers),
            )
        else -> Reduction(state, Effect.FinishDrill(state.members.map { it.id }, answers))
    }
}
