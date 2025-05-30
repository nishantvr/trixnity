package net.folivo.trixnity.client.media.opfs

import io.github.oshai.kotlinlogging.KotlinLogging
import js.buffer.ArrayBuffer
import js.typedarrays.Uint8Array
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.FlowCollector
import net.folivo.trixnity.client.media.MediaStore
import net.folivo.trixnity.utils.*
import okio.ByteString.Companion.toByteString
import web.events.EventType
import web.events.addEventHandler
import web.file.File
import web.fs.FileSystemDirectoryHandle
import web.fs.FileSystemGetDirectoryOptions
import web.fs.FileSystemGetFileOptions
import web.fs.FileSystemRemoveOptions
import web.streams.WritableStream
import web.window.window
import kotlin.random.Random

private val log = KotlinLogging.logger("net.folivo.trixnity.client.media.opfs.OpfsMediaStore")

class OpfsMediaStore(private val basePath: FileSystemDirectoryHandle) : MediaStore {

    private val basePathLock = KeyedMutex<String>()

    override suspend fun init(coroutineScope: CoroutineScope) {
        suspend fun delTmp() {
            val tmpPath = tmpPath()
            basePath.removeEntry(tmpPath.name, FileSystemRemoveOptions(recursive = true))
            tmpPath()
        }

        delTmp()

        coroutineScope.coroutineContext.job.invokeOnCompletion {
            @OptIn(DelicateCoroutinesApi::class)
            GlobalScope.promise {
                delTmp()
            }
        }

        window.addEventHandler(EventType("unload")) {
            @OptIn(DelicateCoroutinesApi::class)
            GlobalScope.promise { delTmp() }
        }
    }

    override suspend fun clearCache() = deleteAll()

    override suspend fun deleteAll() {
        for (entry in basePath.values()) {
            basePath.removeEntry(entry.name, FileSystemRemoveOptions(recursive = true))
        }
    }
    
    private suspend fun FileSystemDirectoryHandle.resolveId(id: String, create: Boolean = false) =
        getFileHandle(id, FileSystemGetFileOptions(create = create))

    override suspend fun addMedia(id: String, content: ByteArrayFlow) = basePathLock.withLock(id) {
        @Suppress("UNCHECKED_CAST")
        val writableFileStream =
            basePath.resolveId(id, true).createWritable() as WritableStream<Uint8Array<ArrayBuffer>>
        try {
            content.writeTo(writableFileStream)
        } catch (throwable: Throwable) {
            basePath.removeEntry(fileSystemSafe(id))
            throw throwable
        }
    }

    override suspend fun getMedia(id: String): OpfsPlatformMedia? = basePathLock.withLock(id) {
        val fileHandle = try {
            basePath.resolveId(id).getFile()
        } catch (_: Throwable) {
            return@withLock null
        }
        FileBasedOpfsPlatformMediaImpl(id, fileHandle)
    }

    override suspend fun deleteMedia(id: String) = basePathLock.withLock(id) {
        try {
            basePath.removeEntry(fileSystemSafe(id))
        } catch (_: Throwable) {
            // throws when not found
        }
    }

    override suspend fun changeMediaId(oldId: String, newId: String) = basePathLock.withLock(oldId) {
        basePathLock.withLock(newId) {
            val writableFileStream = basePath.resolveId(newId, true).createWritable()
            try {
                val source = basePath.resolveId(oldId).getFile()
                writableFileStream.write(source)
                basePath.removeEntry(fileSystemSafe(oldId))
                writableFileStream.close()
            } catch (throwable: Throwable) {
                writableFileStream.close()
                basePath.removeEntry(fileSystemSafe(newId))
                log.error(throwable) { "could not change media id" }
            }
        }
    }

    // #########################################
    // ############ temporary files ############
    // #########################################

    private suspend fun tmpPath() = basePath.getDirectoryHandle("tmp", FileSystemGetDirectoryOptions(create = true))

    private inner class FileBasedOpfsPlatformMediaImpl(
        private val id: String,
        private val file: File,
    ) : OpfsPlatformMedia {
        private val delegate = byteArrayFlowFromReadableStream { file.stream() }

        override fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): OpfsPlatformMedia =
            OpfsPlatformMediaImpl(id, delegate.let(transformer))

        override suspend fun getTemporaryFile(): Result<OpfsPlatformMedia.TemporaryFile> =
            runCatching {
                basePathLock.withLock(id) {
                    val tmpPath = tmpPath()
                    val fileName = Random.nextString(12)
                    val fileHandle = tmpPath.getFileHandle(fileName, FileSystemGetFileOptions(create = true))
                    val writableFileStream = fileHandle.createWritable()
                    try {
                        writableFileStream.write(file)
                        writableFileStream.close()
                    } catch (throwable: Throwable) {
                        writableFileStream.close()
                        tmpPath.removeEntry(fileHandle.name)
                        throw throwable
                    }
                    OpfsPlatformMediaTemporaryFileImpl(fileHandle.getFile(), fileName)
                }
            }

        override suspend fun collect(collector: FlowCollector<ByteArray>) = delegate.collect(collector)
    }

    private inner class OpfsPlatformMediaImpl(
        private val id: String,
        private val delegate: ByteArrayFlow,
    ) : OpfsPlatformMedia, ByteArrayFlow by delegate {
        override fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): OpfsPlatformMedia =
            OpfsPlatformMediaImpl(id, delegate.let(transformer))

        override suspend fun getTemporaryFile(): Result<OpfsPlatformMedia.TemporaryFile> =
            runCatching {
                basePathLock.withLock(id) {
                    val tmpPath = tmpPath()
                    val fileName = Random.nextString(12)
                    val fileHandle = tmpPath.getFileHandle(fileName, FileSystemGetFileOptions(create = true))

                    @Suppress("UNCHECKED_CAST")
                    val writableFileStream = fileHandle.createWritable() as WritableStream<Uint8Array<ArrayBuffer>>
                    try {
                        delegate.writeTo(writableFileStream)
                    } catch (throwable: Throwable) {
                        tmpPath.removeEntry(fileHandle.name)
                        throw throwable
                    }
                    OpfsPlatformMediaTemporaryFileImpl(fileHandle.getFile(), fileName)
                }
            }
    }

    private inner class OpfsPlatformMediaTemporaryFileImpl(
        override val file: File,
        private val fileName: String,
    ) : OpfsPlatformMedia.TemporaryFile {
        override suspend fun delete() {
            try {
                val tmpPath = tmpPath()
                tmpPath.removeEntry(fileName)
            } catch (_: Exception) {
            }
        }
    }
}