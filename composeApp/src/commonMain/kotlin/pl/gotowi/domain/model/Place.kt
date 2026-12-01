package pl.gotowi.domain.model

import kotlinx.serialization.Serializable

/** A location the household refers to in its plan (meeting point, shelter, where the backpack is, …). */
@Serializable
data class Place(
    val id: PlaceId,
    val name: String,
    val kind: PlaceKind,
    /** Free-form address or directions; shown on the plan card only, never compared. */
    val details: String = "",
)

/** What role a [Place] plays in the plan. */
@Serializable
enum class PlaceKind {
    /** Meeting point close to home, for when the family is separated nearby. */
    NEAR_HOME,

    /** Meeting point outside town, for when the home area must be left. */
    OUTSIDE_TOWN,

    /** Nearest public shelter. */
    SHELTER,

    /** Anything else, e.g. "hallway closet" where the evacuation backpack is kept. */
    OTHER,
}
