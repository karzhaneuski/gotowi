package pl.gotowi.ui.overview

import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.domain.readiness.ReadinessScore
import kotlin.test.Test
import kotlin.test.assertEquals

class OverviewReducerTest {
    @Test
    fun dashboardAndCardNavigateWithoutEditingThePlan() {
        val dashboard = Screen.Dashboard(ReadinessScore(emptyList()), null)
        assertEquals(Effect.OpenCard, reduce(dashboard, DashboardIntent.OPEN_CARD).effect)
        assertEquals(Effect.Back, reduce(dashboard, DashboardIntent.EDIT_PLAN).effect)
        assertEquals(Effect.Back, reduce(Screen.Card(emptyList()), CardIntent.BACK).effect)
    }
}
