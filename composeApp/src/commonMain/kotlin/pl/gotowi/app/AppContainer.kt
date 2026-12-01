package pl.gotowi.app

import pl.gotowi.domain.readiness.DefaultReadinessScorer
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.domain.storage.PlanStorage
import pl.gotowi.domain.time.Clock

class AppContainer(
    storage: PlanStorage,
    demoStorage: PlanStorage,
) {
    val engine = DefaultRehearsalEngine()
    val repository = PlanRepository(storage, engine)
    val demoRepository = PlanRepository(demoStorage, engine)
    val scorer = DefaultReadinessScorer(engine)
    val clock = Clock.System
}
