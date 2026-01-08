package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.ServerData
import net.folivo.trixnity.client.store.repository.ServerDataRepository
import net.folivo.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase

internal class IndexedServerDataRepository(json: Json) : ServerDataRepository,
    IndexedDBFullRepository<Long, ServerData>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it.toString()) },
        valueSerializer = serializer(),
        json = json
    ) {
    companion object {
        const val objectStoreName = "server_data"
        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 5) createIndexedDBMinimalStoreRepository(database, objectStoreName)
        }
    }
}