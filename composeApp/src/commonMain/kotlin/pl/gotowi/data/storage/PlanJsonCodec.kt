package pl.gotowi.data.storage

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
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

    fun encode(
        plan: Plan,
        demoSeedLanguage: String? = null,
    ): String =
        json.encodeToString(
            StoredPlan.serializer(),
            StoredPlan(StoredPlan.CURRENT_SCHEMA_VERSION, plan, demoSeedLanguage?.let(::JsonPrimitive)),
        )

    fun decode(
        text: String,
        expectedDemoLanguage: String? = null,
    ): PlanLoadResult =
        try {
            val stored = json.decodeFromString(StoredPlan.serializer(), text)
            if (stored.schemaVersion != StoredPlan.CURRENT_SCHEMA_VERSION) {
                PlanLoadResult.Corrupted("Unsupported plan format (schema ${stored.schemaVersion})")
            } else if (expectedDemoLanguage != null && stored.demoSeedLanguage != JsonPrimitive(expectedDemoLanguage)) {
                PlanLoadResult.Empty
            } else {
                PlanLoadResult.Loaded(stored.plan)
            }
        } catch (_: SerializationException) {
            PlanLoadResult.Corrupted("Malformed plan file")
        }
}
