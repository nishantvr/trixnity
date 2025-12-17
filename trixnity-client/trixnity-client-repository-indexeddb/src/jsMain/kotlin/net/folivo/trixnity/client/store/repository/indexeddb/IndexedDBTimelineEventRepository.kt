package net.folivo.trixnity.client.store.repository.indexeddb

import js.objects.unsafeJso
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.store.TimelineEvent
import net.folivo.trixnity.client.store.repository.TimelineEventKey
import net.folivo.trixnity.client.store.repository.TimelineEventRepository
import net.folivo.trixnity.core.model.RoomId
import web.events.EventHandler
import web.idb.IDBDatabase

@OptIn(ExperimentalSerializationApi::class)
internal class IndexedDBTimelineEventRepository(
    json: Json
) : TimelineEventRepository,
    IndexedDBFullRepository<TimelineEventKey, TimelineEvent>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it.roomId.full, it.eventId.full) },
        valueSerializer = checkNotNull(json.serializersModule.getContextual(TimelineEvent::class)),
        json = json
    ) {
    companion object {
        const val objectStoreName = "timeline_event"
        fun migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 1) createIndexedDBMinimalStoreRepository(database, objectStoreName) {
                createIndex("roomId", jsStringArrayOf("event.room_id"), unsafeJso { unique = false })
            }
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId) = withIndexedDBWrite { store ->
        store.index("roomId")
            .openCursor(IDBValidKey(roomId.full))
            .onsuccess = EventHandler { event ->
                val cursor = event.target.result ?: return@EventHandler
                store.delete(cursor.primaryKey)
                cursor.`continue`()
        }
    }
}