package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.StoredNotificationState
import net.folivo.trixnity.client.store.repository.NotificationStateRepository
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase

@OptIn(ExperimentalSerializationApi::class)
internal class IndexedDBNotificationStateRepository(
    json: Json
) : NotificationStateRepository,
    IndexedDBFullRepository<RoomId, StoredNotificationState>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it.full) },
        valueSerializer = serializer(),
        json = json
    ) {
    companion object {
        const val objectStoreName = "notification_state"
        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 8) createIndexedDBMinimalStoreRepository(database, objectStoreName)
        }
    }
}