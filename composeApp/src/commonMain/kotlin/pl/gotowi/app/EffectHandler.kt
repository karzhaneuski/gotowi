package pl.gotowi.app

import pl.gotowi.domain.model.OutcomeType
import pl.gotowi.ui.editor.applyEntry

/** Interprets reducer commands using the current plan, domain services and navigation stack. */
class EffectHandler(
    private val services: AppContainer,
    private val session: PlanSession,
    private val navigator: Navigator,
) {
    private val plan get() = session.plan

    private fun questions() = services.engine.questionsFor(plan)

    fun execute(effect: Effect) {
        when (effect) {
            is Effect.Push -> navigator.push(effect.screen)
            is Effect.Replace -> navigator.replace(effect.screen)
            Effect.Back -> navigator.pop()
            Effect.OpenDemo -> session.open(true)
            Effect.OpenDashboard -> {
                val now = services.clock.now()
                val days = plan.rehearsals.maxOfOrNull { it.performedAt }?.daysUntil(now)
                navigator.reset(Screen.Editor(), Screen.Dashboard(services.scorer.score(plan, now), days))
            }
            Effect.OpenCard -> navigator.push(Screen.Card(questions()))
            is Effect.RestartDrill -> navigator.reset(Screen.Editor(), effect.drill)
            Effect.Review -> reveal(replace = false)
            is Effect.SavePlan -> session.save(effect.plan) { execute(effect.onSuccess) }
            is Effect.SaveEntry -> {
                val updated = plan.applyEntry(effect.section, effect.form, effect.delete)
                session.save(updated) { effect.onSuccess?.let(::execute) }
            }
            is Effect.Resolve -> {
                val question = questions().firstOrNull { it.key == effect.key } ?: return
                val choice = question.options.firstOrNull { it.ref == effect.option } ?: return
                session.save(
                    services.engine.resolve(plan, question.key, choice.ref),
                ) { effect.onSuccess?.let(::execute) }
            }
            is Effect.FinishDrill -> {
                val result = services.engine.evaluate(plan, effect.participants, effect.answers, services.clock.now())
                session.save(plan.copy(rehearsals = plan.rehearsals + result)) { reveal(replace = true) }
            }
            is Effect.ShowError -> session.showError(effect)
        }
    }

    private fun reveal(replace: Boolean) {
        val outcomes =
            plan.rehearsals
                .lastOrNull()
                ?.outcomes
                .orEmpty()
        if (outcomes.isEmpty()) return
        val questions = questions()
        val currentKeys = questions.map { it.key }.toSet()
        val conflicts = outcomes.filter { it.type != OutcomeType.AGREED_AND_MATCHES_PLAN && it.question in currentKeys }
        val page =
            Screen.Reveal(
                outcomes.map { it.question },
                questions,
                conflicts = conflicts.map { it.question }.toSet(),
            )
        if (replace) navigator.replace(page) else navigator.push(page)
    }
}
