package pl.gotowi.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.ui.Action
import pl.gotowi.ui.Caption
import pl.gotowi.ui.Field
import pl.gotowi.ui.Panel
import pl.gotowi.ui.SectionTitle
import pl.gotowi.ui.Title
import pl.gotowi.ui.entryId

@Composable
fun WelcomePage(
    state: Screen.Welcome,
    send: (WelcomeIntent) -> Unit,
) {
    if (!state.creating) {
        RouteIllustration()
        Title("Your household crisis plan")
        Text("Choose where to meet, who to call and what to take. Then pass the phone around to rehearse together.")
        Action("Create household", primary = true) { send(WelcomeIntent.Start) }
        Action("Try demo") { send(WelcomeIntent.Demo) }
        Caption("Explore the Kowalski family’s sample plan and rehearsal. Your own plan stays on this device.")
        return
    }
    Title("Create your household")
    Field("Household name", state.household) { send(WelcomeIntent.Name(it)) }
    SectionTitle("Who’s in your household?")
    if (state.members.isEmpty()) Caption("Add at least one person to rehearse with.")
    for (member in state.members) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(member.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton({ send(WelcomeIntent.Remove(member)) }) { Text("Remove ${member.name}") }
        }
    }
    Panel {
        Field("Member name", state.memberName) { send(WelcomeIntent.Person(it)) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                { send(WelcomeIntent.Add(MemberRole.ADULT, MemberId(entryId()))) },
                enabled = state.memberName.isNotBlank(),
            ) { Text("Add adult") }
            TextButton(
                { send(WelcomeIntent.Add(MemberRole.CHILD, MemberId(entryId()))) },
                enabled = state.memberName.isNotBlank(),
            ) { Text("Add child") }
        }
    }
    Action(
        "Create plan",
        primary = true,
        enabled =
            state.household.isNotBlank() && state.members.isNotEmpty() && state.memberName.isBlank(),
    ) {
        send(WelcomeIntent.Create)
    }
}
