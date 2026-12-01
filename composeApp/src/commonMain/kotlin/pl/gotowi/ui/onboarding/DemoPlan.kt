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

fun demoPlan(
    engine: RehearsalEngine,
    now: Timestamp,
): Plan {
    val members =
        listOf(
            Member(MemberId("anna"), "Anna", MemberRole.ADULT, "555 010 101"),
            Member(MemberId("piotr"), "Piotr", MemberRole.ADULT, "555 010 102"),
            Member(MemberId("zosia"), "Zosia", MemberRole.CHILD, "555 010 103"),
        )
    val places =
        listOf(
            Place(PlaceId("gate"), "Park gate", PlaceKind.NEAR_HOME, "Oak Street entrance"),
            Place(PlaceId("square"), "Market square", PlaceKind.NEAR_HOME, "At the clock tower"),
            Place(PlaceId("cottage"), "Grandma’s cottage", PlaceKind.OUTSIDE_TOWN, "12 Orchard Lane"),
            Place(PlaceId("shelter"), "Community shelter", PlaceKind.SHELTER, "Library, lower level"),
            Place(PlaceId("closet"), "Hall closet", PlaceKind.OTHER, "Beside the front door"),
        )
    var plan =
        Plan(
            Household("Kowalski family", members, listOf(Pet(PetId("figa"), "Figa", "Dog"))),
            places,
            listOf(
                Contact(ContactId("ewa"), "Aunt Ewa", "555 010 201", isOutsideTown = true),
                Contact(ContactId("jan"), "Uncle Jan", "555 010 202", isOutsideTown = true),
            ),
            supplies =
                listOf(
                    SupplyItem(SupplyItemId("water"), "Drinking water", SupplyCategory.HOME_SUPPLY, true, true),
                    SupplyItem(SupplyItemId("food"), "Shelf-stable food", SupplyCategory.HOME_SUPPLY, true, true),
                    SupplyItem(SupplyItemId("torch"), "Flashlight", SupplyCategory.EVACUATION_BACKPACK, false, true),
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
