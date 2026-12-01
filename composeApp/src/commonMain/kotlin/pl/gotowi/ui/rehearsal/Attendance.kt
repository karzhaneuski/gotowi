package pl.gotowi.ui.rehearsal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberId
import pl.gotowi.resources.Res
import pl.gotowi.resources.attendance_title
import pl.gotowi.resources.cancel
import pl.gotowi.resources.start_rehearsal

internal data class Attendance(
    val household: List<Member>,
    val selected: Set<MemberId> = household.map { it.id }.toSet(),
) {
    val participants get() = household.filter { it.id in selected }

    fun toggle(id: MemberId): Attendance = copy(selected = if (id in selected) selected - id else selected + id)
}

@Composable
internal fun AttendanceDialog(
    members: List<Member>,
    dismiss: () -> Unit,
    start: (List<Member>) -> Unit,
) {
    var attendance by remember(members) { mutableStateOf(Attendance(members)) }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(Res.string.attendance_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                for (member in members) {
                    val checked = member.id in attendance.selected
                    Row(
                        Modifier.fillMaxWidth().toggleable(checked, role = Role.Checkbox) {
                            attendance =
                                attendance.toggle(member.id)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked, onCheckedChange = null, modifier = Modifier.padding(12.dp))
                        Text(member.name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton({
                start(attendance.participants)
            }, enabled = attendance.participants.isNotEmpty()) { Text(stringResource(Res.string.start_rehearsal)) }
        },
        dismissButton = { TextButton(dismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}
