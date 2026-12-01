package pl.gotowi.data.storage

/**
 * Minimal persistent slot for one text document. Keeps [JsonPlanStorage] independent of
 * where the bytes live (file on Android/Desktop, browser storage or memory on web).
 */
interface TextStore {
    /** The stored text, or null if nothing has been written yet. */
    suspend fun read(): String?

    suspend fun write(text: String)

    suspend fun delete()
}

/** Non-persistent [TextStore]; for tests and as a fallback on platforms without a file system. */
class InMemoryTextStore(
    private var text: String? = null,
) : TextStore {
    override suspend fun read(): String? = text

    override suspend fun write(text: String) {
        this.text = text
    }

    override suspend fun delete() {
        text = null
    }
}
