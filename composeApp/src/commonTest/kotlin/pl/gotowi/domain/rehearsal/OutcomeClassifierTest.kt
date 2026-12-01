package pl.gotowi.domain.rehearsal

import kotlin.test.Test
import kotlin.test.assertFailsWith

class OutcomeClassifierTest {
    @Test
    fun classifyingWithoutAnyAnswerIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            OutcomeClassifier.classify(answers = emptyList(), planned = null)
        }
    }
}
