package pl.gotowi.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import pl.gotowi.ui.editor.EditorIntent
import pl.gotowi.ui.editor.reduce
import pl.gotowi.ui.onboarding.WelcomeIntent
import pl.gotowi.ui.onboarding.reduce
import pl.gotowi.ui.overview.CardIntent
import pl.gotowi.ui.overview.DashboardIntent
import pl.gotowi.ui.overview.reduce
import pl.gotowi.ui.rehearsal.DrillIntent
import pl.gotowi.ui.rehearsal.RevealIntent
import pl.gotowi.ui.rehearsal.reduce

/** Wires the typed screen stores to one navigator and one household session. */
class AppStores(
    val services: AppContainer,
    scope: CoroutineScope,
) {
    val navigator = Navigator()

    /** Language chosen with the in-app switch; null follows the system locale. */
    var language by mutableStateOf<String?>(null)
    val session = PlanSession(services, scope, navigator)
    private val handler = EffectHandler(services, session, navigator)
    val welcome = store<Screen.Welcome, WelcomeIntent>(::reduce)
    val editor = store<Screen.Editor, EditorIntent>(::reduce)
    val drill = store<Screen.Drill, DrillIntent>(::reduce)
    val reveal = store<Screen.Reveal, RevealIntent>(::reduce)
    val dashboard = store<Screen.Dashboard, DashboardIntent>(::reduce)
    val card = store<Screen.Card, CardIntent>(::reduce)

    init {
        session.open(false)
    }

    private fun <S : Screen, I> store(reducer: (S, I) -> Reduction<S, Effect>) =
        ScreenStore(navigator, { !session.busy && session.error == null }, reducer, handler::execute)

    val canBack get() = navigator.canPop || session.demo || (navigator.screen as? Screen.Welcome)?.creating == true

    fun back() {
        if (session.busy || session.error != null) return
        val screen = navigator.screen
        when {
            screen is Screen.Drill -> drill.send(screen, DrillIntent.End)
            navigator.canPop -> navigator.pop()
            session.demo -> session.open(false)
            screen is Screen.Welcome -> navigator.replace(Screen.Welcome())
        }
    }
}
