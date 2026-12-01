package pl.gotowi.app

import pl.gotowi.domain.model.Member
import pl.gotowi.domain.model.MemberAnswer
import pl.gotowi.domain.model.Question
import pl.gotowi.domain.model.QuestionKey
import pl.gotowi.domain.readiness.ReadinessScore
import pl.gotowi.ui.editor.EntryForm
import pl.gotowi.ui.editor.Section

sealed class Screen {
    data object Loading : Screen()

    data class Welcome(
        val creating: Boolean = false,
        val household: String = "",
        val memberName: String = "",
        val members: List<Member> = emptyList(),
    ) : Screen()

    data class Editor(
        val section: Section? = null,
        val form: EntryForm? = null,
    ) : Screen()

    data class Drill(
        val members: List<Member>,
        val questions: List<Question>,
        val memberIndex: Int = 0,
        val questionIndex: Int = 0,
        val handoff: Boolean = true,
        val confirmingEnd: Boolean = false,
        val answers: List<MemberAnswer> = emptyList(),
    ) : Screen()

    data class Reveal(
        val outcomes: List<QuestionKey>,
        val questions: List<Question>,
        val index: Int = 0,
        val saved: Set<QuestionKey> = emptySet(),
        val conflicts: Set<QuestionKey> = emptySet(),
    ) : Screen()

    data class Dashboard(
        val score: ReadinessScore,
        val daysSince: Long?,
    ) : Screen()

    data class Card(
        val questions: List<Question>,
    ) : Screen()
}
