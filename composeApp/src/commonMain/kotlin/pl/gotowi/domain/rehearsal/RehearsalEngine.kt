package pl.gotowi.domain.rehearsal

import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.MemberId
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.model.RehearsalResult
import pl.gotowi.domain.model.Timestamp

/**
 * Pure, deterministic rehearsal logic: derives questions from a plan, compares members'
 * answers with each other and with the plan, and applies the family's resolutions.
 */
interface RehearsalEngine {
    /**
     * Questions for the current plan, in a stable order (grouped by scenario).
     * Per-subject topics yield one question per child / pet; topics with no possible
     * subject (no children, no pets) are omitted.
     */
    fun questionsFor(plan: Plan): List<Question>

    /**
     * Compares [answers] given by [participants] and classifies every question.
     *
     * @throws IllegalArgumentException if participants are empty or include anyone outside the household.
     *
     * - A participant with no answer to a question counts as "I don't know".
     * - An answer referencing an option that no longer exists in [plan] counts as "I don't know".
     * - With a single participant there is nothing to disagree with; only the plan comparison applies.
     */
    fun evaluate(
        plan: Plan,
        participants: List<MemberId>,
        answers: List<MemberAnswer>,
        performedAt: Timestamp,
    ): RehearsalResult

    /**
     * Drops decisions for questions or options that no longer exist and keeps the last valid decision
     * per question (the most recent [resolve] wins), in stored order. Preserves rehearsal history.
     */
    fun pruneDecisions(plan: Plan): Plan

    /** Returns [plan] with the decision for [question] set to [option] (replacing any previous one). */
    fun resolve(
        plan: Plan,
        question: QuestionKey,
        option: OptionRef,
    ): Plan
}
