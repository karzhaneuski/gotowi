package pl.gotowi.ui.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.readiness.ScoreComponentKind
import pl.gotowi.ui.Action
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Line
import pl.gotowi.ui.Panel
import pl.gotowi.ui.Pine
import pl.gotowi.ui.SectionTitle
import pl.gotowi.ui.Title
import pl.gotowi.ui.cardLabel
import pl.gotowi.ui.corners
import pl.gotowi.ui.described

private fun ScoreComponentKind.label() =
    when (this) {
        ScoreComponentKind.PLAN_COMPLETENESS -> "Plan completeness"
        ScoreComponentKind.LAST_REHEARSAL_RESULT -> "Last rehearsal result"
        ScoreComponentKind.REHEARSAL_RECENCY -> "Rehearsal recency"
        ScoreComponentKind.SUPPLIES -> "Supplies ready"
    }

@Composable
fun DashboardPage(
    state: Screen.Dashboard,
    plan: Plan,
    send: (DashboardIntent) -> Unit,
) {
    Caption(plan.household.name)
    Title("Readiness")
    Surface(color = Pine, contentColor = Color.White, shape = corners, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("Household score")
            Text("${state.score.total} / ${state.score.max}", style = MaterialTheme.typography.displayMedium)
            Text(
                when (state.daysSince) {
                    null -> "No rehearsal completed yet"
                    0L -> "Last rehearsed today"
                    1L -> "Last rehearsed yesterday"
                    else -> "Last rehearsed ${state.daysSince} days ago"
                },
            )
        }
    }
    SectionTitle("Score breakdown")
    Panel {
        for (part in state.score.components) {
            val label = part.kind.label()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f))
                Text("${part.earned} / ${part.max}", fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                trackColor = MaterialTheme.colorScheme.primaryContainer,
                progress = { part.earned.toFloat() / part.max },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).described(label),
            )
        }
    }
    Action("Open plan card", primary = true) { send(DashboardIntent.OPEN_CARD) }
    Action("Edit plan") { send(DashboardIntent.EDIT_PLAN) }
}

@Composable
fun PlanCardPage(
    state: Screen.Card,
    plan: Plan,
) {
    Caption("Household plan card")
    Title(plan.household.name)
    val latest = plan.rehearsals.maxOfOrNull { it.performedAt }
    if (latest == null) {
        Caption("Last rehearsed: Not yet")
    } else {
        val dates = rehearsalDates(latest)
        Column {
            Caption("Last rehearsed: ${dates.last}")
            Caption("Rehearse again by: ${dates.next}")
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle("Agreed actions")
        if (state.questions.isEmpty()) Caption("Add places, contacts or responsibilities in the plan editor.")
        for (question in state.questions) {
            val ref = plan.decisions.firstOrNull { it.question == question.key }?.option
            val option = question.options.firstOrNull { it.ref == ref }
            val directions =
                if (ref is OptionRef.PlaceOption) {
                    plan.places
                        .firstOrNull {
                            it.id == ref.id
                        }?.details
                } else {
                    null
                }
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(question.cardLabel(), Modifier.weight(1f))
                Column(Modifier.weight(1.2f)) {
                    Text(option?.label ?: "Undecided", fontWeight = FontWeight.SemiBold)
                    if (!directions.isNullOrBlank()) Caption(directions)
                }
            }
            HorizontalDivider(color = Line)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SectionTitle("People & contacts")
        for (member in plan.household.members) PhoneLine(member.name, member.phone)
        for (contact in plan.contacts) PhoneLine(contact.name, contact.phone)
        if (plan.household.members.isEmpty() && plan.contacts.isEmpty()) Caption("No phone numbers added.")
        if (plan.household.pets.isNotEmpty()) Caption("Pets · " + plan.household.pets.joinToString { it.name })
    }
}

@Composable
private fun PhoneLine(
    name: String,
    phone: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(name, Modifier.weight(1f))
        Text(phone.ifBlank { "No number" }, Modifier.weight(1.2f), color = Pine)
    }
}
