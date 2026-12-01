package pl.gotowi.ui.rehearsal

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import pl.gotowi.domain.model.QuestionTopic
import pl.gotowi.resources.Res
import pl.gotowi.resources.count_agreed
import pl.gotowi.resources.count_different
import pl.gotowi.resources.count_unsure
import pl.gotowi.resources.next_question
import pl.gotowi.resources.people_and
import pl.gotowi.resources.split_backpack
import pl.gotowi.resources.split_contact
import pl.gotowi.resources.split_meeting
import pl.gotowi.resources.split_pet
import pl.gotowi.resources.split_pickup
import pl.gotowi.resources.split_shelter
import pl.gotowi.resources.unsure_backpack
import pl.gotowi.resources.unsure_contact
import pl.gotowi.resources.unsure_pet
import pl.gotowi.resources.unsure_pickup
import pl.gotowi.resources.unsure_where
import pl.gotowi.resources.view_readiness

internal data class ReviewAction(
    val label: StringResource,
    val intent: RevealIntent,
)

internal fun primaryAction(
    index: Int,
    lastIndex: Int,
): ReviewAction =
    if (index < lastIndex) {
        ReviewAction(Res.string.next_question, RevealIntent.Show(index + 1))
    } else {
        ReviewAction(Res.string.view_readiness, RevealIntent.Readiness)
    }

/** "2 different answers · 1 unsure · 4 agreed", with each count in its correct plural form. */
@Composable
internal fun OutcomeCounts.text(): String =
    listOf(
        pluralStringResource(Res.plurals.count_different, different, different),
        pluralStringResource(Res.plurals.count_unsure, unsure, unsure),
        pluralStringResource(Res.plurals.count_agreed, agreed, agreed),
    ).joinToString(" · ")

/** The consequence sentence; [subject] names the child or pet for pick-up and pet questions. */
@Composable
internal fun Consequence.text(subject: String): String {
    val names =
        if (people.size < 2) {
            people.joinToString()
        } else {
            stringResource(Res.string.people_and, people.dropLast(1).joinToString(", "), people.last())
        }
    return when (kind) {
        Consequence.Kind.SPLIT -> stringResource(topic.splitResource(), names, subject)
        Consequence.Kind.UNSURE -> pluralStringResource(topic.unsureResource(), people.size, names, subject)
    }
}

private fun QuestionTopic.splitResource(): StringResource =
    when (this) {
        QuestionTopic.MEETING_POINT_NEAR_HOME, QuestionTopic.MEETING_POINT_OUTSIDE_TOWN -> Res.string.split_meeting
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> Res.string.split_contact
        QuestionTopic.CHILD_PICKUP -> Res.string.split_pickup
        QuestionTopic.BACKPACK_LOCATION -> Res.string.split_backpack
        QuestionTopic.PET_CARETAKER -> Res.string.split_pet
        QuestionTopic.NEAREST_SHELTER -> Res.string.split_shelter
    }

private fun QuestionTopic.unsureResource(): PluralStringResource =
    when (this) {
        QuestionTopic.MEETING_POINT_NEAR_HOME,
        QuestionTopic.MEETING_POINT_OUTSIDE_TOWN,
        QuestionTopic.NEAREST_SHELTER,
        -> Res.plurals.unsure_where
        QuestionTopic.OUTSIDE_TOWN_CONTACT -> Res.plurals.unsure_contact
        QuestionTopic.CHILD_PICKUP -> Res.plurals.unsure_pickup
        QuestionTopic.BACKPACK_LOCATION -> Res.plurals.unsure_backpack
        QuestionTopic.PET_CARETAKER -> Res.plurals.unsure_pet
    }
