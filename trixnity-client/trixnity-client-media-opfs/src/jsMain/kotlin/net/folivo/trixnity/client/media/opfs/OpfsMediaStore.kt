package net.folivo.trixnity.client.media.opfs

import js.objects.jso
import js.typedarrays.Uint8Array
import net.folivo.trixnity.client.media.MediaStore
import net.folivo.trixnity.utils.ByteArrayFlow
import net.folivo.trixnity.utils.KeyedMutex
import net.folivo.trixnity.utils.byteArrayFlowFromReadableStream
import net.folivo.trixnity.utils.writeTo
import web.fs.FileSystemDirectoryHandle
import web.streams.WritableStream

class OpfsMediaStore(private val basePath: FileSystemDirectoryHandle) : MediaStore {

    private val basePathLock = KeyedMutex<String>()

    override suspend fun clearCache() = deleteAll()

    override suspend fun deleteAll() {
        for (entry in basePath.values()) {
            basePath.removeEntry(entry.name)
        }
    }

    private suspend fun FileSystemDirectoryHandle.resolveUrl(url: String, create: Boolean = false) =
        getFileHandle(url, jso { this.create = create })

    override suspend fun addMedia(id: String, content: ByteArrayFlow) = basePathLock.withLock(id) {
        @Suppress("UNCHECKED_CAST")
        val writableFileStream = basePath.resolveUrl(id, true).createWritable() as WritableStream<Uint8Array>
        try {
            content.writeTo(writableFileStream)
        } catch (throwable: Throwable) {
            basePath.removeEntry(id)
            throw throwable
        }
    }

    override suspend fun getMedia(id: String): ByteArrayFlow? = basePathLock.withLock(id) {
        val fileHandle = try {
            basePath.resolveUrl(id).getFile()
        } catch (throwable: Throwable) {
            return@withLock null
        }
        byteArrayFlowFromReadableStream { fileHandle.stream() }
    }

    override suspend fun deleteMedia(id: String) = basePathLock.withLock(id) {
        basePath.removeEntry(id)
    }

    override suspend fun changeMediaId(oldId: String, newId: String) = basePathLock.withLock(oldId) {
        val source = basePath.resolveUrl(oldId).getFile()
        basePathLock.withLock(newId) {
            val writableFileStream = basePath.resolveUrl(newId, true).createWritable()
            try {
                writableFileStream.write(source)
            } catch (throwable: Throwable) {
                basePath.removeEntry(newId)
                throw throwable
            }
        }
        basePath.removeEntry(oldId)
    }
}