package pl.gotowi.ui.onboarding

import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.Contact
import pl.gotowi.domain.model.ContactId
import pl.gotowi.domain.model.Household
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Pet
import pl.gotowi.domain.model.PetId
import pl.gotowi.domain.model.Place
import pl.gotowi.domain.model.PlaceId
import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.QuestionTopic
import pl.gotowi.domain.model.SupplyCategory
import pl.gotowi.domain.model.SupplyItem
import pl.gotowi.domain.model.SupplyItemId
import pl.gotowi.domain.model.Timestamp
import pl.gotowi.domain.rehearsal.RehearsalEngine
import kotlin.time.Duration.Companion.days

/** Descriptive demo text in the language active when the demo is created. People and the pet keep Polish names. */
data class DemoText(
    val household: String = "Kowalski family",
    val gate: String = "Park gate",
    val gateDetail: String = "Oak Street entrance",
    val square: String = "Market square",
    val squareDetail: String = "At the clock tower",
    val cottage: String = "Grandma’s cottage",
    val cottageDetail: String = "12 Orchard Lane",
    val shelter: String = "Community shelter",
    val shelterDetail: String = "Library, lower level",
    val closet: String = "Hall closet",
    val closetDetail: String = "Beside the front door",
    val species: String = "Dog",
    val aunt: String = "Aunt Ewa",
    val uncle: String = "Uncle Jan",
    val water: String = "Drinking water",
    val food: String = "Shelf-stable food",
    val torch: String = "Flashlight",
)

fun demoPlan(
    engine: RehearsalEngine,
    now: Timestamp,
    text: DemoText = DemoText(),
): Plan {
    val members =
        listOf(
            Member(MemberId("anna"), "Anna", MemberRole.ADULT, "555 010 101"),
            Member(MemberId("piotr"), "Piotr", MemberRole.ADULT, "555 010 102"),
            Member(MemberId("zosia"), "Zosia", MemberRole.CHILD, "555 010 103"),
        )
    val places =
        listOf(
            Place(PlaceId("gate"), text.gate, PlaceKind.NEAR_HOME, text.gateDetail),
            Place(PlaceId("square"), text.square, PlaceKind.NEAR_HOME, text.squareDetail),
            Place(PlaceId("cottage"), text.cottage, PlaceKind.OUTSIDE_TOWN, text.cottageDetail),
            Place(PlaceId("shelter"), text.shelter, PlaceKind.SHELTER, text.shelterDetail),
            Place(PlaceId("closet"), text.closet, PlaceKind.OTHER, text.closetDetail),
        )
    var plan =
        Plan(
            Household(text.household, members, listOf(Pet(PetId("figa"), "Figa", text.species))),
            places,
            listOf(
                Contact(ContactId("ewa"), text.aunt, "555 010 201", isOutsideTown = true),
                Contact(ContactId("jan"), text.uncle, "555 010 202", isOutsideTown = true),
            ),
            supplies =
                listOf(
                    SupplyItem(SupplyItemId("water"), text.water, SupplyCategory.HOME_SUPPLY, true, true),
                    SupplyItem(SupplyItemId("food"), text.food, SupplyCategory.HOME_SUPPLY, true, true),
                    SupplyItem(SupplyItemId("torch"), text.torch, SupplyCategory.EVACUATION_BACKPACK, false, true),
                ),
        )
    val answers = mutableListOf<MemberAnswer>()
    for (question in engine.questionsFor(plan)) {
        val target =
            when (question.key.topic) {
                QuestionTopic.MEETING_POINT_NEAR_HOME -> OptionRef.PlaceOption(PlaceId("gate"))
                QuestionTopic.MEETING_POINT_OUTSIDE_TOWN -> OptionRef.PlaceOption(PlaceId("cottage"))
                QuestionTopic.NEAREST_SHELTER -> OptionRef.PlaceOption(PlaceId("shelter"))
                QuestionTopic.BACKPACK_LOCATION -> OptionRef.PlaceOption(PlaceId("closet"))
                QuestionTopic.PET_CARETAKER -> OptionRef.MemberOption(MemberId("piotr"))
                QuestionTopic.CHILD_PICKUP -> OptionRef.MemberOption(MemberId("anna"))
                QuestionTopic.OUTSIDE_TOWN_CONTACT -> OptionRef.ContactOption(ContactId("ewa"))
            }
        val agreed = question.options.first { it.ref == target }.ref
        plan = engine.resolve(plan, question.key, agreed)
        for (member in members) {
            val alternative =
                when (question.key.topic) {
                    QuestionTopic.MEETING_POINT_NEAR_HOME -> OptionRef.PlaceOption(PlaceId("square"))
                    QuestionTopic.OUTSIDE_TOWN_CONTACT -> OptionRef.ContactOption(ContactId("jan"))
                    else -> null
                }
            val answer =
                when {
                    alternative != null && member.id == MemberId("piotr") ->
                        Answer.Chosen(question.options.first { it.ref == alternative }.ref)
                    question.key.topic == QuestionTopic.NEAREST_SHELTER && member.id == MemberId("zosia") ->
                        Answer.DontKnow
                    else -> Answer.Chosen(agreed)
                }
            answers += MemberAnswer(member.id, question.key, answer)
        }
    }
    val lastRehearsal = Timestamp(now.epochMillis - 165.days.inWholeMilliseconds)
    return plan.copy(rehearsals = listOf(engine.evaluate(plan, members.map { it.id }, answers, lastRehearsal)))
}
