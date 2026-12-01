package pl.gotowi.domain.rehearsal

import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.Fixtures.completePlan
import pl.gotowi.domain.model.Household
import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.QuestionSubject
import pl.gotowi.domain.model.QuestionTopic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuestionFactoryTest {
    private val engine = DefaultRehearsalEngine()

    @Test
    fun completePlanYieldsOneQuestionPerTopicAndSubjectInTopicOrder() {
        val topics = engine.questionsFor(completePlan).map { it.key.topic }

        assertEquals(QuestionTopic.entries.toList(), topics)
    }

    @Test
    fun householdWithoutChildrenOrPetsGetsNoPickupOrPetQuestions() {
        val plan = completePlan.copy(household = Household("Solo", listOf(Fixtures.anna, Fixtures.piotr)))

        val topics = engine.questionsFor(plan).map { it.key.topic }

        assertTrue(QuestionTopic.CHILD_PICKUP !in topics)
        assertTrue(QuestionTopic.PET_CARETAKER !in topics)
        assertEquals(5, topics.size)
    }

    @Test
    fun everyChildGetsItsOwnPickupQuestion() {
        val tomek = Member(MemberId("tomek"), "Tomek", MemberRole.CHILD)
        val household = completePlan.household.copy(members = completePlan.household.members + tomek)

        val pickups =
            engine
                .questionsFor(completePlan.copy(household = household))
                .filter { it.key.topic == QuestionTopic.CHILD_PICKUP }

        assertEquals(listOf("Ola", "Tomek"), pickups.map { it.subjectName })
        assertEquals(
            listOf(QuestionSubject.Child(Fixtures.ola.id), QuestionSubject.Child(tomek.id)),
            pickups.map {
                it.key.subject
            },
        )
    }

    @Test
    fun childPickupOffersOnlyAdultsWhilePetCareOffersEveryone() {
        val questions = engine.questionsFor(completePlan).associateBy { it.key }

        val pickupOptions = questions.getValue(Fixtures.olaPickupKey).options.map { it.label }
        val petOptions = questions.getValue(Fixtures.burekKey).options.map { it.label }

        assertEquals(listOf("Anna", "Piotr"), pickupOptions)
        assertEquals(listOf("Anna", "Piotr", "Ola"), petOptions)
    }

    @Test
    fun placeQuestionsOfferAllPlacesWithTheirNames() {
        val nearHome = engine.questionsFor(completePlan).first { it.key == Fixtures.nearHomeKey }

        assertEquals(completePlan.places.map { it.name }, nearHome.options.map { it.label })
        assertEquals(OptionRef.PlaceOption(Fixtures.schoolGate.id), nearHome.options.first().ref)
    }

    @Test
    fun questionsWithoutAnyOptionAreLeftOut() {
        val plan = completePlan.copy(contacts = emptyList())

        val topics = engine.questionsFor(plan).map { it.key.topic }

        assertTrue(QuestionTopic.OUTSIDE_TOWN_CONTACT !in topics)
    }

    @Test
    fun emptyPlanHasNoQuestions() {
        val plan = completePlan.copy(household = Household("Empty"), places = emptyList(), contacts = emptyList())

        assertTrue(engine.questionsFor(plan).isEmpty())
    }
}
