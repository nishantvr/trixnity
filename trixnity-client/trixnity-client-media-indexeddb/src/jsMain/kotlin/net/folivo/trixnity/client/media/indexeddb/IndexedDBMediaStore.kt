@file:OptIn(ExperimentalWasmJsInterop::class)

package net.folivo.trixnity.client.media.indexeddb

import js.buffer.ArrayBuffer
import js.errors.toThrowable
import js.objects.unsafeJso
import js.typedarrays.Uint8Array
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import net.folivo.trixnity.client.MatrixClientConfiguration
import net.folivo.trixnity.client.media.CachedMediaStore
import net.folivo.trixnity.client.media.MediaStore
import net.folivo.trixnity.client.media.PlatformMedia
import net.folivo.trixnity.utils.ByteArrayFlow
import net.folivo.trixnity.utils.byteArrayFlowFromReadableStream
import net.folivo.trixnity.utils.nextString
import net.folivo.trixnity.utils.toByteArray
import net.folivo.trixnity.utils.writeTo
import org.koin.dsl.module
import web.blob.Blob
import web.events.EventHandler
import web.events.EventType
import web.events.addEventHandler
import web.http.BodyInit
import web.http.Response
import web.http.blob
import web.idb.IDBDatabase
import web.idb.IDBRequest
import web.idb.IDBTransaction
import web.idb.IDBTransactionDurability
import web.idb.IDBTransactionMode
import web.idb.IDBValidKey
import web.idb.indexedDB
import web.idb.readonly
import web.idb.readwrite
import web.idb.strict
import web.streams.TransformStream
import web.window.window
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.toJsArray
import kotlin.js.toJsString
import kotlin.js.unsafeCast
import kotlin.random.Random
import kotlin.time.Clock

@Deprecated("switch to createIndexedDBMediaStoreModule", ReplaceWith("createIndexedDBMediaStoreModule(databaseName)"))
class IndexedDBMediaStore(
    val databaseName: String = "trixnity_media",
    private val toByteArray: (suspend (uri: String, media: ByteArrayFlow, coroutineScope: CoroutineScope?, expectedSize: Long?, maxSize: Long?) -> ByteArray?)? = null,
) : MediaStore {
    companion object {
        const val MEDIA_OBJECT_STORE_NAME = "media"
        const val TMP_MEDIA_OBJECT_STORE_NAME = "tmp"
    }

    private lateinit var database: IDBDatabase
    override suspend fun init(coroutineScope: CoroutineScope) {
        database = suspendCancellableCoroutine { continuation ->
            val request = indexedDB.open(databaseName, 2.0)

            request.onsuccess = EventHandler { event ->
                continuation.resume(event.target.result)
            }

            request.onerror = EventHandler { event ->
                continuation.resumeWithException(event.target.error!!.toThrowable())
            }

            request.onupgradeneeded = EventHandler { event ->
                val database = event.target.result

                if (event.oldVersion < 1) {
                    database.createObjectStore(MEDIA_OBJECT_STORE_NAME)
                }

                if (event.oldVersion < 2) {
                    database.createObjectStore(TMP_MEDIA_OBJECT_STORE_NAME)
                }
            }

            request.onblocked = EventHandler {
                continuation.resumeWithException(Error("Database is blocked"))
            }
        }

        suspend fun clearTmp() = database.writeTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            objectStore(TMP_MEDIA_OBJECT_STORE_NAME).clear()
        }

        clearTmp()

        coroutineScope.coroutineContext.job.invokeOnCompletion {
            @OptIn(DelicateCoroutinesApi::class)
            GlobalScope.launch { clearTmp() }
        }
        window.addEventHandler(EventType("unload")) {
            @OptIn(DelicateCoroutinesApi::class)
            GlobalScope.launch { clearTmp() }
        }
    }

    override suspend fun clearCache() = deleteAll()

    override suspend fun deleteAll() =
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME, TMP_MEDIA_OBJECT_STORE_NAME) {
            objectStore(MEDIA_OBJECT_STORE_NAME).clear()
            objectStore(TMP_MEDIA_OBJECT_STORE_NAME).clear()
    }

    override suspend fun addMedia(url: String, content: ByteArrayFlow) = coroutineScope {
        val transformStream = TransformStream<Uint8Array<ArrayBuffer>, Uint8Array<ArrayBuffer>>()
        launch {
            content.writeTo(transformStream.writable)
        }
        val value = Response(BodyInit(transformStream.readable)).blob()
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.put(value, IDBValidKey(url))
        }
    }


    override suspend fun getMedia(url: String): IndexeddbPlatformMedia? {
        var blob: Blob? = null

        database.readTransaction(MEDIA_OBJECT_STORE_NAME) {

            val store = objectStore(MEDIA_OBJECT_STORE_NAME)

            val data = store.get(IDBValidKey(url)).unsafeCast<IDBRequest<Blob?>>()

            data.onsuccess = EventHandler { event -> blob = event.target.result }
            data.onerror = EventHandler {
                TODO()
            }
        }

        return blob?.let { BlobBasedIndexeddbPlatformMediaImpl(url, it) }
    }

    override suspend fun deleteMedia(url: String) {
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.delete(IDBValidKey(url))
        }
    }

    override suspend fun changeMediaUrl(oldUrl: String, newUrl: String) = suspendCancellableCoroutine { continuation ->
        val transaction = database.transaction(MEDIA_OBJECT_STORE_NAME, IDBTransactionMode.readwrite)

        transaction.oncomplete = EventHandler {
            continuation.resume(Unit)
        }

        val store = transaction.objectStore(MEDIA_OBJECT_STORE_NAME)

        val getRequest = store.get(IDBValidKey(oldUrl)).unsafeCast<IDBRequest<JsAny?>>()

        getRequest.onsuccess = EventHandler { event ->
            val value = event.target.result ?: return@EventHandler

            store.put(value, IDBValidKey(newUrl))
            store.delete(IDBValidKey(oldUrl))
        }
    }

    private inner class BlobBasedIndexeddbPlatformMediaImpl(
        private val url: String,
        private val file: Blob,
    ) : IndexeddbPlatformMedia {
        private val delegate = byteArrayFlowFromReadableStream { file.stream() }

        override fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): IndexeddbPlatformMedia =
            IndexeddbPlatformMediaImpl(url, delegate.let(transformer))

        override suspend fun getTemporaryFile(): Result<IndexeddbPlatformMedia.TemporaryFile> = runCatching {
            getTemporaryFile(file)
        }

        override suspend fun collect(collector: FlowCollector<ByteArray>) = delegate.collect(collector)

        override suspend fun toByteArray(
            coroutineScope: CoroutineScope?,
            expectedSize: Long?,
            maxSize: Long?
        ): ByteArray? =
            toByteArray?.invoke(url, delegate, coroutineScope, expectedSize, maxSize)
                ?: if (maxSize != null) delegate.toByteArray(maxSize) else delegate.toByteArray()
    }

    private inner class IndexeddbPlatformMediaImpl(
        private val url: String,
        private val delegate: ByteArrayFlow,
    ) : IndexeddbPlatformMedia, ByteArrayFlow by delegate {
        override fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): IndexeddbPlatformMedia =
            IndexeddbPlatformMediaImpl(url, delegate.let(transformer))

        override suspend fun getTemporaryFile(): Result<IndexeddbPlatformMedia.TemporaryFile> = runCatching {
            coroutineScope {
                val transformStream = TransformStream<Uint8Array<ArrayBuffer>, Uint8Array<ArrayBuffer>>()
                launch {
                    delegate.writeTo(transformStream.writable)
                }
                val file = Response(BodyInit(transformStream.readable)).blob()
                getTemporaryFile(file)
            }
        }

        override suspend fun toByteArray(
            coroutineScope: CoroutineScope?,
            expectedSize: Long?,
            maxSize: Long?
        ): ByteArray? =
            toByteArray?.invoke(url, delegate, coroutineScope, expectedSize, maxSize)
                ?: if (maxSize != null) delegate.toByteArray(maxSize) else delegate.toByteArray()
    }

    private suspend fun getTemporaryFile(file: Blob): IndexeddbPlatformMediaTemporaryFileImpl {
        val key = Random.nextString(12)
        lateinit var blob: Blob
        database.writeTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            store.put(file, IDBValidKey(key))
            val request = store.get(IDBValidKey(key)).unsafeCast<IDBRequest<Blob>>()

            request.onsuccess = EventHandler { event ->
                blob = event.target.result
            }
        }
        return IndexeddbPlatformMediaTemporaryFileImpl(blob, key)
    }

    private inner class IndexeddbPlatformMediaTemporaryFileImpl(
        override val file: Blob,
        private val key: String,
    ) : IndexeddbPlatformMedia.TemporaryFile {
        override suspend fun delete() {
            try {
                database.writeTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
                    val store = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
                    store.delete(IDBValidKey(key))
                }
            } catch (_: Exception) {

            }
        }
    }
}

internal class IndexedDBCachedMediaStore(
    databaseName: String = "trixnity_media",
    coroutineScope: CoroutineScope,
    configuration: MatrixClientConfiguration,
    clock: Clock,
) : CachedMediaStore(coroutineScope, configuration, clock) {
    @Suppress("DEPRECATION")
    private val delegate = IndexedDBMediaStore(databaseName, ::toByteArray)

    override suspend fun init(coroutineScope: CoroutineScope) = delegate.init(coroutineScope)
    override suspend fun addMedia(url: String, content: ByteArrayFlow) = delegate.addMedia(url, content)
    override suspend fun getMedia(url: String): PlatformMedia? = delegate.getMedia(url)
    override suspend fun deleteMedia(url: String) = delegate.deleteMedia(url)
    override suspend fun changeMediaUrl(oldUrl: String, newUrl: String) = delegate.changeMediaUrl(oldUrl, newUrl)
    override suspend fun clearCache() = delegate.clearCache()
    override suspend fun deleteAll() = delegate.deleteAll()
}

fun createIndexedDBMediaStoreModule(databaseName: String = "trixnity_media") = module {
    single<MediaStore> {
        IndexedDBCachedMediaStore(
            databaseName = databaseName,
            coroutineScope = get(),
            configuration = get(),
            clock = get()
        )
    }
}

suspend fun IDBDatabase.writeTransaction(
    vararg storeNames: String,
    action: IDBTransaction.() -> Unit
) = suspendCancellableCoroutine { continuation ->
    val transaction = transaction(
        storeNames.map(String::toJsString).toJsArray(),
        IDBTransactionMode.readwrite,
    )

    transaction.onerror = EventHandler {
        println("Error")
        TODO()
    }

    transaction.onabort = EventHandler {
        println("error")
        TODO()
    }

    transaction.oncomplete = EventHandler {
        continuation.resume(Unit)
    }

    transaction.action()

    transaction.commit()
}

suspend fun IDBDatabase.readTransaction(
    vararg storeNames: String,
    action: IDBTransaction.() -> Unit
) = suspendCancellableCoroutine { continuation ->
    val transaction = transaction(
        storeNames.map(String::toJsString).toJsArray(),
        IDBTransactionMode.readonly,
    )

    transaction.onerror = EventHandler {
        TODO()
    }

    transaction.onabort = EventHandler {
        TODO()
    }

    transaction.oncomplete = EventHandler {
        continuation.resume(Unit)
    }

    transaction.action()

    transaction.commit()
}