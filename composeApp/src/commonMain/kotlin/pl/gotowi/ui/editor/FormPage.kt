package pl.gotowi.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.SupplyCategory
import pl.gotowi.ui.Action
import pl.gotowi.ui.Field
import pl.gotowi.ui.Title
import pl.gotowi.ui.label

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choices(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    choose: (T) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (option in options) {
            FilterChip(selected = option == selected, onClick = { choose(option) }, label = { Text(label(option)) })
        }
    }
}

@Composable
fun FormPage(
    section: Section,
    form: EntryForm,
    send: (EditorIntent) -> Unit,
) {
    val change: (EntryForm) -> Unit = { send(EditorIntent.Change(it)) }
    val verb = if (form.id == null) "Add" else "Edit"
    Title("$verb ${section.singular}")
    Field("Name", form.name) { change(form.copy(name = it)) }
    when (section) {
        Section.MEMBERS -> {
            Field("Phone number", form.detail) { change(form.copy(detail = it)) }
            Choices(MemberRole.entries, form.role, { if (it == MemberRole.ADULT) "Adult" else "Child" }) {
                change(form.copy(role = it))
            }
        }
        Section.PETS -> Field("Species", form.detail) { change(form.copy(detail = it)) }
        Section.PLACES -> {
            Field("Address or directions", form.detail) { change(form.copy(detail = it)) }
            Choices(PlaceKind.entries, form.kind, { it.label() }) { change(form.copy(kind = it)) }
        }
        Section.CONTACTS -> {
            Field("Phone number", form.detail) { change(form.copy(detail = it)) }
            Choices(
                listOf(false, true),
                form.outside,
                { if (it) "Outside town" else "Local" },
            ) { change(form.copy(outside = it)) }
        }
        Section.SUPPLIES ->
            Choices(
                SupplyCategory.entries,
                form.category,
                { it.label() },
            ) { change(form.copy(category = it)) }
        Section.DECISIONS -> return
    }
    Action("Save ${section.singular}", primary = true, enabled = form.name.isNotBlank()) { send(EditorIntent.Save) }
    if (form.id != null) {
        var confirm by remember { mutableStateOf(false) }
        TextButton({ confirm = true }) { Text("Remove ${section.singular}") }
        if (confirm) {
            AlertDialog(
                onDismissRequest = { confirm = false },
                title = { Text("Remove ${form.name}?") },
                text = { Text("This entry and any plan decisions that use it will be removed.") },
                confirmButton = {
                    TextButton({
                        confirm = false
                        send(EditorIntent.Delete)
                    }) { Text("Remove") }
                },
                dismissButton = { TextButton({ confirm = false }) { Text("Keep entry") } },
            )
        }
    }
}
