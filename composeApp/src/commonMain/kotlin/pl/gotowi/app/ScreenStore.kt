package pl.gotowi.app

/** Reduces input for the visible screen and executes its effect after publishing local state. */
class ScreenStore<S : Screen, I>(
    private val navigator: Navigator,
    private val acceptsInput: () -> Boolean,
    private val reducer: (S, I) -> Reduction<S, Effect>,
    private val execute: (Effect) -> Unit,
) {
    fun send(
        screen: S,
        intent: I,
    ) {
        if (navigator.screen != screen || !acceptsInput()) return
        val change = reducer(screen, intent)
        if (change.state != screen) navigator.replace(change.state)
        change.effect?.let(execute)
    }
}
