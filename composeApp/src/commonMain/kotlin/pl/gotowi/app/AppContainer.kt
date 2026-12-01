package pl.gotowi.app

import pl.gotowi.data.storage.InMemoryTextStore
import pl.gotowi.data.storage.TextStore
import pl.gotowi.domain.readiness.DefaultReadinessScorer
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.domain.storage.PlanStorage
import pl.gotowi.domain.time.Clock
import pl.gotowi.ui.onboarding.DemoText
import pl.gotowi.ui.onboarding.localizedDemoText

/** [demoText] supplies localized sample data and can be replaced in tests. */
class AppContainer(
    storage: PlanStorage,
    demoStorage: PlanStorage,
    val languageStore: TextStore = InMemoryTextStore(),
    val demoText: suspend (String?) -> DemoText = ::localizedDemoText,
) {
    val engine = DefaultRehearsalEngine()
    val repository = PlanRepository(storage, engine)
    val demoRepository = PlanRepository(demoStorage, engine)
    val scorer = DefaultReadinessScorer(engine)
    val clock = Clock.System
}
