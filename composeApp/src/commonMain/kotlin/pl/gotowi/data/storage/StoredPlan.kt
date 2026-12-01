package pl.gotowi.data.storage

import kotlinx.serialization.Serializable
import pl.gotowi.domain.model.Plan

/** On-disk envelope; the schema version allows migrations once the format changes. */
@Serializable
internal data class StoredPlan(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val plan: Plan,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}
