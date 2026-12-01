package pl.gotowi.ui.editor

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.resources.Res
import pl.gotowi.resources.empty_contacts
import pl.gotowi.resources.empty_members
import pl.gotowi.resources.empty_pets
import pl.gotowi.resources.empty_places
import pl.gotowi.resources.empty_supplies
import pl.gotowi.resources.noun_contact
import pl.gotowi.resources.noun_item
import pl.gotowi.resources.noun_member
import pl.gotowi.resources.noun_pet
import pl.gotowi.resources.noun_place
import pl.gotowi.resources.section_contacts
import pl.gotowi.resources.section_decisions
import pl.gotowi.resources.section_members
import pl.gotowi.resources.section_pets
import pl.gotowi.resources.section_places
import pl.gotowi.resources.section_supplies
import pl.gotowi.resources.supply_suggestion
import pl.gotowi.ui.contactReach
import pl.gotowi.ui.label

private const val SEPARATOR = " · "

@Composable
fun Section.title(): String =
    stringResource(
        when (this) {
            Section.MEMBERS -> Res.string.section_members
            Section.PETS -> Res.string.section_pets
            Section.PLACES -> Res.string.section_places
            Section.CONTACTS -> Res.string.section_contacts
            Section.DECISIONS -> Res.string.section_decisions
            Section.SUPPLIES -> Res.string.section_supplies
        },
    )

/** One entry of this section as the object of "Add …" / "Remove …" (Polish accusative). */
@Composable
fun Section.noun(): String = stringResource(nounResource())

private fun Section.nounResource(): StringResource =
    when (this) {
        Section.MEMBERS -> Res.string.noun_member
        Section.PETS -> Res.string.noun_pet
        Section.PLACES -> Res.string.noun_place
        Section.CONTACTS -> Res.string.noun_contact
        Section.DECISIONS, Section.SUPPLIES -> Res.string.noun_item
    }

@Composable
fun Section.emptyText(): String =
    stringResource(
        when (this) {
            Section.MEMBERS -> Res.string.empty_members
            Section.PETS -> Res.string.empty_pets
            Section.PLACES -> Res.string.empty_places
            Section.CONTACTS -> Res.string.empty_contacts
            Section.DECISIONS, Section.SUPPLIES -> Res.string.empty_supplies
        },
    )

@Composable
fun EntryForm.subtitle(section: Section): String {
    val kindLabel =
        when (section) {
            Section.MEMBERS -> role.label()
            Section.PLACES -> kind.label()
            Section.CONTACTS -> contactReach(outside)
            Section.SUPPLIES ->
                category.label() + if (suggestion) SEPARATOR + stringResource(Res.string.supply_suggestion) else ""
            else -> null
        }
    return listOfNotNull(kindLabel, detail.ifBlank { null }).joinToString(SEPARATOR)
}
