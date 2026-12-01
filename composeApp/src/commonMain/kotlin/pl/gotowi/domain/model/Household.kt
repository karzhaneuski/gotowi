package pl.gotowi.domain.model

import kotlinx.serialization.Serializable

/** The people (and animals) the plan is for. */
@Serializable
data class Household(
    val name: String,
    val members: List<Member> = emptyList(),
    val pets: List<Pet> = emptyList(),
)

/** A person in the household. Every member takes part in rehearsals. */
@Serializable
data class Member(
    val id: MemberId,
    val name: String,
    val role: MemberRole,
    /** Member's own phone number, as the gov.pl guide asks for every member's contact details. */
    val phone: String = "",
)

/** Children get "Who picks up …?" questions; only adults are offered as the answer. */
@Serializable
enum class MemberRole {
    ADULT,
    CHILD,
}

/** An animal someone must take care of during an evacuation. */
@Serializable
data class Pet(
    val id: PetId,
    val name: String,
    val species: String = "",
)
