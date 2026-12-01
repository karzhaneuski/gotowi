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
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.Question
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
            Caption(if (demo) "Demo household" else "Household plan")
            Title(plan.household.name)
            val canRehearse = questions.isNotEmpty() && plan.household.members.isNotEmpty()
            var selecting by remember { mutableStateOf(false) }
            Action("Start rehearsal", primary = true, enabled = canRehearse) { selecting = true }
            if (selecting) {
                AttendanceDialog(plan.household.members, dismiss = { selecting = false }) { participants ->
                    selecting = false
                    send(EditorIntent.StartWith(participants, questions))
                }
            }
            if (!canRehearse) Caption("Add a member and a meeting place to start your first rehearsal.")
            if (plan.rehearsals
                    .lastOrNull()
                    ?.outcomes
                    ?.isNotEmpty() == true
            ) {
                Action("Review last rehearsal") { send(EditorIntent.Review) }
            }
            Action("View readiness") { send(EditorIntent.Readiness) }
            SectionTitle("Plan editor")
            Panel {
                for (group in Section.entries) {
                    val summary =
                        when (group) {
                            Section.DECISIONS -> "${plan.decisions.size} agreed"
                            Section.SUPPLIES -> "${plan.supplies.count { it.isChecked }} of ${plan.supplies.size} ready"
                            else -> "${plan.entries(group).size} saved"
                        }
                    ListLink(group.title, summary) { send(EditorIntent.Open(group)) }
                    if (group != Section.entries.last()) HorizontalDivider(color = Line)
                }
            }
        }
        state.form != null -> FormPage(section, state.form, send)
        section == Section.DECISIONS -> DecisionsPage(plan, questions, send)
        else -> {
            Title(section.title)
            Action("Add ${section.singular}", primary = true) { send(EditorIntent.Edit(EntryForm())) }
            val entries = plan.entries(section)
            if (entries.isEmpty()) Caption("No ${section.title.lowercase()} yet.")
            for (entry in entries) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (section == Section.SUPPLIES) {
                        Checkbox(
                            entry.checked,
                            { send(EditorIntent.Toggle(entry)) },
                            Modifier.described("${entry.name} ready"),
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
    Title("Decisions")
    if (questions.isEmpty()) Caption("Add places, contacts or household responsibilities to choose your answers.")
    for (question in questions) {
        Panel {
            Text(question.prompt())
            val current = plan.decisions.firstOrNull { it.question == question.key }?.option
            var expanded by remember(question.key) { mutableStateOf(false) }
            Column {
                TextButton({ expanded = true }) {
                    Text(question.options.firstOrNull { it.ref == current }?.label ?: "Choose an answer")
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
