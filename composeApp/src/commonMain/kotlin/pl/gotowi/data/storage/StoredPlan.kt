package pl.gotowi.data.storage

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import pl.gotowi.domain.model.Plan

/** On-disk envelope; the schema version allows migrations once the format changes. */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class StoredPlan(
    val schemaVersion: Int,
    val plan: Plan,
    // Household reads ignore this field even when an imported document has malformed demo metadata.
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val demoSeedLanguage: JsonElement? = null,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}
