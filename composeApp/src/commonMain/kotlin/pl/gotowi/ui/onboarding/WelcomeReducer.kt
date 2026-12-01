package pl.gotowi.ui.onboarding

import pl.gotowi.app.AppStore
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Household
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.Plan
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal fun entryId() = Uuid.random().toString()

sealed interface WelcomeIntent {
    data object Start : WelcomeIntent

    data object Demo : WelcomeIntent

    data class Name(
        val value: String,
    ) : WelcomeIntent

    data class Person(
        val value: String,
    ) : WelcomeIntent

    data class Add(
        val role: MemberRole,
    ) : WelcomeIntent

    data class Remove(
        val member: Member,
    ) : WelcomeIntent

    data object Create : WelcomeIntent
}

fun AppStore.reduce(
    state: Screen.Welcome,
    intent: WelcomeIntent,
) {
    if (!accept(state)) return
    when (intent) {
        WelcomeIntent.Start -> replace(state.copy(creating = true))
        WelcomeIntent.Demo -> open(true)
        is WelcomeIntent.Name -> replace(state.copy(household = intent.value))
        is WelcomeIntent.Person -> replace(state.copy(memberName = intent.value))
        is WelcomeIntent.Add ->
            if (state.memberName.isNotBlank()) {
                val member = Member(MemberId(entryId()), state.memberName.trim(), intent.role)
                replace(state.copy(members = state.members + member, memberName = ""))
            }
        is WelcomeIntent.Remove -> replace(state.copy(members = state.members - intent.member))
        WelcomeIntent.Create ->
            if (state.household.isNotBlank() &&
                state.members.isNotEmpty() &&
                state.memberName.isBlank()
            ) {
                save(Plan(Household(state.household.trim(), state.members))) { replace(Screen.Editor()) }
            }
    }
}
