package pl.gotowi.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A reference to an element of the plan that can be chosen as an answer.
 * Answers are references, never free text, so comparison is exact and deterministic.
 */
@Serializable
sealed interface OptionRef {
    @Serializable
    @SerialName("place")
    data class PlaceOption(
        val id: PlaceId,
    ) : OptionRef

    @Serializable
    @SerialName("member")
    data class MemberOption(
        val id: MemberId,
    ) : OptionRef

    @Serializable
    @SerialName("contact")
    data class ContactOption(
        val id: ContactId,
    ) : OptionRef
}
