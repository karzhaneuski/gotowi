package pl.gotowi.app

import kotlinx.coroutines.test.runTest
import pl.gotowi.data.storage.InMemoryTextStore
import pl.gotowi.data.storage.JsonPlanStorage
import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.model.PlannedAnswer
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.domain.storage.PlanLoadResult
import kotlin.test.Test
import kotlin.test.assertEquals

class PlanRepositoryTest {
    private val engine = DefaultRehearsalEngine()
    private val household = Fixtures.completePlan.household.copy(pets = emptyList())
    private val stale =
        Fixtures.completePlan.copy(
            household = household,
            places = Fixtures.completePlan.places - Fixtures.schoolGate,
            decisions =
                Fixtures.decisions + PlannedAnswer(Fixtures.nearHomeKey, Fixtures.carParkRef) +
                    PlannedAnswer(Fixtures.nearHomeKey, Fixtures.carParkRef),
        )
    private val expected =
        Fixtures.decisions.filterNot { it.question in setOf(Fixtures.burekKey, Fixtures.nearHomeKey) } +
            PlannedAnswer(Fixtures.nearHomeKey, Fixtures.carParkRef)

    @Test
    fun loadDropsMissingSubjectAndOptionAndKeepsOneValidDecision() =
        runTest {
            val storage = JsonPlanStorage(InMemoryTextStore())
            storage.save(stale)
            assertEquals(
                PlanLoadResult.Loaded(stale.copy(decisions = expected)),
                PlanRepository(storage, engine).load(),
            )
        }

    @Test
    fun resolveAlsoPrunesUnrelatedDecisions() {
        val resolved =
            engine.resolve(
                stale,
                Fixtures.olaPickupKey,
                Fixtures.decisions
                    .single {
                        it.question ==
                            Fixtures.olaPickupKey
                    }.option,
            )
        assertEquals(expected.toSet(), resolved.decisions.toSet())
        assertEquals(expected.size, resolved.decisions.size)
        assertEquals(resolved, engine.pruneDecisions(resolved))
    }
}
