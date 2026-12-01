package pl.gotowi.ui.editor

import pl.gotowi.domain.model.Contact
import pl.gotowi.domain.model.ContactId
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.Pet
import pl.gotowi.domain.model.PetId
import pl.gotowi.domain.model.Place
import pl.gotowi.domain.model.PlaceId
import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.SupplyCategory
import pl.gotowi.domain.model.SupplyItem
import pl.gotowi.domain.model.SupplyItemId
import pl.gotowi.ui.entryId

/** Plan editor sections, in display order. Their labels live in SectionText.kt. */
enum class Section {
    MEMBERS,
    PETS,
    PLACES,
    CONTACTS,
    DECISIONS,
    SUPPLIES,
}

data class EntryForm(
    val id: String? = null,
    val name: String = "",
    val detail: String = "",
    val role: MemberRole = MemberRole.ADULT,
    val kind: PlaceKind = PlaceKind.NEAR_HOME,
    val outside: Boolean = false,
    val category: SupplyCategory = SupplyCategory.HOME_SUPPLY,
    val checked: Boolean = false,
    val suggestion: Boolean = false,
)

fun Plan.entries(section: Section): List<EntryForm> =
    when (section) {
        Section.MEMBERS -> household.members.map { EntryForm(it.id.value, it.name, it.phone, role = it.role) }
        Section.PETS -> household.pets.map { EntryForm(it.id.value, it.name, it.species) }
        Section.PLACES ->
            places.sortedBy { it.kind }.map {
                EntryForm(
                    it.id.value,
                    it.name,
                    it.details,
                    kind = it.kind,
                )
            }
        Section.CONTACTS -> contacts.map { EntryForm(it.id.value, it.name, it.phone, outside = it.isOutsideTown) }
        Section.SUPPLIES ->
            supplies.sortedBy { it.category }.map {
                EntryForm(
                    it.id.value,
                    it.name,
                    category = it.category,
                    checked = it.isChecked,
                    suggestion = it.isSuggestion,
                )
            }
        Section.DECISIONS -> emptyList()
    }

private fun <T> List<T>.update(
    entry: T,
    delete: Boolean,
    matches: (T) -> Boolean,
): List<T> =
    when {
        delete -> filterNot(matches)
        any(matches) -> map { if (matches(it)) entry else it }
        else -> this + entry
    }

fun Plan.applyEntry(
    section: Section,
    form: EntryForm,
    delete: Boolean = false,
): Plan {
    val id = form.id ?: entryId()
    val name = form.name.trim()
    val detail = form.detail.trim()
    return when (section) {
        Section.MEMBERS -> {
            val member = Member(MemberId(id), name, form.role, detail)
            copy(household = household.copy(members = household.members.update(member, delete) { it.id == member.id }))
        }
        Section.PETS -> {
            val pet = Pet(PetId(id), name, detail)
            copy(household = household.copy(pets = household.pets.update(pet, delete) { it.id == pet.id }))
        }
        Section.PLACES -> {
            val place = Place(PlaceId(id), name, form.kind, detail)
            copy(places = places.update(place, delete) { it.id == place.id })
        }
        Section.CONTACTS -> {
            val contact = Contact(ContactId(id), name, detail, form.outside)
            copy(contacts = contacts.update(contact, delete) { it.id == contact.id })
        }
        Section.SUPPLIES -> {
            val item = SupplyItem(SupplyItemId(id), name, form.category, form.checked, form.suggestion)
            copy(supplies = supplies.update(item, delete) { it.id == item.id })
        }
        Section.DECISIONS -> this
    }
}
