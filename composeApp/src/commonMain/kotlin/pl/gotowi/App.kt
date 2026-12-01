package pl.gotowi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pl.gotowi.app.AppStores
import pl.gotowi.app.Screen
import pl.gotowi.ui.Action
import pl.gotowi.ui.Masthead
import pl.gotowi.ui.Paper
import pl.gotowi.ui.Title
import pl.gotowi.ui.editor.EditorPage
import pl.gotowi.ui.guideColors
import pl.gotowi.ui.onboarding.WelcomePage
import pl.gotowi.ui.overview.CardIntent
import pl.gotowi.ui.overview.DashboardPage
import pl.gotowi.ui.overview.PlanCardPage
import pl.gotowi.ui.rehearsal.DrillIntent
import pl.gotowi.ui.rehearsal.DrillPage
import pl.gotowi.ui.rehearsal.RevealPage
import pl.gotowi.ui.rehearsal.visibleTurn

@Composable
fun App(store: AppStores) {
    val page = store.navigator.screen
    MaterialTheme(colorScheme = guideColors) {
        Scaffold { insets ->
            val background = if (page is Screen.Card) Color.White else Paper
            Column(Modifier.fillMaxSize().background(background).padding(insets)) {
                val demoHome = store.session.demo && page is Screen.Editor && page.section == null
                val label =
                    when {
                        page is Screen.Drill -> "End rehearsal"
                        demoHome -> "Exit demo"
                        else -> "Back"
                    }
                val back: (() -> Unit)? =
                    when {
                        page is Screen.Card -> {
                            { store.card.send(page, CardIntent.BACK) }
                        }
                        store.canBack && page != Screen.Loading -> store::back
                        else -> null
                    }
                Masthead(back, label)
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    key(page.scrollKey()) {
                        Column(
                            modifier =
                                Modifier
                                    .widthIn(
                                        max = 620.dp,
                                    ).fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(if (page is Screen.Card) 10.dp else 14.dp),
                        ) {
                            ScreenContent(store, page)
                        }
                    }
                }
            }
        }
        StoreDialogs(store)
    }
}

private fun Screen.scrollKey(): Any =
    when (this) {
        is Screen.Welcome -> creating
        is Screen.Editor -> section to (form != null)
        is Screen.Drill -> Triple(memberIndex, questionIndex, handoff)
        is Screen.Reveal -> index
        else -> this
    }

@Composable
private fun ScreenContent(
    store: AppStores,
    page: Screen,
) {
    when (page) {
        Screen.Loading ->
            if (store.session.error == null) {
                CircularProgressIndicator()
            } else {
                Title("Could not open your plan")
                Text(
                    store.session.error
                        ?.message
                        .orEmpty(),
                )
                Action("Try again", primary = true) { store.session.open(store.session.demo) }
                if (store.session.demo) Action("Leave demo") { store.session.open(false) }
                if (store.session.error?.canReset == true) ResetAction(store)
            }
        is Screen.Welcome -> WelcomePage(page) { store.welcome.send(page, it) }
        is Screen.Editor ->
            EditorPage(
                page,
                store.session.plan,
                remember(store.session.plan) { store.services.engine.questionsFor(store.session.plan) },
                store.session.demo,
            ) {
                store.editor.send(page, it)
            }
        is Screen.Drill -> DrillPage(page.visibleTurn()) { store.drill.send(page, it) }
        is Screen.Reveal ->
            RevealPage(page, store.session.plan, page.questions) {
                store.reveal.send(page, it)
            }
        is Screen.Dashboard -> DashboardPage(page, store.session.plan) { store.dashboard.send(page, it) }
        is Screen.Card -> PlanCardPage(page, store.session.plan)
    }
}

@Composable
private fun StoreDialogs(store: AppStores) {
    val drill = store.navigator.screen as? Screen.Drill
    if (drill?.confirmingEnd == true) {
        AlertDialog(
            onDismissRequest = { store.drill.send(drill, DrillIntent.Continue) },
            title = { Text("End this rehearsal?") },
            text = { Text("Answers from this unfinished rehearsal will be discarded.") },
            confirmButton = {
                TextButton(
                    { store.drill.send(drill, DrillIntent.ConfirmEnd) },
                ) { Text("End rehearsal") }
            },
            dismissButton = { TextButton({ store.drill.send(drill, DrillIntent.Continue) }) { Text("Continue") } },
        )
    }
    if (store.session.error != null && store.navigator.screen != Screen.Loading) {
        AlertDialog(
            onDismissRequest = store.session::dismissError,
            title = { Text("Could not save your plan") },
            text = {
                Text(
                    store.session.error
                        ?.message
                        .orEmpty(),
                )
            },
            confirmButton = { TextButton(store.session::dismissError) { Text("Return to edit") } },
        )
    }
}

@Composable
private fun ResetAction(store: AppStores) {
    var confirm by remember { mutableStateOf(false) }
    Action("Reset unreadable plan") { confirm = true }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete this saved plan?") },
            text = { Text("This permanently removes the unreadable file so you can start again.") },
            confirmButton = {
                TextButton({
                    confirm = false
                    store.session.resetUnreadable()
                }) { Text("Delete plan") }
            },
            dismissButton = { TextButton({ confirm = false }) { Text("Keep file") } },
        )
    }
}
