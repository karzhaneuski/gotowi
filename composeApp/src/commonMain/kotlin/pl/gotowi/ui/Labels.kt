package pl.gotowi.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.domain.model.MemberRole
import pl.gotowi.domain.model.PlaceKind
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionTopic
import pl.gotowi.domain.model.SupplyCategory
import pl.gotowi.resources.Res
import pl.gotowi.resources.card_backpack
import pl.gotowi.resources.card_child_pickup
import pl.gotowi.resources.card_meeting_near_home
import pl.gotowi.resources.card_meeting_outside_town
import pl.gotowi.resources.card_outside_town_contact
import pl.gotowi.resources.card_pet
import pl.gotowi.resources.card_shelter
import pl.gotowi.resources.contact_local
import pl.gotowi.resources.contact_outside
import pl.gotowi.resources.former_subject
import pl.gotowi.resources.place_near_home
import pl.gotowi.resources.place_other
import pl.gotowi.resources.place_outside_town
import pl.gotowi.resources.place_shelter
import pl.gotowi.resources.prompt_backpack
import pl.gotowi.resources.prompt_child_pickup
import pl.gotowi.resources.prompt_meeting_near_home
import pl.gotowi.resources.prompt_meeting_outside_town
import pl.gotowi.resources.prompt_outside_town_contact
import pl.gotowi.resources.prompt_pet
import pl.gotowi.resources.prompt_shelter
import pl.gotowi.resources.role_adult
import pl.gotowi.resources.role_child
import pl.gotowi.resources.supply_backpack
import pl.gotowi.resources.supply_home

/** The child or pet a question is about; questions for removed subjects get a neutral description. */
@Composable
fun Question.subject(): String = subjectName ?: stringResource(Res.string.former_subject)

@Composable
fun Question.prompt(): String =
    when (key.topic) {
        QuestionTopic.MEETING_POINT_NEAR_HOME -> stringResource(Res.string.prompt_meeting_near_home)
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> stringResource(Res.string.prompt_outside_town_contact)
        QuestionTopic.CHILD_PICKUP -> stringResource(Res.string.prompt_child_pickup, subject())
        QuestionTopic.MEETING_POINT_OUTSIDE_TOWN -> stringResource(Res.string.prompt_meeting_outside_town)
        QuestionTopic.BACKPACK_LOCATION -> stringResource(Res.string.prompt_backpack)
        QuestionTopic.PET_CARETAKER -> stringResource(Res.string.prompt_pet, subject())
        QuestionTopic.NEAREST_SHELTER -> stringResource(Res.string.prompt_shelter)
    }

@Composable
fun Question.cardLabel(): String =
    when (key.topic) {
        QuestionTopic.MEETING_POINT_NEAR_HOME -> stringResource(Res.string.card_meeting_near_home)
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> stringResource(Res.string.card_outside_town_contact)
        QuestionTopic.CHILD_PICKUP -> stringResource(Res.string.card_child_pickup, subject())
        QuestionTopic.MEETING_POINT_OUTSIDE_TOWN -> stringResource(Res.string.card_meeting_outside_town)
        QuestionTopic.BACKPACK_LOCATION -> stringResource(Res.string.card_backpack)
        QuestionTopic.PET_CARETAKER -> stringResource(Res.string.card_pet, subject())
        QuestionTopic.NEAREST_SHELTER -> stringResource(Res.string.card_shelter)
    }

@Composable
fun PlaceKind.label(): String =
    stringResource(
        when (this) {
            PlaceKind.NEAR_HOME -> Res.string.place_near_home
            PlaceKind.OUTSIDE_TOWN -> Res.string.place_outside_town
            PlaceKind.SHELTER -> Res.string.place_shelter
            PlaceKind.OTHER -> Res.string.place_other
        },
    )

@Composable
fun SupplyCategory.label(): String =
    stringResource(
        when (this) {
            SupplyCategory.HOME_SUPPLY -> Res.string.supply_home
            SupplyCategory.EVACUATION_BACKPACK -> Res.string.supply_backpack
        },
    )

@Composable
fun MemberRole.label(): String =
    stringResource(
        when (this) {
            MemberRole.ADULT -> Res.string.role_adult
            MemberRole.CHILD -> Res.string.role_child
        },
    )

@Composable
fun contactReach(outside: Boolean): String =
    stringResource(if (outside) Res.string.contact_outside else Res.string.contact_local)
