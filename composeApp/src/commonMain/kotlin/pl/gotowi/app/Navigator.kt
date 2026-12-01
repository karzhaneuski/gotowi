package pl.gotowi.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Owns the screen stack. Returning from a form restores its parent section. */
class Navigator {
    private var stack by mutableStateOf(listOf<Screen>(Screen.Loading))
    val screen get() = stack.last()
    val canPop get() = stack.size > 1

    fun push(screen: Screen) {
        stack = stack + screen
    }

    fun replace(screen: Screen) {
        stack = stack.dropLast(1) + screen
    }

    fun reset(vararg screens: Screen) {
        require(screens.isNotEmpty())
        stack = screens.toList()
    }

    fun pop() {
        if (!canPop) return
        val leaving = screen
        stack = stack.dropLast(1)
        val parent = screen
        if (leaving is Screen.Reveal && parent is Screen.Reveal) {
            replace(parent.copy(saved = parent.saved + leaving.saved))
        }
    }
}
