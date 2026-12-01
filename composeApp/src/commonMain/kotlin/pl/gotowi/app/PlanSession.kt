package pl.gotowi.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.io.IOException
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.storage.PlanLoadResult
import pl.gotowi.ui.onboarding.demoPlan

/** Serializes work against the active repository and publishes a plan only after a successful write. */
class PlanSession(
    private val services: AppContainer,
    private val scope: CoroutineScope,
    private val navigator: Navigator,
) {
    private var currentPlan by mutableStateOf<Plan?>(null)
    val plan get() = requireNotNull(currentPlan)
    var demo by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<Effect.ShowError?>(null)
        private set

    var language by mutableStateOf<String?>(null)
        private set

    private val repository get() = if (demo) services.demoRepository else services.repository

    fun start() =
        runIO {
            val stored =
                try {
                    services.languageStore.read()
                } catch (_: IOException) {
                    null
                }
            language = reduceLanguage(null, LanguageIntent.Restore(stored)).state
            load(false)
        }

    fun chooseLanguage(tag: String) {
        if (error != null) return
        runIO {
            val change = reduceLanguage(language, LanguageIntent.Choose(tag, demo))
            val effect = change.effect ?: return@runIO
            storage(Effect.Problem.LANGUAGE) { services.languageStore.write(effect.tag) } ?: return@runIO
            language = change.state
            if (effect.reseedDemo) {
                navigator.reset(Screen.Loading)
                seedDemo()
            }
        }
    }

    fun retryOpen() {
        if (demo && error?.problem == Effect.Problem.SAVE) {
            runIO {
                error = null
                seedDemo()
            }
        } else {
            open(demo)
        }
    }

    fun open(example: Boolean) = runIO { load(example) }

    private suspend fun load(example: Boolean) {
        demo = example
        error = null
        navigator.reset(Screen.Loading)
        val result = storage(Effect.Problem.OPEN) { repository.load() }
        when (result) {
            is PlanLoadResult.Loaded -> {
                currentPlan = result.plan
                navigator.reset(Screen.Editor())
            }
            PlanLoadResult.Empty, is PlanLoadResult.Corrupted ->
                when {
                    // The demo household is disposable sample data: empty, damaged or outdated files are re-seeded.
                    example -> seedDemo()
                    // The user's own plan is never discarded without an explicit reset.
                    result is PlanLoadResult.Corrupted ->
                        error =
                            Effect.ShowError(Effect.Problem.DAMAGED, canReset = true)
                    else -> navigator.reset(Screen.Welcome())
                }
            null -> Unit
        }
    }

    private suspend fun seedDemo() {
        val saved =
            storage(Effect.Problem.SAVE) {
                val plan = demoPlan(services.engine, services.clock.now(), services.demoText(language))
                services.demoRepository.save(plan)
            } ?: return
        currentPlan = saved
        navigator.reset(Screen.Editor())
    }

    fun save(
        value: Plan,
        onSaved: () -> Unit,
    ) = runIO { write(value, onSaved) }

    private suspend fun write(
        value: Plan,
        onSaved: () -> Unit,
    ) {
        val saved =
            storage(Effect.Problem.SAVE) { repository.save(value) } ?: return
        currentPlan = saved
        onSaved()
    }

    fun resetUnreadable() {
        if (error?.canReset != true) return
        runIO {
            storage(Effect.Problem.RESET) { repository.clear() }
                ?: return@runIO
            error = null
            demo = false
            navigator.reset(Screen.Welcome())
        }
    }

    fun showError(effect: Effect.ShowError) {
        error = effect
    }

    fun dismissError() {
        error = null
    }

    private suspend fun <T : Any> storage(
        problem: Effect.Problem,
        operation: suspend () -> T,
    ): T? =
        try {
            operation()
        } catch (_: IOException) {
            showError(Effect.ShowError(problem))
            null
        }

    private fun runIO(action: suspend () -> Unit) {
        if (busy) return
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            busy = true
            try {
                action()
            } finally {
                busy = false
            }
        }
    }
}
