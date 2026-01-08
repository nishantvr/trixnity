@file:OptIn(ExperimentalWasmJsInterop::class)

package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToDynamic
import net.folivo.trixnity.client.store.repository.FullRepository
import net.folivo.trixnity.idb.utils.WrappedObjectStore
import net.folivo.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase

fun WrappedTransaction.createIndexedDBMinimalStoreRepository(
    database: IDBDatabase,
    objectStoreName: String,
    block: WrappedTransaction.(WrappedObjectStore) -> Unit = {},
) {
    createObjectStore(database, objectStoreName).apply {
        block(this)
    }
}

internal abstract class IndexedDBFullRepository<K, V : Any>(
    objectStoreName: String,
    val keySerializer: (K) -> Array<String>,
    val valueSerializer: KSerializer<V>,
    val json: Json,
) : FullRepository<K, V>, IndexedDBRepository(objectStoreName) {

    override suspend fun get(key: K): V? = withIndexedDBRead { store ->
        json.decodeFromDynamicNullable(valueSerializer, store.get(keyOf(keySerializer(key))))
    }

    @OptIn(ExperimentalSerializationApi::class)
    override suspend fun save(key: K, value: V): Unit = withIndexedDBWrite { store ->
        store.put(value = json.encodeToDynamic(valueSerializer, value), key = keyOf(keySerializer(key)))
    }

    override suspend fun delete(key: K): Unit = withIndexedDBWrite { store ->
        store.delete(keyOf(keySerializer(key)))
    }

    override suspend fun deleteAll(): Unit = withIndexedDBWrite { store ->
        store.clear()
    }

    override suspend fun getAll(): List<V> = withIndexedDBRead { store ->
        store.openCursor()
            .mapNotNull { json.decodeFromDynamicNullable(valueSerializer, it.value) }
            .toList()
    }
}