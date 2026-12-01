package pl.gotowi.ui.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.Question
import pl.gotowi.resources.Res
import pl.gotowi.resources.cannot_rehearse
import pl.gotowi.resources.caption_demo_household
import pl.gotowi.resources.caption_household_plan
import pl.gotowi.resources.choose_answer
import pl.gotowi.resources.decisions_empty
import pl.gotowi.resources.entry_add
import pl.gotowi.resources.plan_editor
import pl.gotowi.resources.review_last
import pl.gotowi.resources.start_rehearsal
import pl.gotowi.resources.summary_agreed
import pl.gotowi.resources.summary_ready
import pl.gotowi.resources.summary_saved
import pl.gotowi.resources.supply_ready
import pl.gotowi.resources.view_readiness
import pl.gotowi.ui.Action
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Line
import pl.gotowi.ui.ListLink
import pl.gotowi.ui.Panel
import pl.gotowi.ui.SectionTitle
import pl.gotowi.ui.Title
import pl.gotowi.ui.described
import pl.gotowi.ui.prompt
import pl.gotowi.ui.rehearsal.AttendanceDialog

@Composable
fun EditorPage(
    state: Screen.Editor,
    plan: Plan,
    questions: List<Question>,
    demo: Boolean,
    send: (EditorIntent) -> Unit,
) {
    val section = state.section
    when {
        section == null -> {
            Caption(stringResource(if (demo) Res.string.caption_demo_household else Res.string.caption_household_plan))
            Title(plan.household.name)
            val canRehearse = questions.isNotEmpty() && plan.household.members.isNotEmpty()
            var selecting by remember { mutableStateOf(false) }
            Action(
                stringResource(Res.string.start_rehearsal),
                primary = true,
                enabled = canRehearse,
            ) { selecting = true }
            if (selecting) {
                AttendanceDialog(plan.household.members, dismiss = { selecting = false }) { participants ->
                    selecting = false
                    send(EditorIntent.StartWith(participants, questions))
                }
            }
            if (!canRehearse) Caption(stringResource(Res.string.cannot_rehearse))
            if (plan.rehearsals
                    .lastOrNull()
                    ?.outcomes
                    ?.isNotEmpty() == true
            ) {
                Action(stringResource(Res.string.review_last)) { send(EditorIntent.Review) }
            }
            Action(stringResource(Res.string.view_readiness)) { send(EditorIntent.Readiness) }
            SectionTitle(stringResource(Res.string.plan_editor))
            Panel {
                for (group in Section.entries) {
                    val summary =
                        when (group) {
                            Section.DECISIONS -> stringResource(Res.string.summary_agreed, plan.decisions.size)
                            Section.SUPPLIES ->
                                stringResource(
                                    Res.string.summary_ready,
                                    plan.supplies.count { it.isChecked },
                                    plan.supplies.size,
                                )
                            else -> stringResource(Res.string.summary_saved, plan.entries(group).size)
                        }
                    ListLink(group.title(), summary) { send(EditorIntent.Open(group)) }
                    if (group != Section.entries.last()) HorizontalDivider(color = Line)
                }
            }
        }
        state.form != null -> FormPage(section, state.form, send)
        section == Section.DECISIONS -> DecisionsPage(plan, questions, send)
        else -> {
            Title(section.title())
            Action(
                stringResource(Res.string.entry_add, section.noun()),
                primary = true,
            ) { send(EditorIntent.Edit(EntryForm())) }
            val entries = plan.entries(section)
            if (entries.isEmpty()) Caption(section.emptyText())
            for (entry in entries) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (section == Section.SUPPLIES) {
                        Checkbox(
                            entry.checked,
                            { send(EditorIntent.Toggle(entry)) },
                            Modifier.described(stringResource(Res.string.supply_ready, entry.name)),
                        )
                    }
                    ListLink(entry.name, entry.subtitle(section)) { send(EditorIntent.Edit(entry)) }
                }
                HorizontalDivider(color = Line)
            }
        }
    }
}

@Composable
private fun DecisionsPage(
    plan: Plan,
    questions: List<Question>,
    send: (EditorIntent) -> Unit,
) {
    Title(Section.DECISIONS.title())
    if (questions.isEmpty()) Caption(stringResource(Res.string.decisions_empty))
    for (question in questions) {
        Panel {
            Text(question.prompt())
            val current = plan.decisions.firstOrNull { it.question == question.key }?.option
            var expanded by remember(question.key) { mutableStateOf(false) }
            Column {
                TextButton({ expanded = true }) {
                    Text(
                        question.options.firstOrNull { it.ref == current }?.label
                            ?: stringResource(Res.string.choose_answer),
                    )
                }
                DropdownMenu(expanded, { expanded = false }) {
                    question.options.forEach {
                        DropdownMenuItem(text = { Text(it.label) }, onClick = {
                            expanded = false
                            send(EditorIntent.Decide(question.key, it))
                        })
                    }
                }
            }
        }
    }
}
