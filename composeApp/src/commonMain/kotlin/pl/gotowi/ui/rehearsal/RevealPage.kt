package pl.gotowi.ui.rehearsal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.AnswerOption
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionOutcome
import pl.gotowi.resources.Res
import pl.gotowi.resources.agree_title
import pl.gotowi.resources.choose_another
import pl.gotowi.resources.decision_saved
import pl.gotowi.resources.dont_know
import pl.gotowi.resources.former_member
import pl.gotowi.resources.former_plan_option
import pl.gotowi.resources.matches_plan
import pl.gotowi.resources.next
import pl.gotowi.resources.no_current_options
import pl.gotowi.resources.not_rehearsed
import pl.gotowi.resources.plan_updated
import pl.gotowi.resources.previous
import pl.gotowi.resources.rehearse_again
import pl.gotowi.resources.results_caption
import pl.gotowi.resources.review_first
import pl.gotowi.resources.show_fewer
import pl.gotowi.resources.summary
import pl.gotowi.resources.view_readiness
import pl.gotowi.ui.Action
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Panel
import pl.gotowi.ui.Pine
import pl.gotowi.ui.SectionTitle
import pl.gotowi.ui.Title
import pl.gotowi.ui.prompt
import pl.gotowi.ui.subject

@Composable
fun RevealPage(
    state: Screen.Reveal,
    plan: Plan,
    questions: List<Question>,
    send: (RevealIntent) -> Unit,
) {
    val result = plan.rehearsals.last()
    val index = state.detailIndex
    if (index == null) {
        RehearsalSummary(plan.household.name, result.outcomes, questions, send)
        if (state.readyToConfirm) {
            ConfirmationRehearsal(plan.household.members, send)
        } else if (result.outcomes.isNotEmpty()) {
            Action(stringResource(Res.string.review_first), primary = true) { send(RevealIntent.Show(0)) }
        }
        return
    }
    val outcome = result.outcomes[index]
    val question = questions.reviewQuestion(outcome.question)
    val selected = plan.decisions.firstOrNull { it.question == question.key }?.option
    Caption(stringResource(Res.string.results_caption, index + 1, result.outcomes.size))
    Title(question.prompt())
    OutcomeBadge(outcome.type)
    val former = stringResource(Res.string.former_member)
    Panel {
        for (response in outcome.answers) {
            val name = plan.household.members.nameOf(response.memberId, former)
            val chosen = response.answer as? Answer.Chosen
            val label =
                if (chosen == null) {
                    stringResource(Res.string.dont_know)
                } else {
                    question.options.firstOrNull { it.ref == chosen.option }?.label
                        ?: stringResource(Res.string.former_plan_option)
                }
            MemberRow(name, label, matches = chosen != null && chosen.option == selected)
        }
        for (absent in absentMembers(plan.household.members, result.participants)) {
            MemberRow(absent.name, stringResource(Res.string.not_rehearsed), matches = false)
        }
        consequence(outcome, plan.household.members, former)?.let { Text(it.text(question.subject()), color = Pine) }
    }
    if (question.options.isNotEmpty()) {
        SectionTitle(stringResource(Res.string.agree_title))
        PlanChoices(question, outcome, selected) { send(RevealIntent.Agree(it, index)) }
        if (question.key in state.saved) Caption(stringResource(Res.string.decision_saved))
    } else {
        Caption(stringResource(Res.string.no_current_options))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(
            { send(RevealIntent.Show(index - 1)) },
            enabled = index > 0,
        ) { Text(stringResource(Res.string.previous)) }
        TextButton({
            send(RevealIntent.Show(index + 1))
        }, enabled = index < result.outcomes.lastIndex) { Text(stringResource(Res.string.next)) }
        TextButton({ send(RevealIntent.Summary) }) { Text(stringResource(Res.string.summary)) }
    }
    val action = primaryAction(index, result.outcomes.lastIndex)
    if (state.readyToConfirm) {
        ConfirmationRehearsal(plan.household.members, send)
        if (index ==
            result.outcomes.lastIndex
        ) {
            TextButton({ send(RevealIntent.Readiness) }) { Text(stringResource(Res.string.view_readiness)) }
        }
    } else {
        Action(stringResource(action.label), primary = true) { send(action.intent) }
    }
}

@Composable
private fun ConfirmationRehearsal(
    members: List<Member>,
    send: (RevealIntent) -> Unit,
) {
    var selecting by remember { mutableStateOf(false) }
    Text(stringResource(Res.string.plan_updated), color = Pine)
    Action(stringResource(Res.string.rehearse_again), primary = true) { selecting = true }
    if (selecting) {
        AttendanceDialog(members, dismiss = { selecting = false }) {
            selecting = false
            send(RevealIntent.RehearseAgain(it))
        }
    }
}

@Composable
private fun MemberRow(
    name: String,
    answer: String,
    matches: Boolean,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Column(Modifier.weight(1.4f)) {
            Text(answer)
            if (matches) MatchesPlan()
        }
    }
}

@Composable
private fun PlanChoices(
    question: Question,
    outcome: QuestionOutcome,
    selected: OptionRef?,
    choose: (AnswerOption) -> Unit,
) {
    val options = question.options
    val suggested = options.filter { it.ref in outcome.chosenOptions || it.ref == selected }
    val visible = suggested.ifEmpty { options }
    var expanded by remember(question.key) { mutableStateOf(false) }
    val shown = if (expanded) options else visible
    for (option in shown) {
        val saved = option.ref == selected
        Action(option.label, primary = saved, selected = saved) { choose(option) }
    }
    if (visible.size < options.size) {
        TextButton({
            expanded = !expanded
        }) { Text(stringResource(if (expanded) Res.string.show_fewer else Res.string.choose_another)) }
    }
}

/** Drawn as a vector icon: the check glyph is missing from the default web font. */
@Composable
private fun MatchesPlan() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Default.Check, contentDescription = null, tint = Pine, modifier = Modifier.size(16.dp))
        Text(stringResource(Res.string.matches_plan), color = Pine, style = MaterialTheme.typography.labelMedium)
    }
}
