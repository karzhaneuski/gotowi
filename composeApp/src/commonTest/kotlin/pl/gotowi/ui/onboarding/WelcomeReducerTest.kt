package pl.gotowi.ui.onboarding

import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.model.MemberRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class WelcomeReducerTest {
    @Test
    fun draftCreationIsDeterministicAndRequiresAHouseholdAndMember() {
        val welcome = Screen.Welcome()
        assertEquals(Effect.OpenDemo, reduce(welcome, WelcomeIntent.Demo).effect)
        val start = reduce(welcome, WelcomeIntent.Start).state
        val add = WelcomeIntent.Add(MemberRole.ADULT, Fixtures.anna.id)
        assertEquals(start, reduce(start, add).state)
        assertNull(reduce(start, WelcomeIntent.Create).effect)
        val named = reduce(start, WelcomeIntent.Name(" Home ")).state
        assertNull(reduce(named, WelcomeIntent.Create).effect)
        val withName = reduce(named, WelcomeIntent.Person(" Anna ")).state
        val withMember = reduce(withName, add).state
        assertEquals(withMember, reduce(withName, add).state)
        val effect = assertIs<Effect.SavePlan>(reduce(withMember, WelcomeIntent.Create).effect)
        assertEquals("Home", effect.plan.household.name)
        assertEquals(
            "Anna",
            effect.plan.household.members
                .single()
                .name,
        )
        assertEquals(Effect.Replace(Screen.Editor()), effect.onSuccess)
        assertNull(reduce(withMember.copy(memberName = "Pending"), WelcomeIntent.Create).effect)
        assertEquals(named, reduce(withMember, WelcomeIntent.Remove(withMember.members.single())).state)
    }
}
