package pl.gotowi.domain

import pl.gotowi.domain.model.Contact
import pl.gotowi.domain.model.ContactId
import pl.gotowi.domain.model.Household
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Pet
import pl.gotowi.domain.model.PetId
import pl.gotowi.domain.model.Place
import pl.gotowi.domain.model.PlaceId
import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.PlannedAnswer
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.QuestionSubject
import pl.gotowi.domain.model.QuestionTopic
import pl.gotowi.domain.model.SupplyCategory
import pl.gotowi.domain.model.SupplyItem
import pl.gotowi.domain.model.SupplyItemId
import pl.gotowi.domain.model.Timestamp

/** Shared test data: a small, fully specified household. */
object Fixtures {
    val anna = Member(MemberId("anna"), "Anna", MemberRole.ADULT, phone = "+48 600 000 001")
    val piotr = Member(MemberId("piotr"), "Piotr", MemberRole.ADULT, phone = "+48 600 000 002")
    val ola = Member(MemberId("ola"), "Ola", MemberRole.CHILD, phone = "+48 600 000 003")
    val burek = Pet(PetId("burek"), "Burek", "dog")

    val schoolGate = Place(PlaceId("school-gate"), "School gate", PlaceKind.NEAR_HOME)
    val carPark = Place(PlaceId("car-park"), "Car park", PlaceKind.NEAR_HOME)
    val grandma = Place(PlaceId("grandma"), "Grandma's house", PlaceKind.OUTSIDE_TOWN)
    val shelter = Place(PlaceId("shelter"), "Metro station", PlaceKind.SHELTER)
    val closet = Place(PlaceId("closet"), "Hallway closet", PlaceKind.OTHER)

    val uncle = Contact(ContactId("uncle"), "Uncle Jan", "+48 600 000 010", isOutsideTown = true)

    val schoolGateRef = OptionRef.PlaceOption(schoolGate.id)
    val carParkRef = OptionRef.PlaceOption(carPark.id)

    val nearHomeKey = QuestionKey(QuestionTopic.MEETING_POINT_NEAR_HOME)
    val olaPickupKey = QuestionKey(QuestionTopic.CHILD_PICKUP, QuestionSubject.Child(ola.id))
    val burekKey = QuestionKey(QuestionTopic.PET_CARETAKER, QuestionSubject.Pet(burek.id))

    val decisions =
        listOf(
            PlannedAnswer(nearHomeKey, schoolGateRef),
            PlannedAnswer(QuestionKey(QuestionTopic.OUTSIDE_TOWN_CONTACT), OptionRef.ContactOption(uncle.id)),
            PlannedAnswer(olaPickupKey, OptionRef.MemberOption(anna.id)),
            PlannedAnswer(QuestionKey(QuestionTopic.MEETING_POINT_OUTSIDE_TOWN), OptionRef.PlaceOption(grandma.id)),
            PlannedAnswer(QuestionKey(QuestionTopic.BACKPACK_LOCATION), OptionRef.PlaceOption(closet.id)),
            PlannedAnswer(burekKey, OptionRef.MemberOption(piotr.id)),
            PlannedAnswer(QuestionKey(QuestionTopic.NEAREST_SHELTER), OptionRef.PlaceOption(shelter.id)),
        )

    fun supply(
        id: String,
        checked: Boolean,
    ) = SupplyItem(SupplyItemId(id), id, SupplyCategory.HOME_SUPPLY, isChecked = checked, isSuggestion = true)

    /** Complete plan: every required element present and every question decided. */
    val completePlan =
        Plan(
            household = Household("Kowalski family", listOf(anna, piotr, ola), listOf(burek)),
            places = listOf(schoolGate, carPark, grandma, shelter, closet),
            contacts = listOf(uncle),
            decisions = decisions,
            supplies = listOf(supply("water", checked = true), supply("radio", checked = true)),
        )

    const val DAY_MS = 24L * 60 * 60 * 1000

    fun day(n: Long) = Timestamp(n * DAY_MS)
}
