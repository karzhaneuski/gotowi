package pl.gotowi.data.storage

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.storage.PlanLoadResult

/** Converts a [Plan] to and from its versioned JSON document. */
class PlanJsonCodec {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun encode(plan: Plan): String =
        json.encodeToString(StoredPlan.serializer(), StoredPlan(StoredPlan.CURRENT_SCHEMA_VERSION, plan))

    fun decode(text: String): PlanLoadResult =
        try {
            val stored = json.decodeFromString(StoredPlan.serializer(), text)
            if (stored.schemaVersion != StoredPlan.CURRENT_SCHEMA_VERSION) {
                PlanLoadResult.Corrupted("Unsupported plan format (schema ${stored.schemaVersion})")
            } else {
                PlanLoadResult.Loaded(stored.plan)
            }
        } catch (e: SerializationException) {
            PlanLoadResult.Corrupted(e.message ?: "Malformed plan file")
        } catch (e: IllegalArgumentException) {
            PlanLoadResult.Corrupted(e.message ?: "Invalid plan file")
        }
}
