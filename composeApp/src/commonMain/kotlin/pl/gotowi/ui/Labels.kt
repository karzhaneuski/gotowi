package pl.gotowi.ui

import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionTopic
import pl.gotowi.domain.model.SupplyCategory

fun Question.prompt() =
    when (key.topic) {
        QuestionTopic.MEETING_POINT_NEAR_HOME -> "Phones are down. Where do you meet near home?"
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> "Who is your contact outside town?"
        QuestionTopic.CHILD_PICKUP -> "Who picks up $subjectName?"
        QuestionTopic.MEETING_POINT_OUTSIDE_TOWN -> "Where do you meet outside town?"
        QuestionTopic.BACKPACK_LOCATION -> "Where is the evacuation backpack?"
        QuestionTopic.PET_CARETAKER -> "Who takes $subjectName?"
        QuestionTopic.NEAREST_SHELTER -> "Where is the nearest shelter?"
    }

fun Question.cardLabel() =
    when (key.topic) {
        QuestionTopic.MEETING_POINT_NEAR_HOME -> "Meet near home"
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> "Call outside town"
        QuestionTopic.CHILD_PICKUP -> "Pick up $subjectName"
        QuestionTopic.MEETING_POINT_OUTSIDE_TOWN -> "Meet outside town"
        QuestionTopic.BACKPACK_LOCATION -> "Find the backpack"
        QuestionTopic.PET_CARETAKER -> "Take $subjectName"
        QuestionTopic.NEAREST_SHELTER -> "Nearest shelter"
    }

fun PlaceKind.label() =
    when (this) {
        PlaceKind.NEAR_HOME -> "Near home"
        PlaceKind.OUTSIDE_TOWN -> "Outside town"
        PlaceKind.SHELTER -> "Shelter"
        PlaceKind.OTHER -> "Other"
    }

fun SupplyCategory.label() =
    when (this) {
        SupplyCategory.HOME_SUPPLY -> "3-day home supply"
        SupplyCategory.EVACUATION_BACKPACK -> "Evacuation backpack"
    }
