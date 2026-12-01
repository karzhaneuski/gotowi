package pl.gotowi.data.storage

import kotlinx.coroutines.test.runTest
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.Fixtures.completePlan
import pl.gotowi.domain.Fixtures.day
import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.domain.storage.PlanLoadResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class JsonPlanStorageTest {
    private val engine = DefaultRehearsalEngine()

    /** A plan exercising every serialized type, including sealed answers and rehearsal history. */
    private val richPlan =
        run {
            val answers =
                listOf(
                    MemberAnswer(Fixtures.anna.id, Fixtures.nearHomeKey, Answer.Chosen(Fixtures.schoolGateRef)),
                    MemberAnswer(Fixtures.piotr.id, Fixtures.nearHomeKey, Answer.DontKnow),
                )
            val result = engine.evaluate(completePlan, listOf(Fixtures.anna.id, Fixtures.piotr.id), answers, day(3))
            completePlan.copy(rehearsals = listOf(result))
        }

    @Test
    fun savedPlanLoadsBackUnchanged() =
        runTest {
            val storage = JsonPlanStorage(InMemoryTextStore())

            storage.save(richPlan)

            assertEquals(PlanLoadResult.Loaded(richPlan), storage.load())
        }

    @Test
    fun nothingSavedLoadsAsEmpty() =
        runTest {
            assertEquals(PlanLoadResult.Empty, JsonPlanStorage(InMemoryTextStore()).load())
            assertEquals(PlanLoadResult.Empty, JsonPlanStorage(InMemoryTextStore("  ")).load())
        }

    @Test
    fun brokenJsonLoadsAsCorrupted() =
        runTest {
            assertIs<PlanLoadResult.Corrupted>(JsonPlanStorage(InMemoryTextStore("{ not json")).load())
        }

    @Test
    fun wellFormedJsonWithWrongShapeLoadsAsCorrupted() =
        runTest {
            assertIs<PlanLoadResult.Corrupted>(JsonPlanStorage(InMemoryTextStore("""{"plan": 42}""")).load())
        }

    @Test
    fun unknownEnumValueLoadsAsCorrupted() =
        runTest {
            val text = PlanJsonCodec().encode(completePlan).replace("\"NEAR_HOME\"", "\"ON_THE_MOON\"")

            assertIs<PlanLoadResult.Corrupted>(JsonPlanStorage(InMemoryTextStore(text)).load())
        }

    @Test
    fun planFromANewerSchemaLoadsAsCorrupted() =
        runTest {
            val text = PlanJsonCodec().encode(completePlan).replace("\"schemaVersion\": 2", "\"schemaVersion\": 99")

            assertIs<PlanLoadResult.Corrupted>(JsonPlanStorage(InMemoryTextStore(text)).load())
        }

    @Test
    fun legacyAndUnversionedPlansAreCorrupted() =
        runTest {
            val legacy = """{"schemaVersion":1,"plan":{"household":{"name":"Old"}}}"""
            val unversioned = """{"plan":{"household":{"name":"Old"}}}"""
            for (text in listOf(legacy, unversioned)) {
                assertIs<PlanLoadResult.Corrupted>(JsonPlanStorage(InMemoryTextStore(text)).load())
            }
        }

    @Test
    fun unknownFieldsAreIgnored() =
        runTest {
            val text = PlanJsonCodec().encode(completePlan).replaceFirst("{", """{"addedLater": true,""")

            assertEquals(PlanLoadResult.Loaded(completePlan), JsonPlanStorage(InMemoryTextStore(text)).load())
        }

    @Test
    fun clearRemovesTheSavedPlan() =
        runTest {
            val storage = JsonPlanStorage(InMemoryTextStore())
            storage.save(completePlan)

            storage.clear()

            assertEquals(PlanLoadResult.Empty, storage.load())
        }
}
