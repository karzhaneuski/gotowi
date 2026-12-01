package pl.gotowi.app

import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.ui.editor.EntryForm
import pl.gotowi.ui.editor.Section

/** A reducer returns the next local state and an optional command for the application. */
data class Reduction<S, out E>(
    val state: S,
    val effect: E? = null,
)

sealed interface Effect {
    data class Push(
        val screen: Screen,
    ) : Effect

    data class Replace(
        val screen: Screen,
    ) : Effect

    data object Back : Effect

    data object OpenDemo : Effect

    data object OpenDashboard : Effect

    data object OpenCard : Effect

    data object Review : Effect

    data class RestartDrill(
        val drill: Screen.Drill,
    ) : Effect

    data class SavePlan(
        val plan: Plan,
        val onSuccess: Effect,
    ) : Effect

    /** Apply the edit and prune through PlanRepository before completing navigation. */
    data class SaveEntry(
        val section: Section,
        val form: EntryForm,
        val delete: Boolean = false,
        val onSuccess: Effect? = null,
    ) : Effect

    data class Resolve(
        val key: QuestionKey,
        val option: OptionRef,
        val onSuccess: Effect? = null,
    ) : Effect

    data class FinishDrill(
        val participants: List<MemberId>,
        val answers: List<MemberAnswer>,
    ) : Effect

    /** A storage problem shown to the user; the UI chooses the localized wording. */
    data class ShowError(
        val problem: Problem,
        val canReset: Boolean = false,
    ) : Effect

    enum class Problem { OPEN, SAVE, RESET, DAMAGED, LANGUAGE }
}
