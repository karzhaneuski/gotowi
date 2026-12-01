package pl.gotowi.domain.rehearsal

import pl.gotowi.domain.model.Answer
import pl.gotowi.domain.model.OptionRef
import pl.gotowi.domain.model.OutcomeType

/** Maps the (already normalised) answers to one question onto an [OutcomeType], honouring its precedence. */
internal object OutcomeClassifier {
    fun classify(
        answers: List<Answer>,
        planned: OptionRef?,
    ): OutcomeType {
        require(answers.isNotEmpty()) { "Cannot classify a question nobody answered" }
        val chosen = answers.filterIsInstance<Answer.Chosen>().map { it.option }.distinct()
        return when {
            chosen.size > 1 -> OutcomeType.DISAGREEMENT
            answers.any { it is Answer.DontKnow } -> OutcomeType.SOMEONE_DOESNT_KNOW
            planned == null -> OutcomeType.PLAN_MISSING_ANSWER
            chosen.single() == planned -> OutcomeType.AGREED_AND_MATCHES_PLAN
            else -> OutcomeType.AGREED_BUT_DIFFERS_FROM_PLAN
        }
    }
}
