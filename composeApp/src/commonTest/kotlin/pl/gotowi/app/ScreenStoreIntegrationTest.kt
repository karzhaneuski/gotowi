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
import pl.gotowi.ui.editor.EntryForm
import pl.gotowi.ui.editor.Section
import pl.gotowi.ui.editor.entries
import pl.gotowi.ui.onboarding.WelcomeIntent
import pl.gotowi.ui.onboarding.sampleDemoText
import pl.gotowi.ui.rehearsal.Attendance
import pl.gotowi.ui.rehearsal.DrillIntent
import pl.gotowi.ui.rehearsal.RevealIntent
import pl.gotowi.ui.rehearsal.detailIndex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScreenStoreIntegrationTest {
    private val storage = JsonPlanStorage(InMemoryTextStore())
    private val demo = JsonPlanStorage(InMemoryTextStore())

    @Test
    fun rapidInputBeforeRecompositionKeepsBothOnboardingFields() =
        runTest {
            val app = AppStores(AppContainer(storage, demo), this)
            app.welcome.send(assertIs<Screen.Welcome>(app.navigator.screen), WelcomeIntent.Start)
            val send = app.welcome.formInput(assertIs<Screen.Welcome>(app.navigator.screen))
            val name = "AndroidQA"
            for (end in 1..name.length) send(WelcomeIntent.Name(name.take(end)))
            send(WelcomeIntent.Person("Anna"))
            assertEquals(Screen.Welcome(creating = true, household = name, memberName = "Anna"), app.navigator.screen)
            app.back()
            send(WelcomeIntent.Name("old callback"))
            assertEquals(Screen.Welcome(), app.navigator.screen)
        }

    @Test
    fun sequentialFieldEditsUseTheLatestEditorDraftAndIgnoreClosedForms() =
        runTest {
            storage.save(Fixtures.completePlan)
            val app = AppStores(AppContainer(storage, demo), this)
            val root = assertIs<Screen.Editor>(app.navigator.screen)
            app.editor.send(root, EditorIntent.Open(Section.CONTACTS))
            val section = assertIs<Screen.Editor>(app.navigator.screen)
            app.editor.send(section, EditorIntent.Edit(EntryForm()))
            val edit = app.editor.formInput(assertIs<Screen.Editor>(app.navigator.screen))
            edit(EditorIntent.Change(name = "A"))
            edit(EditorIntent.Change(detail = "123"))
            edit(EditorIntent.Change(name = "Anna"))
            edit(EditorIntent.Change(name = "Anna"))
            edit(EditorIntent.Change(outside = true))
            assertEquals(
                EntryForm(name = "Anna", detail = "123", outside = true),
                assertIs<Screen.Editor>(app.navigator.screen).form,
            )
            app.back()
            app.editor.send(section, EditorIntent.Edit(EntryForm()))
            edit(EditorIntent.Change(name = "old callback"))
            assertEquals(EntryForm(), assertIs<Screen.Editor>(app.navigator.screen).form)
        }

    @Test
    fun failedSaveShowsSafeErrorPreservesTheDraftAndAllowsARetry() =
        runTest {
            storage.save(Fixtures.completePlan)
            var fail = true
            val flaky =
                object : PlanStorage by storage {
                    override suspend fun save(plan: Plan) {
                        if (fail) throw IOException("/private/household/path")
                        storage.save(plan)
                    }
                }
            val app = AppStores(AppContainer(flaky, demo), this)

            fun editor(intent: EditorIntent) = app.editor.send(app.navigator.screen as Screen.Editor, intent)
            editor(EditorIntent.Open(Section.MEMBERS))
            editor(
                EditorIntent.Edit(
                    app.session.plan
                        .entries(Section.MEMBERS)
                        .first(),
                ),
            )
            val draft = app.navigator.screen
            editor(EditorIntent.Delete)
            assertEquals(
                Effect.ShowError(Effect.Problem.SAVE),
                app.session.error,
            )
            assertEquals(Fixtures.completePlan, app.session.plan)
            assertEquals(draft, app.navigator.screen)
            assertFalse(app.session.busy)
            app.session.dismissError()
            fail = false
            editor(EditorIntent.Delete)
            assertEquals(Screen.Editor(Section.MEMBERS), app.navigator.screen)
            assertFalse(
                app.session.plan.household.members
                    .contains(Fixtures.anna),
            )
            assertTrue(
                app.session.plan.decisions
                    .none { it.question == Fixtures.olaPickupKey },
            )
            assertEquals(PlanLoadResult.Loaded(app.session.plan), storage.load())
        }

    @Test
    fun transientReadFailureOffersRetryWithoutResettingData() =
        runTest {
            val unreadable =
                object : TextStore by InMemoryTextStore() {
                    override suspend fun read(): String = throw IOException("sensitive path")
                }
            val app = AppStores(AppContainer(JsonPlanStorage(unreadable), demo), this)
            assertEquals(Screen.Loading, app.navigator.screen)
            assertEquals(
                Effect.ShowError(Effect.Problem.OPEN),
                app.session.error,
            )
        }

    @Test
    fun malformedDataOffersExplicitResetAndHidesParserDetails() =
        runTest {
            val corrupted = JsonPlanStorage(InMemoryTextStore("{ private content"))
            val app = AppStores(AppContainer(corrupted, demo), this)
            assertEquals(
                Effect.ShowError(Effect.Problem.DAMAGED, canReset = true),
                app.session.error,
            )
            app.session.resetUnreadable()
            assertIs<Screen.Welcome>(app.navigator.screen)
            assertNull(app.session.error)
        }

    @Test
    fun programmingErrorsSurface() {
        assertFailsWith<IllegalStateException> {
            runTest {
                val broken =
                    object : PlanStorage by storage {
                        override suspend fun load(): PlanLoadResult = error("invariant violated")
                    }
                AppStores(AppContainer(broken, demo), this)
            }
        }
    }

    @Test
    fun queuedHouseholdSaveFinishesBeforeOpeningDemo() =
        runTest {
            val session = AppStores(AppContainer(storage, demo) { sampleDemoText }, this).session
            val original = Fixtures.completePlan
            val updated = original.copy(supplies = emptyList())
            session.save(original) {
                session.save(updated) {}
                session.open(true)
            }
            testScheduler.runCurrent()
            assertEquals(PlanLoadResult.Loaded(updated), storage.load())
            assertTrue(session.demo)
            assertEquals(sampleDemoText.household, session.plan.household.name)
            assertEquals(PlanLoadResult.Loaded(session.plan), demo.load())
        }

    @Test
    fun busySaveSuppressesDuplicateAndStaleNavigation() =
        runTest {
            storage.save(Fixtures.completePlan)
            val release = CompletableDeferred<Unit>()
            var writes = 0
            val blocked =
                object : PlanStorage by storage {
                    override suspend fun save(plan: Plan) {
                        writes++
                        release.await()
                        storage.save(plan)
                    }
                }
            val app = AppStores(AppContainer(blocked, demo), this)
            val root = assertIs<Screen.Editor>(app.navigator.screen)
            app.editor.send(root, EditorIntent.Open(Section.SUPPLIES))
            val page = assertIs<Screen.Editor>(app.navigator.screen)
            val toggle =
                EditorIntent.Toggle(
                    app.session.plan
                        .entries(Section.SUPPLIES)
                        .first(),
                )
            app.editor.send(page, toggle)
            app.editor.send(page, toggle)
            app.back()
            assertEquals(page, app.navigator.screen)
            release.complete(Unit)
            testScheduler.runCurrent()
            app.editor.send(root, EditorIntent.Readiness)
            assertEquals(page, app.navigator.screen)
            assertFalse(app.session.busy)
            assertEquals(1, writes)
        }

    @Test
    fun demoCanRehearseWithAbsentMemberResolveAndReturnWithoutWritingTheHouseholdFile() =
        runTest {
            val app = AppStores(AppContainer(storage, demo) { sampleDemoText }, this)
            app.welcome.send(assertIs<Screen.Welcome>(app.navigator.screen), WelcomeIntent.Demo)
            val root = assertIs<Screen.Editor>(app.navigator.screen)
            val household = app.session.plan.household.members
            val absent = household.last()
            val members = Attendance(household).toggle(absent.id).participants
            val questions = app.services.engine.questionsFor(app.session.plan)
            app.editor.send(root, EditorIntent.StartWith(members, questions))
            for (member in members) {
                val handoff = assertIs<Screen.Drill>(app.navigator.screen)
                assertTrue(handoff.handoff)
                assertEquals(member, handoff.members[handoff.memberIndex])
                app.drill.send(handoff, DrillIntent.Ready)
                for (question in questions) {
                    app.drill.send(
                        assertIs<Screen.Drill>(app.navigator.screen),
                        DrillIntent.Choose(question.options.first()),
                    )
                }
            }
            val summary = assertIs<Screen.Reveal>(app.navigator.screen)
            assertNull(summary.detailIndex)
            assertEquals(
                members.map { it.id },
                app.session.plan.rehearsals
                    .last()
                    .participants,
            )
            val first = questions.first()
            val choice = first.options.last()
            val beforeReview = app.session.plan
            app.reveal.send(summary, RevealIntent.Agree(choice))
            assertEquals(beforeReview, app.session.plan)
            app.reveal.send(summary, RevealIntent.Show(0))
            app.reveal.send(assertIs<Screen.Reveal>(app.navigator.screen), RevealIntent.Agree(choice, 0))
            assertEquals(
                choice.ref,
                app.session.plan.decisions
                    .single { it.question == first.key }
                    .option,
            )
            assertEquals(2, app.session.plan.rehearsals.size)
            assertEquals(PlanLoadResult.Loaded(app.session.plan), demo.load())
            app.back()
            assertEquals(summary.copy(saved = setOf(first.key)), app.navigator.screen)
            app.back()
            app.back()
            assertIs<Screen.Welcome>(app.navigator.screen)
            assertEquals(PlanLoadResult.Empty, storage.load())
        }

    @Test
    fun unreadableOrOutdatedDemoIsReseededSilently() =
        runTest {
            for (text in listOf("{ damaged demo", LEGACY_PLAN)) {
                val brokenDemo = JsonPlanStorage(InMemoryTextStore(text))
                val app = AppStores(AppContainer(storage, brokenDemo) { sampleDemoText }, this)
                app.welcome.send(assertIs<Screen.Welcome>(app.navigator.screen), WelcomeIntent.Demo)

                assertNull(app.session.error)
                assertTrue(app.session.demo)
                assertIs<Screen.Editor>(app.navigator.screen)
                assertEquals(PlanLoadResult.Loaded(app.session.plan), brokenDemo.load())
            }
            assertEquals(PlanLoadResult.Empty, storage.load())
        }

    @Test
    fun outdatedHouseholdPlanStillRequiresExplicitReset() =
        runTest {
            val legacy = InMemoryTextStore(LEGACY_PLAN)
            val app = AppStores(AppContainer(JsonPlanStorage(legacy), demo), this)

            assertEquals(Screen.Loading, app.navigator.screen)
            assertEquals(true, app.session.error?.canReset)
            assertEquals(LEGACY_PLAN, legacy.read())
        }

    private companion object {
        const val LEGACY_PLAN = """{"schemaVersion":1,"plan":{"household":{"name":"Old"}}}"""
    }
}
