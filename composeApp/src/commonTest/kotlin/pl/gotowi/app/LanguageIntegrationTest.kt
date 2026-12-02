package pl.gotowi.app

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import pl.gotowi.data.storage.InMemoryTextStore
import pl.gotowi.data.storage.JsonPlanStorage
import pl.gotowi.data.storage.TextStore
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.storage.PlanLoadResult
import pl.gotowi.domain.storage.PlanStorage
import pl.gotowi.ui.editor.EditorIntent
import pl.gotowi.ui.editor.Section
import pl.gotowi.ui.onboarding.DemoText
import pl.gotowi.ui.onboarding.WelcomeIntent
import pl.gotowi.ui.onboarding.sampleDemoText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LanguageIntegrationTest {
    private val householdText = InMemoryTextStore()
    private val household = JsonPlanStorage(householdText)
    private val demo = JsonPlanStorage(InMemoryTextStore())
    private val preference = InMemoryTextStore()

    @Test
    fun firstLaunchFollowsSystemAndBothExplicitChoicesSurviveRestart() =
        runTest {
            household.save(Fixtures.completePlan)
            val original = householdText.read()
            val services = AppContainer(household, demo, preference)
            var app = AppStores(services, this)
            assertNull(app.session.language)
            assertNull(preference.read())
            for (tag in listOf("pl", "en")) {
                app.session.chooseLanguage(tag)
                assertEquals(tag, preference.read())
                app = AppStores(services, this)
                assertEquals(tag, app.session.language)
                assertEquals(Fixtures.completePlan, app.session.plan)
            }
            assertEquals(original, householdText.read())
            assertEquals(PlanLoadResult.Empty, demo.load())
        }

    @Test
    fun unreadablePreferenceFallsBackToSystemAndOpensTheHousehold() =
        runTest {
            household.save(Fixtures.completePlan)
            preference.write("pl")
            val unavailable =
                object : TextStore by preference {
                    override suspend fun read(): String = throw IOException("unavailable")
                }
            val app = AppStores(AppContainer(household, demo, unavailable), this)
            assertNull(app.session.language)
            assertEquals(Screen.Editor(), app.navigator.screen)
            assertEquals(Fixtures.completePlan, app.session.plan)
            assertEquals("pl", preference.read())
        }

    @Test
    fun activeDemoIsRebuiltInBothDirectionsAndItsOldScreensAreDiscarded() =
        runTest {
            household.save(Fixtures.completePlan)
            val original = householdText.read()
            val polish = sampleDemoText.copy(gate = "Brama parku", aunt = "Ciocia Ewa", water = "Woda pitna")
            val services = AppContainer(household, demo, preference) { if (it == "pl") polish else sampleDemoText }
            val app = AppStores(services, this)
            app.session.open(true)
            for ((tag, text) in listOf("pl" to polish, "en" to sampleDemoText)) {
                app.editor.send(assertIs<Screen.Editor>(app.navigator.screen), EditorIntent.Open(Section.PLACES))
                app.session.chooseLanguage(tag)
                assertEquals(Screen.Editor(), app.navigator.screen)
                assertTrue(app.session.demo)
                val plan = app.session.plan
                assertEquals(text.gate, plan.places.first().name)
                assertEquals(text.aunt, plan.contacts.first().name)
                assertEquals(text.water, plan.supplies.first().name)
                assertEquals(PlanLoadResult.Loaded(plan), demo.load())
                assertEquals(original, householdText.read())
            }
            app.back()
            assertEquals(Fixtures.completePlan, app.session.plan)
        }

    @Test
    fun existingDemoUsesTheNewLanguageAfterSwitchingFromWelcome() =
        runTest {
            val polish = sampleDemoText.copy(household = "Rodzina Kowalskich")
            val services = AppContainer(household, demo, preference) { if (it == "pl") polish else sampleDemoText }
            val app = AppStores(services, this)
            app.session.chooseLanguage("en")
            app.welcome.send(assertIs<Screen.Welcome>(app.navigator.screen), WelcomeIntent.Demo)
            assertEquals(sampleDemoText.household, app.session.plan.household.name)
            app.back()
            app.session.chooseLanguage("pl")
            app.welcome.send(assertIs<Screen.Welcome>(app.navigator.screen), WelcomeIntent.Demo)
            assertEquals(polish.household, app.session.plan.household.name)
        }

    @Test
    fun restartAfterFailedReseedOpensDemoInTheSavedLanguage() =
        runTest {
            val interruptedDemo =
                object : PlanStorage by demo {
                    override suspend fun save(plan: Plan) {
                        if (plan.household.name == "Rodzina Kowalskich") throw IOException("full")
                        demo.save(plan)
                    }
                }
            val text: suspend (String?) -> DemoText = {
                if (it == "pl") sampleDemoText.copy(household = "Rodzina Kowalskich") else sampleDemoText
            }
            val app = AppStores(AppContainer(household, interruptedDemo, preference, text), this)
            app.session.chooseLanguage("en")
            app.welcome.send(assertIs<Screen.Welcome>(app.navigator.screen), WelcomeIntent.Demo)
            app.session.chooseLanguage("pl")
            assertEquals(Effect.Problem.SAVE, app.session.error?.problem)
            val restarted = AppStores(AppContainer(household, demo, preference, text), this)
            assertEquals("pl", restarted.session.language)
            restarted.welcome.send(assertIs<Screen.Welcome>(restarted.navigator.screen), WelcomeIntent.Demo)
            assertEquals("Rodzina Kowalskich", restarted.session.plan.household.name)
        }

    @Test
    fun languageChoiceDuringStartupIsAppliedAfterTheStoredLanguageLoads() =
        runTest {
            val release = CompletableDeferred<String>()
            val delayed =
                object : TextStore by preference {
                    override suspend fun read() = release.await()
                }
            val app = AppStores(AppContainer(household, demo, delayed), this)
            assertEquals(Screen.Loading, app.navigator.screen)
            app.session.chooseLanguage("en")
            release.complete("pl")
            testScheduler.runCurrent()
            assertEquals("en", app.session.language)
            assertIs<Screen.Welcome>(app.navigator.screen)
            assertEquals("en", preference.read())
        }

    @Test
    fun languageChoiceDuringSaveIsAppliedAfterThePlanIsWritten() =
        runTest {
            val release = CompletableDeferred<Unit>()
            val delayed =
                object : PlanStorage by household {
                    override suspend fun save(plan: Plan) {
                        release.await()
                        household.save(plan)
                    }
                }
            val session = AppStores(AppContainer(delayed, demo, preference), this).session
            session.save(Fixtures.completePlan) {}
            assertTrue(session.busy)
            session.chooseLanguage("pl")
            assertNull(preference.read())

            release.complete(Unit)
            testScheduler.runCurrent()
            assertEquals(PlanLoadResult.Loaded(Fixtures.completePlan), household.load())
            assertEquals("pl", preference.read())
            assertEquals("pl", session.language)
        }

    @Test
    fun failedPreferenceWriteKeepsThePreviousLanguageAndDemo() =
        runTest {
            val full =
                object : TextStore by preference {
                    override suspend fun write(text: String): Unit = throw IOException("full")
                }
            val app = AppStores(AppContainer(household, demo, full) { sampleDemoText }, this)
            app.session.open(true)
            val original = app.session.plan
            app.session.chooseLanguage("pl")
            assertNull(app.session.language)
            assertEquals(Effect.Problem.LANGUAGE, app.session.error?.problem)
            assertEquals(PlanLoadResult.Loaded(original), demo.load())
        }

    @Test
    fun failedReseedCanRetryEvenWhenAnOlderDemoExists() =
        runTest {
            var full = false
            val flakyDemo =
                object : PlanStorage by demo {
                    override suspend fun save(plan: Plan) {
                        if (full) throw IOException("full")
                        demo.save(plan)
                    }
                }
            val services = AppContainer(household, flakyDemo, preference) { sampleDemoText.copy(gate = it ?: "system") }
            val app = AppStores(services, this)
            app.session.open(true)
            full = true
            app.session.chooseLanguage("pl")
            assertEquals(Screen.Loading, app.navigator.screen)
            assertEquals(Effect.Problem.SAVE, app.session.error?.problem)
            full = false
            app.session.retryOpen()
            assertEquals(
                "pl",
                app.session.plan.places
                    .first()
                    .name,
            )
            assertEquals(PlanLoadResult.Loaded(app.session.plan), demo.load())
            assertEquals(PlanLoadResult.Empty, household.load())
        }
}
