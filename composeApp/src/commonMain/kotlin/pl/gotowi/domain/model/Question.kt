package pl.gotowi.domain.model

/**
 * A rehearsal question ready to be shown: its key plus the options a member may pick
 * (in addition to the always-available "I don't know").
 *
 * Not persisted — it is rebuilt from the current [Plan] whenever a rehearsal starts.
 */
data class Question(
    val key: QuestionKey,
    /** Display name of the subject (child or pet) for per-subject topics, null otherwise. */
    val subjectName: String?,
    val options: List<AnswerOption>,
)

/** One selectable option with a human-readable label taken from the plan. */
data class AnswerOption(
    val ref: OptionRef,
    val label: String,
)
