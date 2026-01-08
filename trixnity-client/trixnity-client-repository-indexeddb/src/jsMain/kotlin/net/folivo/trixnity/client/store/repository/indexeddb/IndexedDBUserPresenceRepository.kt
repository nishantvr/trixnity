package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.UserPresence
import net.folivo.trixnity.client.store.repository.UserPresenceRepository
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase

internal class IndexedDBUserPresenceRepository(
    json: Json
) : UserPresenceRepository,
    IndexedDBFullRepository<UserId, UserPresence>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it.full) },
        valueSerializer = serializer(),
        json = json
    ) {
    companion object {
        const val objectStoreName = "user_presence"
        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 7) createIndexedDBMinimalStoreRepository(database, objectStoreName)
        }
    }
}