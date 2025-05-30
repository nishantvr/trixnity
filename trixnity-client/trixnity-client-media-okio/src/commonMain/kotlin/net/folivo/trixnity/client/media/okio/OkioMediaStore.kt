package net.folivo.trixnity.client.media.okio

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import net.folivo.trixnity.client.media.MediaStore
import net.folivo.trixnity.utils.*
import okio.FileSystem
import okio.Path
import kotlin.coroutines.CoroutineContext
import kotlin.random.Random

private val log = KotlinLogging.logger("net.folivo.trixnity.client.media.okio.OkioMediaStore")

class OkioMediaStore(
    private val basePath: Path,
    private val fileSystem: FileSystem = defaultFileSystem,
    private val coroutineContext: CoroutineContext = ioContext,
) : MediaStore {

    private val downloadsPath = basePath.resolve("downloads")

    private val basePathLock = KeyedMutex<String>()
    private val downloadsLock = KeyedMutex<String>()

    private fun createDirs() {
        if (fileSystem.exists(basePath).not()) {
            fileSystem.createDirectories(basePath)
        }
        if (fileSystem.exists(downloadsPath).not()) {
            fileSystem.createDirectories(downloadsPath)
        }
        if (fileSystem.exists(tmpPath).not()) {
            fileSystem.createDirectories(tmpPath)
        }
    }

    override suspend fun init(coroutineScope: CoroutineScope): Unit = withContext(coroutineContext) {
        fileSystem.deleteRecursively(tmpPath)
        createDirs()
        coroutineScope.coroutineContext.job.invokeOnCompletion {
            fileSystem.deleteRecursively(tmpPath)
        }
    }

    override suspend fun clearCache() = deleteAll()

    override suspend fun deleteAll() = withContext(coroutineContext) {
        fileSystem.deleteRecursively(basePath)
        createDirs()
    }

    override suspend fun addMedia(id: String, content: ByteArrayFlow) = downloadsLock.withLock(id) {
        withContext(coroutineContext) {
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
    }

    override suspend fun getMedia(id: String): OkioPlatformMedia? = basePathLock.withLock(id) {
        withContext(coroutineContext) {
            val file = basePath.resolve(id)
            if (fileSystem.exists(file)) FileBasedOkioPlatformMediaImpl(id, file)
            else null
        }
    }

    override suspend fun deleteMedia(id: String) = basePathLock.withLock(id) {
        withContext(coroutineContext) {
            fileSystem.delete(basePath.resolve(id))
        }
    }

    override suspend fun changeMediaId(oldId: String, newId: String) =
        basePathLock.withLock(oldId) {
            basePathLock.withLock(newId) {
                withContext(coroutineContext) {
                    try {
                        fileSystem.atomicMove(basePath.resolve(oldId), basePath.resolve(newId))
                    } catch (exception: Exception) {
                        log.error(exception) { "could not change media id" }
                    }
                }
            }
        }

    // #########################################
    // ############ temporary files ############
    // #########################################

    private val tmpPath = basePath.resolve("tmp")

    private inner class FileBasedOkioPlatformMediaImpl(
        private val id: String,
        private val file: Path,
    ) : OkioPlatformMedia {
        private val delegate = byteArrayFlowFromSource(coroutineContext) { fileSystem.source(file) }

        override fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): OkioPlatformMedia =
            OkioPlatformMediaImpl(id, file, delegate.let(transformer))

        override suspend fun getTemporaryFile(): Result<OkioPlatformMedia.TemporaryFile> =
            runCatching {
                basePathLock.withLock(id) {
                    withContext(coroutineContext) {
                        val tmpFile = tmpPath.resolve(Random.nextString(12))
                        try {
                            fileSystem.copy(file, tmpFile)
                        } catch (throwable: Throwable) {
                            fileSystem.delete(tmpFile)
                            throw throwable
                        }
                        OkioPlatformMediaTemporaryFileImpl(tmpFile)
                    }
                }
            }

        override suspend fun collect(collector: FlowCollector<ByteArray>) = delegate.collect(collector)
    }

    private inner class OkioPlatformMediaImpl(
        private val id: String,
        private val file: Path,
        private val delegate: ByteArrayFlow,
    ) : OkioPlatformMedia, ByteArrayFlow by delegate {
        override fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): OkioPlatformMedia =
            OkioPlatformMediaImpl(id, file, delegate.let(transformer))

        override suspend fun getTemporaryFile(): Result<OkioPlatformMedia.TemporaryFile> =
            runCatching {
                basePathLock.withLock(id) {
                    withContext(coroutineContext) {
                        val tmpFile = tmpPath.resolve(Random.nextString(12))
                        try {
                            fileSystem.write(tmpFile, delegate, coroutineContext)
                        } catch (throwable: Throwable) {
                            fileSystem.delete(tmpFile)
                            throw throwable
                        }
                        OkioPlatformMediaTemporaryFileImpl(tmpFile)
                    }
                }
            }
    }

    private inner class OkioPlatformMediaTemporaryFileImpl(
        override val path: Path
    ) : OkioPlatformMedia.TemporaryFile {
        override suspend fun delete() {
            withContext(coroutineContext) {
                fileSystem.delete(path)
            }
        }
    }
}

internal expect val defaultFileSystem: FileSystem
internal expect val ioContext: CoroutineContext