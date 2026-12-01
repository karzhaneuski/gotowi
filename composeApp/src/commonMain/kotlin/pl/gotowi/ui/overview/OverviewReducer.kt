package pl.gotowi.ui.overview

import pl.gotowi.app.Effect
import pl.gotowi.app.Reduction
import pl.gotowi.app.Screen

/** Destinations available from the readiness breakdown. */
enum class DashboardIntent { OPEN_CARD, EDIT_PLAN }

/** Routes a dashboard selection without changing the displayed score. */
fun reduce(
    state: Screen.Dashboard,
    intent: DashboardIntent,
): Reduction<Screen.Dashboard, Effect> =
    Reduction(
        state,
        when (intent) {
            DashboardIntent.OPEN_CARD -> Effect.OpenCard
            DashboardIntent.EDIT_PLAN -> Effect.Back
        },
    )

/** Navigation from the printable plan card. */
enum class CardIntent { BACK, }

/** Returns to the dashboard that opened the card. */
fun reduce(
    state: Screen.Card,
    intent: CardIntent,
): Reduction<Screen.Card, Effect> =
    Reduction(
        state,
        when (intent) {
            CardIntent.BACK -> Effect.Back
        },
    )
