package pl.gotowi.domain.readiness

import pl.gotowi.domain.Fixtures
import pl.gotowi.domain.Fixtures.anna
import pl.gotowi.domain.Fixtures.completePlan
import pl.gotowi.domain.Fixtures.day
import pl.gotowi.domain.Fixtures.piotr
import pl.gotowi.domain.Fixtures.schoolGate
import pl.gotowi.domain.model.Household
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.OutcomeType
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.QuestionOutcome
import pl.gotowi.domain.model.QuestionTopic
import pl.gotowi.domain.model.RehearsalResult
import pl.gotowi.domain.model.Timestamp
import pl.gotowi.domain.rehearsal.DefaultRehearsalEngine
import pl.gotowi.domain.time.Clock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReadinessScorerTest {
    private val scorer = DefaultReadinessScorer(DefaultRehearsalEngine())
    private val everyone = completePlan.household.members.map { it.id }

    private fun rehearsal(
        at: Timestamp,
        vararg types: OutcomeType,
        participants: List<MemberId> = everyone,
    ) = RehearsalResult(
        performedAt = at,
        participants = participants,
        outcomes = types.map { QuestionOutcome(QuestionKey(QuestionTopic.NEAREST_SHELTER), it, emptyList(), null) },
    )

    private fun Plan.withRehearsals(vararg results: RehearsalResult) = copy(rehearsals = results.toList())

    private fun ReadinessScore.earned(kind: ScoreComponentKind) = components.single { it.kind == kind }.earned

    @Test
    fun componentMaximaAddUpTo100() {
        val score = scorer.score(completePlan, day(0))

        assertEquals(100, score.max)
        assertEquals(ScoreComponentKind.entries.toList(), score.components.map { it.kind })
    }

    @Test
    fun perfectHouseholdScores100() {
        val plan = completePlan.withRehearsals(rehearsal(day(10), OutcomeType.AGREED_AND_MATCHES_PLAN))

        assertEquals(100, scorer.score(plan, day(12)).total)
    }

    @Test
    fun emptyPlanScoresZero() {
        assertEquals(0, scorer.score(Plan(Household("Empty")), day(0)).total)
    }

    @Test
    fun completenessCountsEachMissingElement() {
        val noShelter = completePlan.copy(places = completePlan.places.filterNot { it == Fixtures.shelter })
        val noDecisions = completePlan.copy(decisions = emptyList())

        assertEquals(35, scorer.score(completePlan, day(0)).earned(ScoreComponentKind.PLAN_COMPLETENESS))
        // Missing shelter fails two checks: the shelter itself and the shelter decision. 5/7 of 35 = 25.
        assertEquals(25, scorer.score(noShelter, day(0)).earned(ScoreComponentKind.PLAN_COMPLETENESS))
        assertEquals(30, scorer.score(noDecisions, day(0)).earned(ScoreComponentKind.PLAN_COMPLETENESS))
    }

    @Test
    fun memberWithoutPhoneLowersCompleteness() {
        val household = completePlan.household.copy(members = listOf(anna.copy(phone = ""), piotr))

        val score = scorer.score(completePlan.copy(household = household), day(0))

        assertEquals(30, score.earned(ScoreComponentKind.PLAN_COMPLETENESS))
    }

    @Test
    fun neverRehearsedEarnsNoRehearsalPoints() {
        val score = scorer.score(completePlan, day(0))

        assertEquals(0, score.earned(ScoreComponentKind.LAST_REHEARSAL_RESULT))
        assertEquals(0, score.earned(ScoreComponentKind.REHEARSAL_RECENCY))
    }

    @Test
    fun lastRehearsalAveragesOutcomeCredits() {
        val plan =
            completePlan.withRehearsals(
                rehearsal(
                    day(0),
                    OutcomeType.AGREED_AND_MATCHES_PLAN,
                    OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN,
                    OutcomeType.PLAN_MISSING_ANSWER,
                    OutcomeType.SOMEONE_DOESNT_KNOW,
                    OutcomeType.DISAGREEMENT,
                ),
            )

        // (1 + 0.5 + 0.5 + 0 + 0) / 5 = 0.4 of 25 = 10
        assertEquals(10, scorer.score(plan, day(0)).earned(ScoreComponentKind.LAST_REHEARSAL_RESULT))
    }

    @Test
    fun onlyTheMostRecentRehearsalCounts() {
        val plan =
            completePlan.withRehearsals(
                rehearsal(day(20), OutcomeType.DISAGREEMENT),
                rehearsal(day(5), OutcomeType.AGREED_AND_MATCHES_PLAN),
            )

        assertEquals(0, scorer.score(plan, day(20)).earned(ScoreComponentKind.LAST_REHEARSAL_RESULT))
    }

    @Test
    fun skippedMemberReducesTheRehearsalResult() {
        val plan =
            completePlan.withRehearsals(
                rehearsal(day(0), OutcomeType.AGREED_AND_MATCHES_PLAN, participants = listOf(anna.id)),
            )

        // 1 of 3 members took part: 25 / 3 ≈ 8
        assertEquals(8, scorer.score(plan, day(0)).earned(ScoreComponentKind.LAST_REHEARSAL_RESULT))
    }

    @Test
    fun rehearsalWithoutOutcomesEarnsNothing() {
        val plan = completePlan.withRehearsals(rehearsal(day(0)))

        assertEquals(0, scorer.score(plan, day(0)).earned(ScoreComponentKind.LAST_REHEARSAL_RESULT))
    }

    @Test
    fun deletingAnOptionAfterTheRehearsalDoesNotRewriteItsScore() {
        val plan = completePlan.withRehearsals(rehearsal(day(0), OutcomeType.AGREED_AND_MATCHES_PLAN))
        val edited = plan.copy(places = plan.places - schoolGate)

        assertEquals(
            scorer.score(plan, day(0)).earned(ScoreComponentKind.LAST_REHEARSAL_RESULT),
            scorer.score(edited, day(0)).earned(ScoreComponentKind.LAST_REHEARSAL_RESULT),
        )
    }

    @Test
    fun recencyDecaysWithDaysSinceLastRehearsal() {
        val plan = completePlan.withRehearsals(rehearsal(day(100), OutcomeType.AGREED_AND_MATCHES_PLAN))

        fun recencyAfter(days: Long) = scorer.score(plan, day(100 + days)).earned(ScoreComponentKind.REHEARSAL_RECENCY)

        assertEquals(20, recencyAfter(0))
        assertEquals(20, recencyAfter(30))
        assertEquals(10, recencyAfter(105))
        assertEquals(0, recencyAfter(180))
        assertEquals(0, recencyAfter(400))
    }

    @Test
    fun rehearsalDatedInTheFutureCountsAsFresh() {
        val plan = completePlan.withRehearsals(rehearsal(day(10), OutcomeType.AGREED_AND_MATCHES_PLAN))

        assertEquals(20, scorer.score(plan, day(0)).earned(ScoreComponentKind.REHEARSAL_RECENCY))
    }

    @Test
    fun suppliesScoreIsTheShareOfCheckedItems() {
        val half = completePlan.copy(supplies = listOf(Fixtures.supply("a", true), Fixtures.supply("b", false)))
        val none = completePlan.copy(supplies = emptyList())

        assertEquals(10, scorer.score(half, day(0)).earned(ScoreComponentKind.SUPPLIES))
        assertEquals(0, scorer.score(none, day(0)).earned(ScoreComponentKind.SUPPLIES))
    }

    @Test
    fun injectedClockDrivesTheScore() {
        val plan = completePlan.withRehearsals(rehearsal(day(0), OutcomeType.AGREED_AND_MATCHES_PLAN))
        val clock = Clock { day(105) }

        assertEquals(10, scorer.score(plan, clock.now()).earned(ScoreComponentKind.REHEARSAL_RECENCY))
    }

    @Test
    fun systemClockIsAfterThe2020s() {
        assertTrue(Clock.System.now() > Timestamp(1_577_836_800_000))
    }
}
