package pl.gotowi.app

import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.rehearsal.RehearsalEngine
import pl.gotowi.domain.storage.PlanLoadResult
import pl.gotowi.domain.storage.PlanStorage
import pl.gotowi.domain.storage.withDemoSeedLanguage

/** Exposes normalized plans to screens and persists edits only after pruning obsolete decisions. */
class PlanRepository(
    private val storage: PlanStorage,
    private val engine: RehearsalEngine,
) {
    suspend fun load(demoSeedLanguage: String? = null): PlanLoadResult =
        when (val result = withDemoSeedLanguage(demoSeedLanguage) { storage.load() }) {
            is PlanLoadResult.Loaded -> PlanLoadResult.Loaded(engine.pruneDecisions(result.plan))
            else -> result
        }

    suspend fun save(
        plan: Plan,
        demoSeedLanguage: String? = null,
    ): Plan {
        val normalized = engine.pruneDecisions(plan)
        withDemoSeedLanguage(demoSeedLanguage) { storage.save(normalized) }
        return normalized
    }

    suspend fun clear() = storage.clear()
}
