package pl.gotowi.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.storage.PlanLoadResult
import pl.gotowi.ui.onboarding.demoPlan

class AppStore(
    val services: AppContainer,
    private val scope: CoroutineScope,
) {
    private var stack by mutableStateOf(listOf<Screen>(Screen.Loading))
    val screen get() = stack.last()
    private var currentPlan by mutableStateOf<Plan?>(null)
    val plan: Plan get() = requireNotNull(currentPlan)
    var demo by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var unreadable by mutableStateOf(false)
        private set
    var confirmExit by mutableStateOf(false)
        private set

    private val storage get() = if (demo) services.demoStorage else services.storage

    init {
        open(false)
    }

    fun open(example: Boolean) {
        if (busy) return
        demo = example
        error = null
        unreadable = false
        stack = listOf(Screen.Loading)
        io {
            when (val loaded = storage.load()) {
                PlanLoadResult.Empty ->
                    if (example) {
                        val seed = demoPlan(services.engine, services.clock.now())
                        storage.save(seed)
                        showPlan(seed)
                    } else {
                        stack = listOf(Screen.Welcome())
                    }
                is PlanLoadResult.Loaded -> showPlan(loaded.plan)
                is PlanLoadResult.Corrupted -> {
                    unreadable = true
                    error = "Could not open this plan. ${loaded.reason}"
                }
            }
        }
    }

    fun resetUnreadable() {
        if (!unreadable || busy) return
        io {
            storage.clear()
            unreadable = false
            error = null
            demo = false
            stack = listOf(Screen.Welcome())
        }
    }

    private fun showPlan(value: Plan) {
        currentPlan = value
        stack = listOf(Screen.Editor())
    }

    fun save(
        value: Plan,
        afterSave: () -> Unit,
    ) {
        if (busy) return
        io {
            storage.save(value)
            currentPlan = value
            afterSave()
        }
    }

    private fun io(action: suspend () -> Unit) {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            busy = true
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                error = failure.message ?: "Please check your storage and try again."
            } finally {
                busy = false
            }
        }
    }

    fun accept(state: Screen) = screen == state && !busy && error == null && !confirmExit

    fun dismissError() {
        error = null
    }

    fun replace(next: Screen) {
        stack = stack.dropLast(1) + next
    }

    fun pop() {
        if (stack.size > 1) stack = stack.dropLast(1)
    }

    fun push(next: Screen) {
        stack = stack + next
    }

    fun dashboard() {
        val now = services.clock.now()
        val days = plan.rehearsals.maxOfOrNull { it.performedAt }?.daysUntil(now)
        val next = Screen.Dashboard(services.scorer.score(plan, now), days)
        stack = listOf(Screen.Editor(), next)
    }

    val canBack get() = stack.size > 1 || demo || (screen as? Screen.Welcome)?.creating == true

    fun back() {
        if (busy || error != null) return
        when {
            screen is Screen.Drill -> confirmExit = true
            stack.size > 1 -> stack = stack.dropLast(1)
            demo -> open(false)
            screen is Screen.Welcome -> replace(Screen.Welcome())
        }
    }

    fun exitDrill(confirmed: Boolean) {
        confirmExit = false
        if (confirmed && screen is Screen.Drill) stack = stack.dropLast(1)
    }
}
