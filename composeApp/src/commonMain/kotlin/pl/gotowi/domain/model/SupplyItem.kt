package pl.gotowi.domain.model

import kotlinx.serialization.Serializable

/** One checklist entry for the home supply or the evacuation backpack. */
@Serializable
data class SupplyItem(
    val id: SupplyItemId,
    val name: String,
    val category: SupplyCategory,
    val isChecked: Boolean = false,
    /** True for items pre-filled by the app as suggestions, false for items the user added. */
    val isSuggestion: Boolean = false,
)

/** Which checklist a [SupplyItem] belongs to. */
@Serializable
enum class SupplyCategory {
    /** Supplies for at least 3 days at home. */
    HOME_SUPPLY,

    /** Evacuation backpack ready to grab. */
    EVACUATION_BACKPACK,
}
