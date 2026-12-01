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
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.SupplyCategory
import pl.gotowi.resources.Res
import pl.gotowi.resources.entry_add
import pl.gotowi.resources.entry_edit
import pl.gotowi.resources.entry_remove
import pl.gotowi.resources.entry_save
import pl.gotowi.resources.field_address
import pl.gotowi.resources.field_name
import pl.gotowi.resources.field_phone
import pl.gotowi.resources.field_species
import pl.gotowi.resources.keep_entry
import pl.gotowi.resources.remove
import pl.gotowi.resources.remove_entry_text
import pl.gotowi.resources.remove_entry_title
import pl.gotowi.ui.Action
import pl.gotowi.ui.Field
import pl.gotowi.ui.Title
import pl.gotowi.ui.contactReach
import pl.gotowi.ui.label

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choices(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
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
    Title(stringResource(if (form.id == null) Res.string.entry_add else Res.string.entry_edit, section.noun()))
    Field(stringResource(Res.string.field_name), form.name) { send(EditorIntent.Change(name = it)) }
    when (section) {
        Section.MEMBERS -> {
            Field(stringResource(Res.string.field_phone), form.detail) { send(EditorIntent.Change(detail = it)) }
            Choices(MemberRole.entries, form.role, { it.label() }) {
                send(EditorIntent.Change(role = it))
            }
        }
        Section.PETS ->
            Field(stringResource(Res.string.field_species), form.detail) { send(EditorIntent.Change(detail = it)) }
        Section.PLACES -> {
            Field(stringResource(Res.string.field_address), form.detail) { send(EditorIntent.Change(detail = it)) }
            Choices(PlaceKind.entries, form.kind, { it.label() }) { send(EditorIntent.Change(kind = it)) }
        }
        Section.CONTACTS -> {
            Field(stringResource(Res.string.field_phone), form.detail) { send(EditorIntent.Change(detail = it)) }
            Choices(
                listOf(false, true),
                form.outside,
                { contactReach(it) },
            ) { send(EditorIntent.Change(outside = it)) }
        }
        Section.SUPPLIES ->
            Choices(
                SupplyCategory.entries,
                form.category,
                { it.label() },
            ) { send(EditorIntent.Change(category = it)) }
        Section.DECISIONS -> return
    }
    Action(stringResource(Res.string.entry_save, section.noun()), primary = true, enabled = form.name.isNotBlank()) {
        send(EditorIntent.Save)
    }
    if (form.id != null) {
        var confirm by remember { mutableStateOf(false) }
        TextButton({ confirm = true }) { Text(stringResource(Res.string.entry_remove, section.noun())) }
        if (confirm) {
            AlertDialog(
                onDismissRequest = { confirm = false },
                title = { Text(stringResource(Res.string.remove_entry_title, form.name)) },
                text = { Text(stringResource(Res.string.remove_entry_text)) },
                confirmButton = {
                    TextButton({
                        confirm = false
                        send(EditorIntent.Delete)
                    }) { Text(stringResource(Res.string.remove)) }
                },
                dismissButton = { TextButton({ confirm = false }) { Text(stringResource(Res.string.keep_entry)) } },
            )
        }
    }
}
