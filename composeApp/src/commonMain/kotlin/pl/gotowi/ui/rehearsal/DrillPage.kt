package pl.gotowi.ui.rehearsal

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        Caption("Private rehearsal · Person ${turn.number} of ${turn.total}")
        Title("Pass the phone to ${turn.name}")
        Text("When you have the device, start your turn. Everyone’s answers will be revealed together.")
        Action("I’m ${turn.name} · Start my turn", primary = true) { send(DrillIntent.Ready) }
        return
    }
    val question = (turn as Turn.Answering).question
    Caption("${turn.name} · Question ${turn.number} of ${turn.total}")
    LinearProgressIndicator(
        progress = { turn.number.toFloat() / turn.total },
        modifier = Modifier.fillMaxWidth().described("Question progress"),
    )
    Title(question.prompt())
    for (option in question.options) {
        Action(option.label) { send(DrillIntent.Choose(option)) }
    }
    Action("I don’t know") { send(DrillIntent.DontKnow) }
}
