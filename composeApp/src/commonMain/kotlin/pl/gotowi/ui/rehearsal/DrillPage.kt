package pl.gotowi.ui.rehearsal

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.Member
import pl.gotowi.ui.Action
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Title
import pl.gotowi.ui.described
import pl.gotowi.ui.prompt

@Composable
fun DrillPage(
    state: Screen.Drill,
    members: List<Member>,
    send: (DrillIntent) -> Unit,
) {
    val member = members[state.memberIndex]
    if (state.handoff) {
        Caption("Private rehearsal · Person ${state.memberIndex + 1} of ${members.size}")
        Title("Pass the phone to ${member.name}")
        Text("When you have the device, start your turn. Everyone’s answers will be revealed together.")
        Action("I’m ${member.name} · Start my turn", primary = true) { send(DrillIntent.Ready) }
        return
    }
    val question = state.questions[state.questionIndex]
    Caption("${member.name} · Question ${state.questionIndex + 1} of ${state.questions.size}")
    LinearProgressIndicator(
        progress = { (state.questionIndex + 1f) / state.questions.size },
        modifier = Modifier.fillMaxWidth().described("Question progress"),
    )
    Title(question.prompt())
    for (option in question.options) {
        Action(option.label) { send(DrillIntent.Choose(option)) }
    }
    Action("I don’t know") { send(DrillIntent.DontKnow) }
}
