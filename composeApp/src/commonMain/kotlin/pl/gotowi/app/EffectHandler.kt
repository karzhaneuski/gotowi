package pl.gotowi.app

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
            Effect.StartDrill -> {
                val questions = questions()
                if (questions.isNotEmpty() && plan.household.members.isNotEmpty()) {
                    navigator.push(Screen.Drill(plan.household.members, questions))
                }
            }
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
        val keys =
            plan.rehearsals
                .lastOrNull()
                ?.outcomes
                .orEmpty()
                .map { it.question }
        if (keys.isEmpty()) return
        val page = Screen.Reveal(keys, questions())
        if (replace) navigator.replace(page) else navigator.push(page)
    }
}
