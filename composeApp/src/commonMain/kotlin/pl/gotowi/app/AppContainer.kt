package pl.gotowi.app

import kotlinx.io.files.Path
import pl.gotowi.data.storage.FileTextStore
import pl.gotowi.data.storage.JsonPlanStorage
import pl.gotowi.domain.readiness.DefaultReadinessScorer
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.domain.time.Clock

class AppContainer(
    directory: Path,
) {
    val engine = DefaultRehearsalEngine()
    val scorer = DefaultReadinessScorer(engine)
    val clock = Clock.System
    val storage = JsonPlanStorage(FileTextStore(Path(directory, "plan.json")))
    val demoStorage = JsonPlanStorage(FileTextStore(Path(directory, "demo.json")))
}
