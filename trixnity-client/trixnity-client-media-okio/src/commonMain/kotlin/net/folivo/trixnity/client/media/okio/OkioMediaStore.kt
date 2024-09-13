package net.folivo.trixnity.client.media.okio

import kotlinx.coroutines.withContext
import net.folivo.trixnity.client.media.MediaStore
import net.folivo.trixnity.utils.ByteArrayFlow
import net.folivo.trixnity.utils.KeyedMutex
import net.folivo.trixnity.utils.readByteArrayFlow
import net.folivo.trixnity.utils.write
import okio.FileSystem
import okio.Path
import kotlin.coroutines.CoroutineContext

class OkioMediaStore(
    private val basePath: Path,
    private val fileSystem: FileSystem = defaultFileSystem,
    private val coroutineContext: CoroutineContext = ioContext,
) : MediaStore {

    private val downloadsPath = basePath.resolve("downloads")

    private val basePathLock = KeyedMutex<String>()
    private val downloadsLock = KeyedMutex<String>()

    override suspend fun init() = withContext(coroutineContext) {
        if (fileSystem.exists(basePath).not()) {
            fileSystem.createDirectories(basePath)
        }
        if (fileSystem.exists(downloadsPath).not()) {
            fileSystem.createDirectories(downloadsPath)
        }
    }

    override suspend fun clearCache() = deleteAll()

    override suspend fun deleteAll() = withContext(coroutineContext) {
        fileSystem.deleteRecursively(basePath)
        init()
    }

    override suspend fun addMedia(id: String, content: ByteArrayFlow) = downloadsLock.withLock(id) {
        // It may happen, that a download is aborted.
        // Saving into downloadsPath first, prevents [getMedia] to find that broken file.
        try {
            fileSystem.write(downloadsPath.resolve(id), content, coroutineContext)
        } catch (throwable: Throwable) {
            fileSystem.delete(downloadsPath.resolve(id))
            throw throwable
        }
        basePathLock.withLock(id) {
            fileSystem.atomicMove(downloadsPath.resolve(id), basePath.resolve(id))
        }
    }

    override suspend fun getMedia(id: String): ByteArrayFlow? = basePathLock.withLock(id) {
        fileSystem.readByteArrayFlow(basePath.resolve(id), coroutineContext)
    }

    override suspend fun deleteMedia(id: String) = withContext(coroutineContext) {
        basePathLock.withLock(id) {
            fileSystem.delete(basePath.resolve(id))
        }
    }

    override suspend fun changeMediaId(oldId: String, newId: String) = withContext(coroutineContext) {
        basePathLock.withLock(oldId) {
            basePathLock.withLock(newId) {
                fileSystem.atomicMove(basePath.resolve(oldId), basePath.resolve(newId))
            }
        }
    }
}

internal expect val defaultFileSystem: FileSystem
internal expect val ioContext: CoroutineContext