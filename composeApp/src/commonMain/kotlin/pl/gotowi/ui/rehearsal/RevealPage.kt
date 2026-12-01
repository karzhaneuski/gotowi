package pl.gotowi.ui.rehearsal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.OutcomeType
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.Question
import pl.gotowi.ui.Action
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Clay
import pl.gotowi.ui.Mist
import pl.gotowi.ui.Panel
import pl.gotowi.ui.Pine
import pl.gotowi.ui.SectionTitle
import pl.gotowi.ui.Title
import pl.gotowi.ui.corners
import pl.gotowi.ui.prompt

private fun OutcomeType.label() =
    when (this) {
        OutcomeType.DISAGREEMENT -> "Different answers"
        OutcomeType.SOMEONE_DOESNT_KNOW -> "Someone didn’t know"
        OutcomeType.PLAN_MISSING_ANSWER -> "Plan answer missing"
        OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN -> "Agreed on a different answer"
        OutcomeType.AGREED_AND_MATCHES_PLAN -> "Agreed with the plan"
    }

@Composable
fun RevealPage(
    state: Screen.Reveal,
    plan: Plan,
    questions: List<Question>,
    send: (RevealIntent) -> Unit,
) {
    val outcomes = plan.rehearsals.last().outcomes
    val outcome = outcomes[state.index]
    val current = questions.firstOrNull { it.key == outcome.question }
    val match = outcome.type == OutcomeType.AGREED_AND_MATCHES_PLAN
    val options = current?.options.orEmpty()

    fun label(ref: OptionRef) = options.firstOrNull { it.ref == ref }?.label ?: "Former plan option"
    Caption("Rehearsal results · ${state.index + 1} of ${outcomes.size}")
    Title(current?.prompt() ?: Question(outcome.question, "a former household member or pet", emptyList()).prompt())
    Box {
        Surface(color = if (match) Mist else Color(0xFFF9E5D6), shape = corners) {
            Text(
                outcome.type.label(),
                Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                color = if (match) Pine else Clay,
            )
        }
    }
    Panel {
        for (response in outcome.answers) {
            val name =
                plan.household.members
                    .firstOrNull { it.id == response.memberId }
                    ?.name ?: "Former member"
            val answer =
                when (val value = response.answer) {
                    is Answer.Chosen -> label(value.option)
                    Answer.DontKnow -> "I don’t know"
                }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(answer, Modifier.weight(1.4f))
            }
        }
        if (outcome.hasDontKnow) Caption("At least one person was unsure.")
    }
    val selected = plan.decisions.firstOrNull { it.question == outcome.question }?.option
    if (options.isNotEmpty()) {
        SectionTitle("Agree on a plan answer")
        Caption(if (selected == null) "No answer saved yet." else "Saved in plan · ${label(selected)}")
        val suggested = options.filter { it.ref in outcome.chosenOptions || it.ref == selected }
        val visible = suggested.ifEmpty { options }
        for (option in visible) {
            Action(option.label) { send(RevealIntent.Agree(option)) }
        }
        val others = options - visible.toSet()
        if (others.isNotEmpty()) {
            var expanded by remember(outcome.question) { mutableStateOf(false) }
            Box {
                TextButton({ expanded = true }) { Text("Choose another answer") }
                DropdownMenu(expanded, { expanded = false }) {
                    for (option in others) {
                        DropdownMenuItem(text = { Text(option.label) }, onClick = {
                            expanded = false
                            send(RevealIntent.Agree(option))
                        })
                    }
                }
            }
        }
        if (outcome.question in state.saved) Text("Decision saved", color = Pine)
    } else {
        Caption("This question has no current options. Add entries in the plan editor to decide it again.")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton({ send(RevealIntent.Show(state.index - 1)) }, enabled = state.index > 0) { Text("Previous") }
        TextButton({
            send(RevealIntent.Show(state.index + 1))
        }, enabled = state.index < outcomes.lastIndex) { Text("Next question") }
    }
    Action("View readiness", primary = true) { send(RevealIntent.Readiness) }
}
