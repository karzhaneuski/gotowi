package pl.gotowi.data.storage

import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.storage.DemoSeedLanguage
import pl.gotowi.domain.storage.PlanLoadResult
import pl.gotowi.domain.storage.PlanStorage
import kotlin.coroutines.coroutineContext

/** [PlanStorage] that keeps the plan as one JSON document in a [TextStore]. */
class JsonPlanStorage(
    private val store: TextStore,
    private val codec: PlanJsonCodec = PlanJsonCodec(),
) : PlanStorage {
    override suspend fun load(): PlanLoadResult {
        val text = store.read()
        return if (text.isNullOrBlank()) {
            PlanLoadResult.Empty
        } else {
            codec.decode(
                text,
                coroutineContext[DemoSeedLanguage]?.tag,
            )
        }
    }

    override suspend fun save(plan: Plan) = store.write(codec.encode(plan, coroutineContext[DemoSeedLanguage]?.tag))

    override suspend fun clear() = store.delete()
}
