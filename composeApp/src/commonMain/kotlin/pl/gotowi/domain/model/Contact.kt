package pl.gotowi.domain.model

import kotlinx.serialization.Serializable

/** A person outside the household the family can call in a crisis. */
@Serializable
data class Contact(
    val id: ContactId,
    val name: String,
    val phone: String,
    /** True for a contact living outside the city — the one to call when local lines are overloaded. */
    val isOutsideTown: Boolean = false,
)
