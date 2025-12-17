package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.store.repository.FullRepository
import web.events.EventHandler
import web.idb.IDBDatabase
import web.idb.IDBObjectStore
import web.idb.IDBRequest
import web.idb.IDBValidKey
import kotlin.js.JsAny
import kotlin.js.toJsArray
import kotlin.js.unsafeCast

fun createIndexedDBMinimalStoreRepository(
    database: IDBDatabase,
    objectStoreName: String,
    block: IDBObjectStore.() -> Unit = {},
) {
    database.createObjectStore(objectStoreName).apply {
        block()
    }
}

internal abstract class IndexedDBFullRepository<K, V : Any>(
    objectStoreName: String,
    val keySerializer: (K) -> Array<String>,
    val valueSerializer: KSerializer<V>,
    val json: Json,
) : FullRepository<K, V>, IndexedDBRepository(objectStoreName) {

    override suspend fun get(key: K): V? {
        var result: JsAny? = null
        withIndexedDBRead { store ->
            val request = store.get(IDBValidKey(keySerializer(key).map(::IDBValidKey).toTypedArray().toJsArray())).unsafeCast<IDBRequest<JsAny?>>()

            request.onsuccess = EventHandler { event ->
                result = event.target.result
            }
        }

        return json.decodeFromDynamicNullable(valueSerializer, result)
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun save(key: K, value: V) {
        val value = json.encodeToDynamic(valueSerializer, value)

        withIndexedDBWrite { store ->
            store.put(value = value, key = IDBValidKey(keySerializer(key).map(::IDBValidKey).toTypedArray().toJsArray()))
        }
    }

    override suspend fun delete(key: K) {
        withIndexedDBWrite { store ->
            store.delete(IDBValidKey(keySerializer(key).map(::IDBValidKey).toTypedArray().toJsArray()))
        }
    }

    override suspend fun deleteAll() {
        withIndexedDBWrite { store ->
            store.clear()
        }
    }

    override suspend fun getAll(): List<V> {
        val result = mutableListOf<JsAny?>()

        withIndexedDBRead { store ->
            val request = store.openCursor()

            request.onsuccess = EventHandler { event ->
                val cursor = event.target.result ?: return@EventHandler
                result.add(cursor.value)
                cursor.`continue`()
            }
        }

        return result
            .asSequence()
            .mapNotNull { json.decodeFromDynamicNullable(valueSerializer, it) }
            .toList()
    }
}