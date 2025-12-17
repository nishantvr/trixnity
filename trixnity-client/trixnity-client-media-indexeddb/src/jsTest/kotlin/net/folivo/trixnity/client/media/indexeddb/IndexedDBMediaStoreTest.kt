@file:OptIn(ExperimentalWasmJsInterop::class)

package net.folivo.trixnity.client.media.indexeddb

import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.ktor.utils.io.core.toByteArray
import js.array.jsArrayOf
import js.core.JsPrimitives.toKotlinString
import js.typedarrays.Uint8Array
import js.typedarrays.toByteArray
import js.typedarrays.toUint8Array
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import net.folivo.trixnity.client.media.indexeddb.IndexedDBMediaStore.Companion.MEDIA_OBJECT_STORE_NAME
import net.folivo.trixnity.client.media.indexeddb.IndexedDBMediaStore.Companion.TMP_MEDIA_OBJECT_STORE_NAME
import net.folivo.trixnity.utils.nextString
import net.folivo.trixnity.utils.toByteArrayFlow
import web.blob.Blob
import web.blob.arrayBuffer
import web.blob.byteArray
import web.events.EventHandler
import web.idb.IDBDatabase
import web.idb.IDBRequest
import web.idb.IDBValidKey
import web.idb.indexedDB
import kotlin.coroutines.resume
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsString
import kotlin.js.length
import kotlin.js.toJsString
import kotlin.js.unsafeCast
import kotlin.random.Random
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds

class IndexedDBMediaStoreTest {

    @Suppress("DEPRECATION")
    private lateinit var cut: IndexedDBMediaStore
    private lateinit var database: IDBDatabase
    private lateinit var coroutineScope: CoroutineScope

    private val file1 = "file1"
    private val file2 = "file2"

    private suspend fun beforeTest() {
        @Suppress("DEPRECATION")
        cut = IndexedDBMediaStore(Random.nextString(22))
        coroutineScope = CoroutineScope(Dispatchers.Default)
        cut.init(coroutineScope)
        database = suspendCancellableCoroutine { continuation ->
            val request = indexedDB.open(cut.databaseName, 2.0)

            request.onsuccess = EventHandler { event ->
                continuation.resume(event.target.result)
            }
        }
    }

    private fun afterTest() {
        database.close()
        coroutineScope.cancel()
    }

    private fun test(
        testBody: suspend TestScope.() -> Unit
    ): TestResult = runTest(timeout = 5_000.milliseconds) {
        beforeTest()
        try {
            testBody()
        } finally {
            afterTest()
        }
    }

    @Test
    fun shouldInit() = test {
        // should not fail
        database.readTransaction(MEDIA_OBJECT_STORE_NAME, TMP_MEDIA_OBJECT_STORE_NAME) {
            objectStore(MEDIA_OBJECT_STORE_NAME)
            objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
        }
    }

    @Test
    fun shouldDeleteAll() = test {
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME, TMP_MEDIA_OBJECT_STORE_NAME) {
            val mediaStore = objectStore(MEDIA_OBJECT_STORE_NAME)
            mediaStore.put(ByteArray(0).toUint8Array(), IDBValidKey(file1))
            mediaStore.put(ByteArray(0).toUint8Array(), IDBValidKey(file2))
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.put(ByteArray(0).toUint8Array(), IDBValidKey(file1))
            tmpStore.put(ByteArray(0).toUint8Array(), IDBValidKey(file2))
        }
        database.readTransaction(MEDIA_OBJECT_STORE_NAME, TMP_MEDIA_OBJECT_STORE_NAME) {
            val mediaStore = objectStore(MEDIA_OBJECT_STORE_NAME)
            mediaStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 2 }
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 2 }
        }
        cut.deleteAll()
        database.readTransaction(MEDIA_OBJECT_STORE_NAME, TMP_MEDIA_OBJECT_STORE_NAME) {
            val mediaStore = objectStore(MEDIA_OBJECT_STORE_NAME)
            mediaStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
    }

    @Test
    fun shouldAddMedia() = test {
        cut.addMedia(file1, flowOf("h".toByteArray(), "i".toByteArray()))
        lateinit var blob: Blob
        database.readTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 1 }
            store.get(IDBValidKey(file1)).unsafeCast<IDBRequest<Blob>>().onsuccess =
                EventHandler { event ->
                    blob = event.target.result
                }
        }
        blob.byteArray().decodeToString() shouldBe "hi"
    }

    @Test
    fun shouldGetMedia() = test {
        val blob = Blob(jsArrayOf("hi".toJsString()))
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.put(blob, IDBValidKey(file1))
        }
        cut.getMedia(file1)?.toByteArray()?.decodeToString() shouldBe "hi"
    }

    @Test
    fun shouldGetMediaWhenNotExists() = test {
        cut.getMedia(file1)?.toByteArray()?.decodeToString() shouldBe null
    }

    @Test
    fun shouldDeleteMedia() = test {
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.put("hi".toJsString(), IDBValidKey(file1))
        }
        cut.deleteMedia(file1)
        database.readTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
    }

    @Test
    fun shouldDeleteMediaWhenNotExists() = test {
        // should not fail
        cut.deleteMedia(file1)
    }

    @Test
    fun shouldChangeMediaUrl() = test {
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.put("hi".toJsString(), IDBValidKey(file1))
        }
        cut.changeMediaUrl(file1, file2)
        database.readTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 1 }
            store.get(IDBValidKey(file2))
                .unsafeCast<IDBRequest<JsString>>()
                .onsuccess =
                EventHandler { event -> event.target.result.toKotlinString() shouldBe "hi" }
        }
    }

    @Test
    fun shouldChangeMediaUrlWhenFileNotExists() = test {
        cut.changeMediaUrl(file1, file2)
        database.readTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
    }

    @Test
    fun shouldDeleteTmpDatabaseOnStartup() = test {
        database.writeTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.put(ByteArray(0).toUint8Array(), IDBValidKey(file1))
        }
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 1 }
        }
        cut.init(coroutineScope)
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
    }

    @Test
    fun shouldDeleteTmpDirectoryOnShutdown() = test {
        database.writeTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.put(ByteArray(0).toUint8Array(), IDBValidKey(file1))
        }
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 1 }
        }
        coroutineScope.cancel()
        withContext(Dispatchers.Default) {
            delay(50.milliseconds)
        }
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
        cut.init(coroutineScope)
    }

    @Test
    fun shouldCreateTemporaryFile() = test {
        cut.init(coroutineScope)
        cut.addMedia("url1", "hi".encodeToByteArray().toByteArrayFlow())
        val platformMedia = cut.getMedia("url1").shouldNotBeNull()
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
        val tmpFile = platformMedia.getTemporaryFile().getOrThrow()
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 1 }
        }
        Uint8Array(tmpFile.file.arrayBuffer()).toByteArray().decodeToString() shouldBe "hi"
    }

    @Test
    fun shouldCreateTransformedTemporaryFile() = test {
        cut.init(coroutineScope)
        cut.addMedia("url1", "hi".encodeToByteArray().toByteArrayFlow())
        val platformMedia = cut.getMedia("url1").shouldNotBeNull()
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
        val tmpFile = platformMedia
            .transformByteArrayFlow { "###encrypted###".encodeToByteArray().toByteArrayFlow() }
            .getTemporaryFile()
            .getOrThrow()
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 1 }
        }
        Uint8Array(tmpFile.file.arrayBuffer()).toByteArray().decodeToString() shouldBe "###encrypted###"
    }

    @Test
    fun shouldDeleteTemporaryFile() = test {
        cut.init(coroutineScope)
        cut.addMedia("url1", "hi".encodeToByteArray().toByteArrayFlow())
        val platformMedia = cut.getMedia("url1").shouldNotBeNull()
        val tmpFile = platformMedia.getTemporaryFile().getOrThrow()
        tmpFile.delete()
        database.readTransaction(TMP_MEDIA_OBJECT_STORE_NAME) {
            val tmpStore = objectStore(TMP_MEDIA_OBJECT_STORE_NAME)
            tmpStore.getAll().onsuccess =
                EventHandler { event -> event.target.result.length shouldBe 0 }
        }
    }
}