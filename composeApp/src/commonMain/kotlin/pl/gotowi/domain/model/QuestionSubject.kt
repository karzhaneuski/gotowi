package pl.gotowi.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Identifies the person or animal a question concerns, independently of its display name. */
@Serializable
sealed interface QuestionSubject {
    @Serializable
    @SerialName("none")
    data object None : QuestionSubject

    @Serializable
    @SerialName("child")
    data class Child(
        val id: MemberId,
    ) : QuestionSubject

    @Serializable
    @SerialName("pet")
    data class Pet(
        val id: PetId,
    ) : QuestionSubject
}
