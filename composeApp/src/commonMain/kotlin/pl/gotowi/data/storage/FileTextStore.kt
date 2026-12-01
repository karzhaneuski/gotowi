package pl.gotowi.data.storage

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.buffered
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readString
import kotlinx.io.writeString

/**
 * [TextStore] backed by a single file. Writes go to a sibling temp file that is then
 * atomically moved into place, so a crash mid-write never leaves a half-written plan.
 *
 * The platform only decides [path] (app files dir on Android, user home on Desktop).
 */
class FileTextStore(
    private val path: Path,
    private val fileSystem: FileSystem = SystemFileSystem,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : TextStore {
    override suspend fun read(): String? =
        withContext(dispatcher) {
            if (!fileSystem.exists(path)) return@withContext null
            fileSystem.source(path).buffered().use { it.readString() }
        }

    override suspend fun write(text: String) =
        withContext(dispatcher) {
            path.parent?.let { fileSystem.createDirectories(it) }
            val temp = Path(path.parent ?: Path("."), "${path.name}.tmp")
            fileSystem.sink(temp).buffered().use { it.writeString(text) }
            fileSystem.atomicMove(temp, path)
        }

    override suspend fun delete() =
        withContext(dispatcher) {
            fileSystem.delete(path, mustExist = false)
        }
}
