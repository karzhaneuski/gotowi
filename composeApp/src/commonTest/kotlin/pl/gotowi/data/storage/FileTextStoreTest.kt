package pl.gotowi.data.storage

import kotlinx.coroutines.test.runTest
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.files.SystemTemporaryDirectory
import pl.gotowi.domain.Fixtures.completePlan
import pl.gotowi.domain.storage.PlanLoadResult
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class FileTextStoreTest {
    private val dir = Path(SystemTemporaryDirectory, "gotowi-test-${Random.nextLong().toULong()}")
    private val file = Path(dir, "nested/plan.json")

    @AfterTest
    fun cleanUp() {
        listOf(file, Path(dir, "nested/plan.json.tmp"), Path(dir, "nested"), dir)
            .forEach { SystemFileSystem.delete(it, mustExist = false) }
    }

    @Test
    fun missingFileReadsAsNull() =
        runTest {
            assertNull(FileTextStore(file).read())
        }

    @Test
    fun writeCreatesDirectoriesAndReadsBack() =
        runTest {
            val store = FileTextStore(file)

            store.write("first")
            store.write("second")

            assertEquals("second", store.read())
            assertFalse(SystemFileSystem.exists(Path(dir, "nested/plan.json.tmp")))
        }

    @Test
    fun deleteRemovesTheFileAndToleratesMissingFile() =
        runTest {
            val store = FileTextStore(file)
            store.write("x")

            store.delete()
            store.delete()

            assertNull(store.read())
        }

    @Test
    fun planRoundTripsThroughARealFile() =
        runTest {
            val storage = JsonPlanStorage(FileTextStore(file))

            storage.save(completePlan)

            assertEquals(PlanLoadResult.Loaded(completePlan), JsonPlanStorage(FileTextStore(file)).load())
        }
}
