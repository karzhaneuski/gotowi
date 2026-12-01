package pl.gotowi.ui.onboarding

import pl.gotowi.app.Effect
import pl.gotowi.app.Reduction
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Household
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.Plan

/** Onboarding input. New member identities are allocated when the add action is created. */
sealed interface WelcomeIntent {
    /** Open the household creation form. */
    data object Start : WelcomeIntent

    /** Open the independent sample household. */
    data object Demo : WelcomeIntent

    /** Change the household name in the draft. */
    data class Name(
        val value: String,
    ) : WelcomeIntent

    /** Change the pending member name. */
    data class Person(
        val value: String,
    ) : WelcomeIntent

    /** Append the pending member with the supplied stable identity. */
    data class Add(
        val role: MemberRole,
        val id: MemberId,
    ) : WelcomeIntent

    /** Remove a member from the unsaved household. */
    data class Remove(
        val member: Member,
    ) : WelcomeIntent

    /** Persist the completed household and open its editor. */
    data object Create : WelcomeIntent
}

/** Builds a household draft and requests its first save when the draft is complete. */
fun reduce(
    state: Screen.Welcome,
    intent: WelcomeIntent,
): Reduction<Screen.Welcome, Effect> =
    when (intent) {
        WelcomeIntent.Start -> Reduction(state.copy(creating = true))
        WelcomeIntent.Demo -> Reduction(state, Effect.OpenDemo)
        is WelcomeIntent.Name -> Reduction(state.copy(household = intent.value))
        is WelcomeIntent.Person -> Reduction(state.copy(memberName = intent.value))
        is WelcomeIntent.Add ->
            if (state.memberName.isBlank()) {
                Reduction(state)
            } else {
                val member = Member(intent.id, state.memberName.trim(), intent.role)
                Reduction(state.copy(members = state.members + member, memberName = ""))
            }
        is WelcomeIntent.Remove -> Reduction(state.copy(members = state.members - intent.member))
        WelcomeIntent.Create ->
            if (state.household.isBlank() || state.members.isEmpty() || state.memberName.isNotBlank()) {
                Reduction(state)
            } else {
                val plan = Plan(Household(state.household.trim(), state.members))
                Reduction(state, Effect.SavePlan(plan, Effect.Replace(Screen.Editor())))
            }
    }
