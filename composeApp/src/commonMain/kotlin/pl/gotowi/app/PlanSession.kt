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
import pl.gotowi.ui.currentUiLanguage
import pl.gotowi.ui.onboarding.demoPlan

/** Serializes work against the active repository and publishes a plan only after a successful write. */
class PlanSession(
    private val services: AppContainer,
    private val scope: CoroutineScope,
    private val navigator: Navigator,
) {
    private var currentPlan by mutableStateOf<Plan?>(null)
    val plan get() = requireNotNull(currentPlan)
    private var demoSeedLanguage by mutableStateOf<String?>(null)
    val demo get() = demoSeedLanguage != null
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
            if (effect.reseedDemo) load(true)
        }
    }

    fun retryOpen() = open(demo)

    fun open(example: Boolean) = runIO { load(example) }

    private suspend fun load(example: Boolean) {
        demoSeedLanguage = if (example) language ?: currentUiLanguage() else null
        error = null
        navigator.reset(Screen.Loading)
        demoSeedLanguage?.let {
            openDemo(it)
            return
        }
        when (val result = storage(Effect.Problem.OPEN) { services.repository.load() }) {
            is PlanLoadResult.Loaded -> showPlan(result.plan)
            PlanLoadResult.Empty -> navigator.reset(Screen.Welcome())
            is PlanLoadResult.Corrupted -> error = Effect.ShowError(Effect.Problem.DAMAGED, canReset = true)
            null -> Unit
        }
    }

    private suspend fun openDemo(seedLanguage: String) {
        val result =
            try {
                services.demoRepository.load(seedLanguage)
            } catch (_: IOException) {
                PlanLoadResult.Empty
            }
        if (result is PlanLoadResult.Loaded) showPlan(result.plan) else seedDemo(seedLanguage)
    }

    private suspend fun seedDemo(seedLanguage: String) {
        val saved =
            storage(Effect.Problem.SAVE) {
                val plan = demoPlan(services.engine, services.clock.now(), services.demoText(seedLanguage))
                services.demoRepository.save(plan, seedLanguage)
            } ?: return
        showPlan(saved)
    }

    private fun showPlan(value: Plan) {
        currentPlan = value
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
            storage(Effect.Problem.SAVE) { repository.save(value, demoSeedLanguage) } ?: return
        currentPlan = saved
        onSaved()
    }

    fun resetUnreadable() {
        if (error?.canReset != true) return
        runIO {
            storage(Effect.Problem.RESET) { repository.clear() }
                ?: return@runIO
            error = null
            demoSeedLanguage = null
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
