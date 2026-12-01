package pl.gotowi.data.storage

import kotlinx.io.IOException
import pl.gotowi.domain.model.Plan
import pl.gotowi.domain.storage.PlanLoadResult
import pl.gotowi.domain.storage.PlanStorage

/** [PlanStorage] that keeps the plan as one JSON document in a [TextStore]. */
class JsonPlanStorage(
    private val store: TextStore,
    private val codec: PlanJsonCodec = PlanJsonCodec(),
) : PlanStorage {
    override suspend fun load(): PlanLoadResult {
        val text =
            try {
                store.read()
            } catch (e: IOException) {
                return PlanLoadResult.Corrupted(e.message ?: "Could not read the plan file")
            }
        return if (text.isNullOrBlank()) PlanLoadResult.Empty else codec.decode(text)
    }

    override suspend fun save(plan: Plan) = store.write(codec.encode(plan))

    override suspend fun clear() = store.delete()
}
