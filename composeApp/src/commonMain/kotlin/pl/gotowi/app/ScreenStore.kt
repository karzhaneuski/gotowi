package pl.gotowi.app

/** Reduces input for the visible screen and executes its effect after publishing local state. */
class ScreenStore<S : Screen, I>(
    private val navigator: Navigator,
    private val acceptsInput: () -> Boolean,
    private val reducer: (S, I) -> Reduction<S, Effect>,
    private val execute: (Effect) -> Unit,
) {
    /** Keep consecutive form edits on the same draft between UI frames. Navigation invalidates the callback. */
    fun formInput(rendered: S): (I) -> Unit {
        var draft = rendered
        return { intent ->
            if (navigator.screen === draft) draft = dispatch(draft, intent)
        }
    }

    fun send(
        screen: S,
        intent: I,
    ) {
        dispatch(screen, intent)
    }

    private fun dispatch(
        screen: S,
        intent: I,
    ): S {
        if (navigator.screen != screen || !acceptsInput()) return screen
        val change = reducer(screen, intent)
        val next = if (change.state == screen) screen else change.state
        if (next !== screen) navigator.replace(next)
        change.effect?.let(execute)
        return next
    }
}
