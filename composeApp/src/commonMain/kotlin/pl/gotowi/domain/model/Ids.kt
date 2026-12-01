package pl.gotowi.domain.model

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

/** Stable identifier of a household [Member]. */
@Serializable
@JvmInline
value class MemberId(
    val value: String,
)

/** Stable identifier of a household [Pet]. */
@Serializable
@JvmInline
value class PetId(
    val value: String,
)

/** Stable identifier of a [Place]. */
@Serializable
@JvmInline
value class PlaceId(
    val value: String,
)

/** Stable identifier of an emergency [Contact]. */
@Serializable
@JvmInline
value class ContactId(
    val value: String,
)

/** Stable identifier of a [SupplyItem]. */
@Serializable
@JvmInline
value class SupplyItemId(
    val value: String,
)
