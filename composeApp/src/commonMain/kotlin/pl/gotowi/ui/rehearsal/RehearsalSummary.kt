package pl.gotowi.ui.rehearsal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.domain.model.OutcomeType
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.QuestionOutcome
import pl.gotowi.resources.Res
import pl.gotowi.resources.agreement_breakdown
import pl.gotowi.resources.no_questions
import pl.gotowi.resources.outcome_differs
import pl.gotowi.resources.outcome_disagreement
import pl.gotowi.resources.outcome_matches
import pl.gotowi.resources.outcome_plan_missing
import pl.gotowi.resources.outcome_unsure
import pl.gotowi.resources.summary_title
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Clay
import pl.gotowi.ui.Line
import pl.gotowi.ui.Mist
import pl.gotowi.ui.Panel
import pl.gotowi.ui.Pine
import pl.gotowi.ui.Title
import pl.gotowi.ui.cardLabel
import pl.gotowi.ui.corners

internal fun List<Question>.reviewQuestion(key: QuestionKey): Question =
    firstOrNull { it.key == key } ?: Question(key, null, emptyList())

@Composable
internal fun OutcomeBadge(type: OutcomeType) {
    val label =
        stringResource(
            when (type) {
                OutcomeType.DISAGREEMENT -> Res.string.outcome_disagreement
                OutcomeType.SOMEONE_DOESNT_KNOW -> Res.string.outcome_unsure
                OutcomeType.PLAN_MISSING_ANSWER -> Res.string.outcome_plan_missing
                OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN -> Res.string.outcome_differs
                OutcomeType.AGREED_AND_MATCHES_PLAN -> Res.string.outcome_matches
            },
        )
    val matches = type == OutcomeType.AGREED_AND_MATCHES_PLAN
    Surface(color = if (matches) Mist else Color(0xFFF9E5D6), shape = corners) {
        Text(
            label,
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = if (matches) Pine else Clay,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
internal fun RehearsalSummary(
    household: String,
    outcomes: List<QuestionOutcome>,
    questions: List<Question>,
    send: (RevealIntent) -> Unit,
) {
    Caption(household)
    Title(stringResource(Res.string.summary_title))
    val counts = outcomeCounts(outcomes)
    Text(counts.text(), style = MaterialTheme.typography.titleMedium)
    if (counts.differedFromPlan + counts.missingFromPlan > 0) {
        val matched = counts.agreed - counts.differedFromPlan - counts.missingFromPlan
        Caption(
            stringResource(Res.string.agreement_breakdown, matched, counts.differedFromPlan, counts.missingFromPlan),
        )
    }
    if (outcomes.isEmpty()) {
        Caption(stringResource(Res.string.no_questions))
        return
    }
    Panel {
        for ((index, outcome) in outcomes.withIndex()) {
            val question = questions.reviewQuestion(outcome.question)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { send(RevealIntent.Show(index)) }
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(question.cardLabel(), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                OutcomeBadge(outcome.type)
            }
            if (index < outcomes.lastIndex) HorizontalDivider(color = Line)
        }
    }
}
