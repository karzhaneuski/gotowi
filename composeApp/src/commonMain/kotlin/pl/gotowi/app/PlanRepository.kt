package pl.gotowi.app

import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.rehearsal.RehearsalEngine
import pl.gotowi.domain.storage.PlanLoadResult
import pl.gotowi.domain.storage.PlanStorage

/** Exposes normalized plans to screens and persists edits only after pruning obsolete decisions. */
class PlanRepository(
    private val storage: PlanStorage,
    private val engine: RehearsalEngine,
) {
    suspend fun load(): PlanLoadResult =
        when (val result = storage.load()) {
            is PlanLoadResult.Loaded -> PlanLoadResult.Loaded(engine.pruneDecisions(result.plan))
            else -> result
        }

    suspend fun save(plan: Plan): Plan {
        val normalized = engine.pruneDecisions(plan)
        storage.save(normalized)
        return normalized
    }

    suspend fun clear() = storage.clear()
}
