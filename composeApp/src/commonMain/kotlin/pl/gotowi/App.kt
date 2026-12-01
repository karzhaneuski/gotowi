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
import pl.gotowi.app.AppStore
import pl.gotowi.app.Screen
import pl.gotowi.ui.Action
import pl.gotowi.ui.Masthead
import pl.gotowi.ui.Paper
import pl.gotowi.ui.Title
import pl.gotowi.ui.editor.EditorPage
import pl.gotowi.ui.editor.reduce
import pl.gotowi.ui.guideColors
import pl.gotowi.ui.onboarding.WelcomePage
import pl.gotowi.ui.onboarding.reduce
import pl.gotowi.ui.overview.CardIntent
import pl.gotowi.ui.overview.DashboardPage
import pl.gotowi.ui.overview.PlanCardPage
import pl.gotowi.ui.overview.reduce
import pl.gotowi.ui.rehearsal.DrillPage
import pl.gotowi.ui.rehearsal.RevealPage
import pl.gotowi.ui.rehearsal.reduce

@Composable
fun App(store: AppStore) {
    val page = store.screen
    MaterialTheme(colorScheme = guideColors) {
        Scaffold { insets ->
            val background = if (page is Screen.Card) Color.White else Paper
            Column(Modifier.fillMaxSize().background(background).padding(insets)) {
                val demoHome = store.demo && page is Screen.Editor && page.section == null
                val label =
                    when {
                        page is Screen.Drill -> "End rehearsal"
                        demoHome -> "Exit demo"
                        else -> "Back"
                    }
                val back: (() -> Unit)? =
                    when {
                        page is Screen.Card -> {
                            { store.reduce(page, CardIntent.BACK) }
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
    store: AppStore,
    page: Screen,
) {
    when (page) {
        Screen.Loading ->
            if (store.error == null) {
                CircularProgressIndicator()
            } else {
                Title("Could not open your plan")
                Text(store.error.orEmpty())
                Action("Try again", primary = true) { store.open(store.demo) }
                if (store.demo) Action("Leave demo") { store.open(false) }
                if (store.unreadable) ResetAction(store)
            }
        is Screen.Welcome -> WelcomePage(page) { store.reduce(page, it) }
        is Screen.Editor ->
            EditorPage(
                page,
                store.plan,
                remember(store.plan) { store.services.engine.questionsFor(store.plan) },
                store.demo,
            ) {
                store.reduce(page, it)
            }
        is Screen.Drill -> DrillPage(page, store.plan.household.members) { store.reduce(page, it) }
        is Screen.Reveal ->
            RevealPage(page, store.plan, remember(store.plan) { store.services.engine.questionsFor(store.plan) }) {
                store.reduce(page, it)
            }
        is Screen.Dashboard -> DashboardPage(page, store.plan) { store.reduce(page, it) }
        is Screen.Card -> PlanCardPage(page, store.plan)
    }
}

@Composable
private fun StoreDialogs(store: AppStore) {
    if (store.confirmExit) {
        AlertDialog(
            onDismissRequest = { store.exitDrill(false) },
            title = { Text("End this rehearsal?") },
            text = { Text("Answers from this unfinished rehearsal will be discarded.") },
            confirmButton = { TextButton({ store.exitDrill(true) }) { Text("End rehearsal") } },
            dismissButton = { TextButton({ store.exitDrill(false) }) { Text("Continue") } },
        )
    }
    if (store.error != null && store.screen != Screen.Loading) {
        AlertDialog(
            onDismissRequest = store::dismissError,
            title = { Text("Could not save your plan") },
            text = { Text(store.error.orEmpty()) },
            confirmButton = { TextButton(store::dismissError) { Text("Return to edit") } },
        )
    }
}

@Composable
private fun ResetAction(store: AppStore) {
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
                    store.resetUnreadable()
                }) { Text("Delete plan") }
            },
            dismissButton = { TextButton({ confirm = false }) { Text("Keep file") } },
        )
    }
}
