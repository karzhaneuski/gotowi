package pl.gotowi.app

import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import pl.gotowi.data.storage.InMemoryTextStore
import pl.gotowi.data.storage.JsonPlanStorage
import pl.gotowi.data.storage.PlanJsonCodec
import pl.gotowi.data.storage.TextStore
import pl.gotowi.domain.Fixtures
import pl.gotowi.ui.onboarding.sampleDemoText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class DemoSeedStorageTest {
    private val household = InMemoryTextStore()
    private val demo = InMemoryTextStore()
    private val preference = InMemoryTextStore("en")

    @Test
    fun matchingLanguageAfterRestartKeepsEditsAndDoesNotRewriteEitherFile() =
        runTest {
            fun start() =
                AppStores(
                    AppContainer(JsonPlanStorage(household), JsonPlanStorage(demo), preference) { sampleDemoText },
                    this,
                )
            JsonPlanStorage(household).save(Fixtures.completePlan)
            val originalHousehold = household.read()
            val app = start()
            app.session.open(true)
            val edited = app.session.plan.copy(supplies = emptyList())
            app.session.save(edited) {}
            val savedDemo = requireNotNull(demo.read())
            val document = Json.parseToJsonElement(savedDemo).jsonObject
            assertEquals(JsonPrimitive("en"), document["demoSeedLanguage"])
            assertFalse("demoSeedLanguage" in document.getValue("plan").jsonObject)
            assertFalse("demoSeedLanguage" in Json.parseToJsonElement(requireNotNull(originalHousehold)).jsonObject)

            val restarted = start()
            restarted.session.open(true)
            assertEquals(edited, restarted.session.plan)
            assertEquals(savedDemo, demo.read())
            assertEquals(originalHousehold, household.read())
        }

    @Test
    fun interruptedWriteKeepsThePreviousPlanAndLanguageTogetherUntilNextOpen() =
        runTest {
            var full = false
            val disk =
                object : TextStore by demo {
                    override suspend fun write(text: String) {
                        if (full) throw IOException("full")
                        demo.write(text)
                    }
                }

            fun start() =
                AppStores(
                    AppContainer(JsonPlanStorage(household), JsonPlanStorage(disk), preference) {
                        sampleDemoText.copy(household = requireNotNull(it))
                    },
                    this,
                )
            val app = start()
            app.session.open(true)
            val english = requireNotNull(demo.read())
            full = true
            app.session.chooseLanguage("pl")
            assertEquals(Effect.Problem.SAVE, app.session.error?.problem)
            assertEquals(english, demo.read())

            full = false
            val restarted = start()
            restarted.session.open(true)
            assertNull(restarted.session.error)
            assertEquals("pl", restarted.session.plan.household.name)
            val document = Json.parseToJsonElement(requireNotNull(demo.read())).jsonObject
            assertEquals(JsonPrimitive("pl"), document["demoSeedLanguage"])
            assertNull(household.read())
        }

    @Test
    fun missingMalformedAndUnknownSeedLanguagesAreReplacedSilently() =
        runTest {
            val legacy = Json.parseToJsonElement(PlanJsonCodec().encode(Fixtures.completePlan)).jsonObject
            for (metadata in listOf(null, JsonObject(emptyMap()), JsonPrimitive("unknown"))) {
                val fields = if (metadata == null) legacy else legacy + ("demoSeedLanguage" to metadata)
                demo.write(JsonObject(fields).toString())
                val app =
                    AppStores(
                        AppContainer(JsonPlanStorage(household), JsonPlanStorage(demo), preference) { sampleDemoText },
                        this,
                    )
                app.session.open(true)

                assertEquals(Screen.Editor(), app.navigator.screen)
                assertNull(app.session.error)
                assertEquals(sampleDemoText.household, app.session.plan.household.name)
                val document = Json.parseToJsonElement(requireNotNull(demo.read())).jsonObject
                assertEquals(JsonPrimitive("en"), document["demoSeedLanguage"])
                assertNull(household.read())
            }
        }
}
