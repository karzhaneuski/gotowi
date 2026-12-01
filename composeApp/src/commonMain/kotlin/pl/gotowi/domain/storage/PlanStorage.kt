package pl.gotowi.domain.storage

import pl.gotowi.domain.model.Plan

/**
 * Persists the single household plan. Implementations live in the data layer
 * (JSON file on Android/Desktop, browser storage or in-memory on web).
 */
interface PlanStorage {
    /** Reads the plan. A storage [kotlinx.io.IOException] propagates separately from malformed data. */
    suspend fun load(): PlanLoadResult

    /** Persists [plan]. May throw [kotlinx.io.IOException] if the write fails. */
    suspend fun save(plan: Plan)

    suspend fun clear()
}

/** Outcome of [PlanStorage.load]; corrupted data is reported, not thrown, so the UI can offer a reset. */
sealed interface PlanLoadResult {
    data object Empty : PlanLoadResult

    data class Loaded(
        val plan: Plan,
    ) : PlanLoadResult

    data class Corrupted(
        val reason: String,
    ) : PlanLoadResult
}
