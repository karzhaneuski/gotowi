package pl.gotowi.ui.overview

import pl.gotowi.app.AppStore
import pl.gotowi.app.Screen

enum class DashboardIntent { OPEN_CARD, EDIT_PLAN }

fun AppStore.reduce(
    state: Screen.Dashboard,
    intent: DashboardIntent,
) {
    if (!accept(state)) return
    when (intent) {
        DashboardIntent.OPEN_CARD -> push(Screen.Card(services.engine.questionsFor(plan)))
        DashboardIntent.EDIT_PLAN -> pop()
    }
}

enum class CardIntent { BACK }

fun AppStore.reduce(
    state: Screen.Card,
    intent: CardIntent,
) {
    if (accept(state) && intent == CardIntent.BACK) pop()
}
