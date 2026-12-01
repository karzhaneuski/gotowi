package pl.gotowi.ui.rehearsal

import pl.gotowi.app.Effect
import pl.gotowi.app.Reduction
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.AnswerOption

/** Family review actions for the currently displayed rehearsal outcome. */
sealed interface RevealIntent {
    /** Select an outcome by its position in the completed rehearsal. */
    data class Show(
        val index: Int,
    ) : RevealIntent

    /** Write the selected option as the household’s plan decision. */
    data class Agree(
        val option: AnswerOption,
    ) : RevealIntent

    /** Leave the review and open the readiness breakdown. */
    data object Readiness : RevealIntent
}

/** Changes the visible outcome or requests resolution using a current option for that exact question. */
fun reduce(
    state: Screen.Reveal,
    intent: RevealIntent,
): Reduction<Screen.Reveal, Effect> {
    return when (intent) {
        is RevealIntent.Show ->
            if (intent.index in
                state.outcomes.indices
            ) {
                Reduction(state.copy(index = intent.index))
            } else {
                Reduction(state)
            }
        RevealIntent.Readiness -> Reduction(state, Effect.OpenDashboard)
        is RevealIntent.Agree -> {
            val key = state.outcomes[state.index]
            val question = state.questions.firstOrNull { it.key == key } ?: return Reduction(state)
            val selected = question.options.firstOrNull { it == intent.option } ?: return Reduction(state)
            val saved = Effect.Replace(state.copy(saved = state.saved + key))
            Reduction(state, Effect.Resolve(key, selected.ref, saved))
        }
    }
}
