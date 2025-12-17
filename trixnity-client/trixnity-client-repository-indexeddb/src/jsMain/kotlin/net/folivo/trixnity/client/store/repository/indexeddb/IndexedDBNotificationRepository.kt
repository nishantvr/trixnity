package net.folivo.trixnity.client.store.repository.indexeddb

import js.objects.unsafeJso
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.StoredNotification
import net.folivo.trixnity.client.store.repository.NotificationRepository
import net.folivo.trixnity.core.model.RoomId
import web.events.EventHandler
import web.idb.IDBDatabase

@OptIn(ExperimentalSerializationApi::class)
internal class IndexedDBNotificationRepository(
    json: Json
) : NotificationRepository,
    IndexedDBFullRepository<String, StoredNotification>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it) },
        valueSerializer = serializer(),
        json = json
    ) {
    companion object {
        const val objectStoreName = "notification"
        fun migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 8) createIndexedDBMinimalStoreRepository(database, objectStoreName) {
                createIndex("roomId", jsStringArrayOf("roomId"), unsafeJso { unique = false })
            }
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId) = withIndexedDBWrite { store ->
        store.index("roomId").openCursor(IDBValidKey(roomId.full))
            .onsuccess = EventHandler{ event ->
                val cursor = event.target.result ?: return@EventHandler
                store.delete(cursor.primaryKey)
            cursor.`continue`()
            }
    }
}