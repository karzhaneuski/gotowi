package pl.gotowi.ui.rehearsal

import org.jetbrains.compose.resources.StringResource
import pl.gotowi.app.Effect
import pl.gotowi.app.Reduction
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.AnswerOption
import pl.gotowi.domain.model.Member
import pl.gotowi.resources.Res
import pl.gotowi.resources.next_question
import pl.gotowi.resources.view_readiness

/** Family review actions. Question positions in intents are zero-based. */
sealed interface RevealIntent {
    /** Open the chosen outcome from the summary, or turn the page in question detail. */
    data class Show(
        val index: Int,
    ) : RevealIntent

    /** Resolve the specified outcome using a choice from its own question. */
    data class Agree(
        val option: AnswerOption,
        val index: Int? = null,
    ) : RevealIntent

    /** Return to the list of outcomes. */
    data object Summary : RevealIntent

    /** Start a confirmation rehearsal with the members chosen in the attendance dialog. */
    data class RehearseAgain(
        val participants: List<Member>,
    ) : RevealIntent

    /** Finish reviewing the last question and open the readiness breakdown. */
    data object Readiness : RevealIntent
}

/** Page zero is the summary. Subsequent pages follow the question numbers shown to the family. */
internal val Screen.Reveal.detailIndex: Int? get() = (index - 1).takeIf { it in outcomes.indices }

internal val Screen.Reveal.readyToConfirm: Boolean get() = conflicts.isNotEmpty() && saved.containsAll(conflicts)

internal data class ReviewAction(
    val label: StringResource,
    val intent: RevealIntent,
)

internal fun primaryAction(
    index: Int,
    lastIndex: Int,
): ReviewAction =
    if (index < lastIndex) {
        ReviewAction(Res.string.next_question, RevealIntent.Show(index + 1))
    } else {
        ReviewAction(Res.string.view_readiness, RevealIntent.Readiness)
    }

/** Pushes details above the summary so system Back and the Summary button return to the same list. */
fun reduce(
    state: Screen.Reveal,
    intent: RevealIntent,
): Reduction<Screen.Reveal, Effect> {
    val index = state.detailIndex
    return when (intent) {
        is RevealIntent.Show -> {
            if (intent.index !in state.outcomes.indices) return Reduction(state)
            val detail = state.copy(index = intent.index + 1)
            if (index == null) Reduction(state, Effect.Push(detail)) else Reduction(detail)
        }
        RevealIntent.Summary -> Reduction(state, if (index == null) null else Effect.Back)
        is RevealIntent.RehearseAgain -> {
            if (!state.readyToConfirm || intent.participants.isEmpty()) return Reduction(state)
            Reduction(state, Effect.RestartDrill(Screen.Drill(intent.participants, state.questions)))
        }
        RevealIntent.Readiness -> {
            val effect = if (index == state.outcomes.lastIndex) Effect.OpenDashboard else null
            Reduction(state, effect)
        }
        is RevealIntent.Agree -> {
            val target = intent.index ?: index ?: return Reduction(state)
            if (index != null && target != index) return Reduction(state)
            val key = state.outcomes.getOrNull(target) ?: return Reduction(state)
            val question = state.questions.firstOrNull { it.key == key } ?: return Reduction(state)
            val selected = question.options.firstOrNull { it == intent.option } ?: return Reduction(state)
            val saved = Effect.Replace(state.copy(saved = state.saved + key))
            Reduction(state, Effect.Resolve(key, selected.ref, saved))
        }
    }
}
