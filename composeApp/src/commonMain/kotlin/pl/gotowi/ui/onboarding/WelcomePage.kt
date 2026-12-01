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
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.app.Screen
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.resources.Res
import pl.gotowi.resources.add_adult
import pl.gotowi.resources.add_child
import pl.gotowi.resources.add_one_person
import pl.gotowi.resources.create_plan
import pl.gotowi.resources.create_title
import pl.gotowi.resources.household_name
import pl.gotowi.resources.member_name
import pl.gotowi.resources.remove_person
import pl.gotowi.resources.welcome_create
import pl.gotowi.resources.welcome_demo
import pl.gotowi.resources.welcome_demo_hint
import pl.gotowi.resources.welcome_text
import pl.gotowi.resources.welcome_title
import pl.gotowi.resources.who_in_household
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
        Title(stringResource(Res.string.welcome_title))
        Text(stringResource(Res.string.welcome_text))
        Action(stringResource(Res.string.welcome_create), primary = true) { send(WelcomeIntent.Start) }
        Action(stringResource(Res.string.welcome_demo)) { send(WelcomeIntent.Demo) }
        Caption(stringResource(Res.string.welcome_demo_hint))
        return
    }
    Title(stringResource(Res.string.create_title))
    Field(stringResource(Res.string.household_name), state.household) { send(WelcomeIntent.Name(it)) }
    SectionTitle(stringResource(Res.string.who_in_household))
    if (state.members.isEmpty()) Caption(stringResource(Res.string.add_one_person))
    for (member in state.members) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(member.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton(
                { send(WelcomeIntent.Remove(member)) },
            ) { Text(stringResource(Res.string.remove_person, member.name)) }
        }
    }
    Panel {
        Field(stringResource(Res.string.member_name), state.memberName) { send(WelcomeIntent.Person(it)) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                { send(WelcomeIntent.Add(MemberRole.ADULT, MemberId(entryId()))) },
                enabled = state.memberName.isNotBlank(),
            ) { Text(stringResource(Res.string.add_adult)) }
            TextButton(
                { send(WelcomeIntent.Add(MemberRole.CHILD, MemberId(entryId()))) },
                enabled = state.memberName.isNotBlank(),
            ) { Text(stringResource(Res.string.add_child)) }
        }
    }
    Action(
        stringResource(Res.string.create_plan),
        primary = true,
        enabled =
            state.household.isNotBlank() && state.members.isNotEmpty() && state.memberName.isBlank(),
    ) {
        send(WelcomeIntent.Create)
    }
}
