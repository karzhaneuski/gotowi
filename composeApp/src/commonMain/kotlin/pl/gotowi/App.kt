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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.app.AppStores
import pl.gotowi.app.Effect
import pl.gotowi.app.Screen
import pl.gotowi.resources.Res
import pl.gotowi.resources.continue_rehearsal
import pl.gotowi.resources.end_rehearsal_text
import pl.gotowi.resources.end_rehearsal_title
import pl.gotowi.resources.error_damaged
import pl.gotowi.resources.error_language
import pl.gotowi.resources.error_open
import pl.gotowi.resources.error_reset
import pl.gotowi.resources.error_save
import pl.gotowi.resources.language_save_failed_title
import pl.gotowi.resources.language_switch_description
import pl.gotowi.resources.language_switch_label
import pl.gotowi.resources.language_switch_tag
import pl.gotowi.resources.leave_demo
import pl.gotowi.resources.nav_back
import pl.gotowi.resources.nav_end_rehearsal
import pl.gotowi.resources.nav_exit_demo
import pl.gotowi.resources.open_failed_title
import pl.gotowi.resources.reset_confirm
import pl.gotowi.resources.reset_keep
import pl.gotowi.resources.reset_text
import pl.gotowi.resources.reset_title
import pl.gotowi.resources.reset_unreadable
import pl.gotowi.resources.return_to_edit
import pl.gotowi.resources.save_failed_title
import pl.gotowi.resources.try_again
import pl.gotowi.ui.Action
import pl.gotowi.ui.LocalAppLocale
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
    if (store.navigator.screen == Screen.Loading && store.session.error == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    CompositionLocalProvider(LocalAppLocale provides store.session.language) {
        key(store.session.language) { AppContent(store) }
    }
}

@Composable
private fun AppContent(store: AppStores) {
    val page = store.navigator.screen
    MaterialTheme(colorScheme = guideColors) {
        Scaffold { insets ->
            val background = if (page is Screen.Card) Color.White else Paper
            Column(Modifier.fillMaxSize().background(background).padding(insets)) {
                val demoHome = store.session.demo && page is Screen.Editor && page.section == null
                val label =
                    stringResource(
                        when {
                            page is Screen.Drill -> Res.string.nav_end_rehearsal
                            demoHome -> Res.string.nav_exit_demo
                            else -> Res.string.nav_back
                        },
                    )
                val back: (() -> Unit)? =
                    when {
                        page is Screen.Card -> {
                            { store.card.send(page, CardIntent.BACK) }
                        }
                        store.canBack && page != Screen.Loading -> store::back
                        else -> null
                    }
                Masthead(back, label) {
                    LanguageSwitch(!store.session.busy && store.session.error == null, store.session::chooseLanguage)
                }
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
        Screen.Loading -> {
            Title(stringResource(Res.string.open_failed_title))
            store.session.error?.let { Text(it.problem.message()) }
            Action(stringResource(Res.string.try_again), primary = true) { store.session.retryOpen() }
            if (store.session.demo) Action(stringResource(Res.string.leave_demo)) { store.session.open(false) }
            if (store.session.error?.canReset == true) ResetAction(store)
        }
        is Screen.Welcome -> {
            if (page.creating) {
                WelcomePage(page, store.welcome.formInput(page))
            } else {
                WelcomePage(page) { store.welcome.send(page, it) }
            }
        }
        is Screen.Editor ->
            EditorPage(
                page,
                store.session.plan,
                remember(store.session.plan) { store.services.engine.questionsFor(store.session.plan) },
                store.session.demo,
                store.editor.formInput(page),
            )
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
            title = { Text(stringResource(Res.string.end_rehearsal_title)) },
            text = { Text(stringResource(Res.string.end_rehearsal_text)) },
            confirmButton = {
                TextButton(
                    { store.drill.send(drill, DrillIntent.ConfirmEnd) },
                ) { Text(stringResource(Res.string.nav_end_rehearsal)) }
            },
            dismissButton = {
                TextButton(
                    { store.drill.send(drill, DrillIntent.Continue) },
                ) { Text(stringResource(Res.string.continue_rehearsal)) }
            },
        )
    }
    val error = store.session.error
    if (error != null && store.navigator.screen != Screen.Loading) {
        val title =
            when (error.problem) {
                Effect.Problem.LANGUAGE -> Res.string.language_save_failed_title
                else -> Res.string.save_failed_title
            }
        AlertDialog(
            onDismissRequest = store.session::dismissError,
            title = { Text(stringResource(title)) },
            text = { Text(error.problem.message()) },
            confirmButton = {
                TextButton(
                    store.session::dismissError,
                ) { Text(stringResource(Res.string.return_to_edit)) }
            },
        )
    }
}

@Composable
private fun ResetAction(store: AppStores) {
    var confirm by remember { mutableStateOf(false) }
    Action(stringResource(Res.string.reset_unreadable)) { confirm = true }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(Res.string.reset_title)) },
            text = { Text(stringResource(Res.string.reset_text)) },
            confirmButton = {
                TextButton({
                    confirm = false
                    store.session.resetUnreadable()
                }) { Text(stringResource(Res.string.reset_confirm)) }
            },
            dismissButton = { TextButton({ confirm = false }) { Text(stringResource(Res.string.reset_keep)) } },
        )
    }
}

@Composable
private fun Effect.Problem.message(): String =
    stringResource(
        when (this) {
            Effect.Problem.LANGUAGE -> Res.string.error_language
            Effect.Problem.OPEN -> Res.string.error_open
            Effect.Problem.SAVE -> Res.string.error_save
            Effect.Problem.RESET -> Res.string.error_reset
            Effect.Problem.DAMAGED -> Res.string.error_damaged
        },
    )

/** Shows the other language (PL in English, EN in Polish); the tag comes from the active resources. */
@Composable
private fun LanguageSwitch(
    enabled: Boolean,
    switch: (String) -> Unit,
) {
    val tag = stringResource(Res.string.language_switch_tag)
    val description = stringResource(Res.string.language_switch_description)
    TextButton({ switch(tag) }, Modifier.semantics { contentDescription = description }, enabled = enabled) {
        Text(stringResource(Res.string.language_switch_label))
    }
}
