package pl.gotowi.app

import kotlinx.io.files.Path
import pl.gotowi.data.storage.FileTextStore
import pl.gotowi.data.storage.JsonPlanStorage

/** Stores the household, demo and language preference in the platform's data directory. */
fun fileAppContainer(directory: Path): AppContainer =
    AppContainer(
        JsonPlanStorage(FileTextStore(Path(directory, "plan.json"))),
        JsonPlanStorage(FileTextStore(Path(directory, "demo.json"))),
        FileTextStore(Path(directory, "language.txt")),
    )
