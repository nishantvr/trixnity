package net.folivo.trixnity.client.store.repository.indexeddb

import js.objects.unsafeJso
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.StoredNotificationUpdate
import net.folivo.trixnity.client.store.repository.NotificationUpdateRepository
import net.folivo.trixnity.core.model.RoomId
import web.events.EventHandler
import web.idb.IDBDatabase

@OptIn(ExperimentalSerializationApi::class)
internal class IndexedDBNotificationUpdateRepository(
    json: Json
) : NotificationUpdateRepository,
    IndexedDBFullRepository<String, StoredNotificationUpdate>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it) },
        valueSerializer = serializer(),
        json = json
    ) {
    companion object {
        const val objectStoreName = "notification_update"
        fun migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 8) createIndexedDBMinimalStoreRepository(database, objectStoreName) {
                createIndex("roomId", jsStringArrayOf("roomId"), unsafeJso { unique = false })
            }
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId) = withIndexedDBWrite { store ->
        store.index("roomId").openCursor(IDBValidKey(roomId.full))
            .onsuccess = EventHandler { event ->
                val cursor = event.target.result ?: return@EventHandler
                store.delete(cursor.primaryKey)
            cursor.`continue`()
            }
    }
}