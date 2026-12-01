package pl.gotowi.domain.storage

import kotlinx.coroutines.withContext
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

/** Scopes one storage operation to a demo language, including through forwarding PlanStorage implementations. */
internal class DemoSeedLanguage(
    val tag: String,
) : AbstractCoroutineContextElement(Key) {
    companion object Key : CoroutineContext.Key<DemoSeedLanguage>
}

internal suspend fun <T> withDemoSeedLanguage(
    tag: String?,
    operation: suspend () -> T,
): T = if (tag == null) operation() else withContext(DemoSeedLanguage(tag)) { operation() }
