package pl.gotowi.domain.model

import kotlinx.serialization.Serializable

/**
 * The household crisis plan — the aggregate root that is persisted as a whole.
 *
 * Places and contacts are the vocabulary of possible answers; [decisions] record
 * which of them the household agreed on for each question.
 */
@Serializable
data class Plan(
    val household: Household,
    val places: List<Place> = emptyList(),
    val contacts: List<Contact> = emptyList(),
    val decisions: List<PlannedAnswer> = emptyList(),
    val supplies: List<SupplyItem> = emptyList(),
    /** Completed rehearsals, oldest first. */
    val rehearsals: List<RehearsalResult> = emptyList(),
)
