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
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.readiness.ScoreComponentKind
import pl.gotowi.resources.Res
import pl.gotowi.resources.agreed_actions
import pl.gotowi.resources.card_caption
import pl.gotowi.resources.card_empty
import pl.gotowi.resources.edit_plan
import pl.gotowi.resources.household_score
import pl.gotowi.resources.last_rehearsed_never
import pl.gotowi.resources.last_rehearsed_on
import pl.gotowi.resources.no_number
import pl.gotowi.resources.no_phones
import pl.gotowi.resources.no_rehearsal_yet
import pl.gotowi.resources.open_card
import pl.gotowi.resources.people_contacts
import pl.gotowi.resources.pets_list
import pl.gotowi.resources.readiness_title
import pl.gotowi.resources.rehearse_by
import pl.gotowi.resources.rehearsed_days_ago
import pl.gotowi.resources.rehearsed_today
import pl.gotowi.resources.rehearsed_yesterday
import pl.gotowi.resources.score_breakdown
import pl.gotowi.resources.score_last_result
import pl.gotowi.resources.score_plan_completeness
import pl.gotowi.resources.score_recency
import pl.gotowi.resources.score_supplies
import pl.gotowi.resources.undecided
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

@Composable
private fun ScoreComponentKind.label(): String =
    stringResource(
        when (this) {
            ScoreComponentKind.PLAN_COMPLETENESS -> Res.string.score_plan_completeness
            ScoreComponentKind.LAST_REHEARSAL_RESULT -> Res.string.score_last_result
            ScoreComponentKind.REHEARSAL_RECENCY -> Res.string.score_recency
            ScoreComponentKind.SUPPLIES -> Res.string.score_supplies
        },
    )

@Composable
private fun lastRehearsed(daysSince: Long?): String =
    when (daysSince) {
        null -> stringResource(Res.string.no_rehearsal_yet)
        0L -> stringResource(Res.string.rehearsed_today)
        1L -> stringResource(Res.string.rehearsed_yesterday)
        else -> {
            val days = daysSince.toInt()
            pluralStringResource(Res.plurals.rehearsed_days_ago, days, days)
        }
    }

@Composable
fun DashboardPage(
    state: Screen.Dashboard,
    plan: Plan,
    send: (DashboardIntent) -> Unit,
) {
    Caption(plan.household.name)
    Title(stringResource(Res.string.readiness_title))
    Surface(color = Pine, contentColor = Color.White, shape = corners, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text(stringResource(Res.string.household_score))
            Text("${state.score.total} / ${state.score.max}", style = MaterialTheme.typography.displayMedium)
            Text(lastRehearsed(state.daysSince))
        }
    }
    SectionTitle(stringResource(Res.string.score_breakdown))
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
    Action(stringResource(Res.string.open_card), primary = true) { send(DashboardIntent.OPEN_CARD) }
    Action(stringResource(Res.string.edit_plan)) { send(DashboardIntent.EDIT_PLAN) }
}

@Composable
fun PlanCardPage(
    state: Screen.Card,
    plan: Plan,
) {
    Caption(stringResource(Res.string.card_caption))
    Title(plan.household.name)
    val latest = plan.rehearsals.maxOfOrNull { it.performedAt }
    if (latest == null) {
        Caption(stringResource(Res.string.last_rehearsed_never))
    } else {
        val dates = rehearsalDates(latest)
        Column {
            Caption(stringResource(Res.string.last_rehearsed_on, dates.last))
            Caption(stringResource(Res.string.rehearse_by, dates.next))
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(Res.string.agreed_actions))
        if (state.questions.isEmpty()) Caption(stringResource(Res.string.card_empty))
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
                    Text(option?.label ?: stringResource(Res.string.undecided), fontWeight = FontWeight.SemiBold)
                    if (!directions.isNullOrBlank()) Caption(directions)
                }
            }
            HorizontalDivider(color = Line)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SectionTitle(stringResource(Res.string.people_contacts))
        for (member in plan.household.members) PhoneLine(member.name, member.phone)
        for (contact in plan.contacts) PhoneLine(contact.name, contact.phone)
        if (plan.household.members.isEmpty() && plan.contacts.isEmpty()) Caption(stringResource(Res.string.no_phones))
        if (plan.household.pets.isNotEmpty()) {
            Caption(
                stringResource(
                    Res.string.pets_list,
                    plan.household.pets
                        .joinToString {
                            it.name
                        },
                ),
            )
        }
    }
}

@Composable
private fun PhoneLine(
    name: String,
    phone: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(name, Modifier.weight(1f))
        Text(phone.ifBlank { stringResource(Res.string.no_number) }, Modifier.weight(1.2f), color = Pine)
    }
}
