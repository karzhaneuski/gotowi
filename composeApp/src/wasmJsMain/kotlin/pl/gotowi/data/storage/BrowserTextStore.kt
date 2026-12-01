@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package pl.gotowi.data.storage

import kotlinx.browser.window
import kotlinx.io.IOException
import org.w3c.dom.Storage
import kotlin.js.JsException

/** Use session memory when browser policy blocks local storage. Keep persisted household and demo keys independent. */
internal fun browserTextStore(key: String): TextStore =
    try {
        val storage = window.localStorage
        storage.getItem(key)
        BrowserTextStore(storage, key)
    } catch (_: JsException) {
        InMemoryTextStore()
    }

private class BrowserTextStore(
    private val storage: Storage,
    private val key: String,
) : TextStore {
    override suspend fun read(): String? = access { storage.getItem(key) }

    override suspend fun write(text: String) = access { storage.setItem(key, text) }

    override suspend fun delete() = access { storage.removeItem(key) }

    private inline fun <T> access(operation: () -> T): T =
        try {
            operation()
        } catch (_: JsException) {
            throw IOException("Browser storage is unavailable or full")
        }
}
