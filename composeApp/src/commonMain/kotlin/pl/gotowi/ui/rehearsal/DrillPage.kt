package pl.gotowi.ui.rehearsal

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.resources.Res
import pl.gotowi.resources.dont_know
import pl.gotowi.resources.drill_handoff_caption
import pl.gotowi.resources.drill_handoff_text
import pl.gotowi.resources.drill_handoff_title
import pl.gotowi.resources.drill_progress
import pl.gotowi.resources.drill_question_caption
import pl.gotowi.resources.drill_ready
import pl.gotowi.ui.Action
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Title
import pl.gotowi.ui.described
import pl.gotowi.ui.prompt

@Composable
fun DrillPage(
    turn: Turn,
    send: (DrillIntent) -> Unit,
) {
    if (turn is Turn.Handoff) {
        Caption(stringResource(Res.string.drill_handoff_caption, turn.number, turn.total))
        Title(stringResource(Res.string.drill_handoff_title, turn.name))
        Text(stringResource(Res.string.drill_handoff_text))
        Action(stringResource(Res.string.drill_ready, turn.name), primary = true) { send(DrillIntent.Ready) }
        return
    }
    val question = (turn as Turn.Answering).question
    Caption(stringResource(Res.string.drill_question_caption, turn.name, turn.number, turn.total))
    LinearProgressIndicator(
        progress = { turn.number.toFloat() / turn.total },
        modifier = Modifier.fillMaxWidth().described(stringResource(Res.string.drill_progress)),
    )
    Title(question.prompt())
    for (option in question.options) {
        Action(option.label) { send(DrillIntent.Choose(option)) }
    }
    Action(stringResource(Res.string.dont_know)) { send(DrillIntent.DontKnow) }
}
