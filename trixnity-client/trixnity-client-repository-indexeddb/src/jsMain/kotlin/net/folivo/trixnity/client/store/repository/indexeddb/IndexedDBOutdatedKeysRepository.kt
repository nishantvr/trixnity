package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.repository.OutdatedKeysRepository
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase

internal class IndexedDBOutdatedKeysRepository(
    json: Json
) : OutdatedKeysRepository,
    IndexedDBFullRepository<Long, Set<UserId>>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it.toString()) },
        valueSerializer = serializer(),
        json = json
    ) {
    companion object {
        const val objectStoreName = "outdated_keys"
        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 1) createIndexedDBMinimalStoreRepository(database, objectStoreName)
        }
    }
}