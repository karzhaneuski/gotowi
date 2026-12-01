package pl.gotowi.app

import kotlinx.io.files.Path
import pl.gotowi.data.storage.FileTextStore
import pl.gotowi.data.storage.JsonPlanStorage
import pl.gotowi.ui.onboarding.localizedDemoText

/** Creates the two independent file-backed plans for an Android or desktop installation. */
fun fileAppContainer(directory: Path): AppContainer =
    AppContainer(
        JsonPlanStorage(FileTextStore(Path(directory, "plan.json"))),
        JsonPlanStorage(FileTextStore(Path(directory, "demo.json"))),
        FileTextStore(Path(directory, "language.txt")),
        ::localizedDemoText,
    )
