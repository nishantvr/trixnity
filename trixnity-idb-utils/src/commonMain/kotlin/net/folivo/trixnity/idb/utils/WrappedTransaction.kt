@file:OptIn(ExperimentalWasmJsInterop::class)

package net.folivo.trixnity.idb.utils

import js.errors.toThrowable
import js.objects.unsafeJso
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import web.events.EventHandler
import web.idb.IDBDatabase
import web.idb.IDBIndexParameters
import web.idb.IDBRequest
import web.idb.IDBTransaction
import web.idb.IDBValidKey
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.toJsArray
import kotlin.js.toJsString
import kotlin.js.undefined
import kotlin.js.unsafeCast

value class WrappedTransaction(val tx: IDBTransaction) {

    fun objectStore(name: String): WrappedObjectStore = WrappedObjectStore(tx.objectStore(name))

    fun createObjectStore(
        database: IDBDatabase,
        name: String,
        keyPath: KeyPath? = null,
        autoIncrement: Boolean? = null
    ): WrappedObjectStore = WrappedObjectStore(database.createObjectStore(name, unsafeJso {
        this.autoIncrement = autoIncrement
        this.keyPath = when (keyPath) {
            null -> null
            is KeyPath.Single -> keyPath.value.toJsString()
            is KeyPath.Multiple -> keyPath.values.map(String::toJsString).toJsArray()
        }
    }))

    fun WrappedObjectStore.index(name: String): WrappedIndex = WrappedIndex(store.index(name))

    suspend fun <T : JsAny> WrappedObjectStore.get(key: IDBValidKey): T? =
        suspendCoroutine { continuation ->
            val request = store.get(key).unsafeCast<IDBRequest<JsAny?>>()

            request.onsuccess = EventHandler { event ->
                val value = when (val any = event.target.result) {
                    undefined -> null
                    else -> any.unsafeCast<T>()
                }

                continuation.resume(value)
            }

            request.onerror = EventHandler { event ->
                continuation.resumeWithException(Error("get error", event.target.error?.toThrowable()))
            }
        }

    suspend fun <T : JsAny> WrappedObjectStore.put(value: T, key: IDBValidKey? = null): Unit =
        suspendCoroutine { continuation ->
            val request = key?.let { store.put(value, it) } ?: store.put(value)

            request.onsuccess = EventHandler {
                continuation.resume(Unit)
            }

            request.onerror = EventHandler { event ->
                continuation.resumeWithException(Error("put error", event.target.error?.toThrowable()))
            }
        }

    suspend fun WrappedObjectStore.delete(key: IDBValidKey): Unit = suspendCoroutine { continuation ->
        val request = store.delete(key)

        request.onsuccess = EventHandler {
            continuation.resume(Unit)
        }

        request.onerror = EventHandler { event ->
            continuation.resumeWithException(Error("delete error", event.target.error?.toThrowable()))
        }
    }

    suspend fun WrappedObjectStore.clear(): Unit = suspendCoroutine { continuation ->
        val request = store.clear()

        request.onsuccess = EventHandler {
            continuation.resume(Unit)
        }

        request.onerror = EventHandler { event ->
            continuation.resumeWithException(Error("clear error", event.target.error?.toThrowable()))
        }
    }

    fun WrappedObjectStore.openCursor(key: IDBValidKey? = null): Flow<CursorItem> = callbackFlow {
        val request = key?.let { store.openCursor(it) } ?: store.openCursor()

        request.onsuccess = EventHandler { event ->
            val cursor = event.target.result

            if (cursor == null) {
                channel.close()
            } else {
                channel.trySend(CursorItem(cursor.primaryKey, cursor.value))
                cursor.`continue`()
            }
        }

        request.onerror = EventHandler { event ->
            channel.close(Error("cursor", event.target.error?.toThrowable()))
        }

        awaitClose {
            request.onsuccess = null
            request.onerror = null
        }
    }

    fun WrappedIndex.openCursor(key: IDBValidKey? = null): Flow<CursorItem> = callbackFlow {
        val request = key?.let { index.openCursor(it) } ?: index.openCursor()

        request.onsuccess = EventHandler { event ->
            val cursor = event.target.result


            if (cursor == null) {
                channel.close()
            } else {
                channel.trySend(CursorItem(cursor.primaryKey, cursor.value))
                cursor.`continue`()
            }
        }

        request.onerror = EventHandler { event ->
            channel.close(Error("cursor", event.target.error?.toThrowable()))
        }

        awaitClose {
            request.onsuccess = null
            request.onerror = null
        }
    }

    fun WrappedIndex.openKeyCursor(key: IDBValidKey? = null): Flow<IDBValidKey> = callbackFlow {
        val request = key?.let { index.openKeyCursor(it) } ?: index.openKeyCursor()

        request.onsuccess = EventHandler { event ->
            val cursor = event.target.result

            if (cursor == null) {
                channel.close()
            } else {
                channel.trySend(cursor.primaryKey)
                cursor.`continue`()
            }
        }

        request.onerror = EventHandler { event ->
            channel.close(Error("cursor", event.target.error?.toThrowable()))
        }

        awaitClose {
            request.onsuccess = null
            request.onerror = null
        }
    }

    fun WrappedObjectStore.createIndex(
        name: String,
        keyPath: KeyPath,
        unique: Boolean? = null,
        multiEntry: Boolean? = null
    ): WrappedIndex {
        val options = unsafeJso<IDBIndexParameters> {
            this.unique = unique
            this.multiEntry = multiEntry
        }

        return WrappedIndex(
            when (keyPath) {
                is KeyPath.Single -> store.createIndex(name, keyPath.value, options)
                is KeyPath.Multiple -> store.createIndex(
                    name,
                    keyPath.values.map(String::toJsString).toJsArray(),
                    options
                )
            }
        )
    }
}