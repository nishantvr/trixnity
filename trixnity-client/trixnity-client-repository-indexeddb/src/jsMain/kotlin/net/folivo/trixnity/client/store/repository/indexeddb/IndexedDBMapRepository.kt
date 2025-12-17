package net.folivo.trixnity.client.store.repository.indexeddb

import js.objects.unsafeJso
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.store.repository.MapRepository
import web.events.EventHandler
import web.idb.IDBDatabase
import web.idb.IDBObjectStore
import web.idb.IDBRequest
import web.idb.IDBValidKey
import kotlin.js.JsAny
import kotlin.js.JsArray
import kotlin.js.JsString
import kotlin.js.unsafeCast

fun createIndexedDBTwoDimensionsStoreRepository(
    database: IDBDatabase,
    objectStoreName: String,
    keyPath: JsArray<JsString>,
    firstKeyIndexName: String,
    firstKeyIndexKeyPath: JsArray<JsString>,
    block: IDBObjectStore.() -> Unit = {},
) {
    database.createObjectStore(objectStoreName, unsafeJso {
        this.keyPath = keyPath
    }).apply {
        createIndex(firstKeyIndexName, firstKeyIndexKeyPath, unsafeJso { unique = false })
        block()
    }
}

@OptIn(ExperimentalSerializationApi::class)
internal abstract class IndexedDBMapRepository<K1, K2, V, R : Any>(
    objectStoreName: String,
    val firstKeyIndexName: String,
    val firstKeySerializer: (K1) -> Array<String>,
    val secondKeySerializer: (K2) -> Array<String>,
    val secondKeyDestructor: (R) -> K2,
    val mapToRepresentation: (K1, K2, V) -> R,
    val mapFromRepresentation: (R) -> V,
    val representationSerializer: KSerializer<R>,
    val json: Json
) : MapRepository<K1, K2, V>, IndexedDBRepository(objectStoreName) {

    protected fun keyOf(keys: Array<String>) = IDBValidKey(*keys)

    override suspend fun get(firstKey: K1): Map<K2, V> {
        val result = mutableListOf<JsAny?>()

        withIndexedDBRead { store ->
            store.index(firstKeyIndexName)
                .openCursor(keyOf(firstKeySerializer(firstKey)))
                .onsuccess = EventHandler { event ->
                    val cursor = event.target.result ?: return@EventHandler
                    result.add(cursor.value)
                    cursor.`continue`()
                }
        }

        return result
            .asSequence()
            .mapNotNull {
                json.decodeFromDynamicNullable(representationSerializer, it)
            }
            .associate { secondKeyDestructor(it) to mapFromRepresentation(it) }
    }

    override suspend fun get(firstKey: K1, secondKey: K2): V? {
        var result: JsAny? = null
        withIndexedDBRead { store ->
            store.get(keyOf(firstKeySerializer(firstKey) + secondKeySerializer(secondKey)))
                .unsafeCast<IDBRequest<JsAny?>>()
                .onsuccess = EventHandler { event ->
                    result = event.target.result
            }
        }

        return json.decodeFromDynamicNullable(representationSerializer, result)?.let(mapFromRepresentation)
    }

    override suspend fun save(firstKey: K1, secondKey: K2, value: V): Unit {
        val value = json.encodeToDynamic(
            representationSerializer,
            mapToRepresentation(firstKey, secondKey, value)
        )
        withIndexedDBWrite { store ->
            store.put(value)
        }
    }

    override suspend fun delete(firstKey: K1, secondKey: K2): Unit {
        withIndexedDBWrite { store ->
            store.delete(keyOf(firstKeySerializer(firstKey) + secondKeySerializer(secondKey)))
        }
    }

    override suspend fun deleteAll(): Unit = withIndexedDBWrite { store ->
        store.clear()
    }
}