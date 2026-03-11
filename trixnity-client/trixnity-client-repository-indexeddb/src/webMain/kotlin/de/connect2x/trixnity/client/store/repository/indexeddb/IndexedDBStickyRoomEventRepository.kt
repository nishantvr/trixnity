@file:OptIn(de.connect2x.trixnity.core.MSC4354::class)

package de.connect2x.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import de.connect2x.trixnity.idb.utils.KeyPath
import de.connect2x.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase

@Serializable
internal class IndexedDBStickyRoomEvent(
    val roomId: String,
    val eventId: String,
    val fetchedAtMs: Long,
    val stickyDurationTtlMs: Long? = null,
    @Contextual
    val event: RoomEvent<*>,
)

internal class IndexedDBStickyRoomEventRepository(
    json: Json,
) : StickyRoomEventRepository,
    IndexedDBMapRepository<RoomId, EventId, StickyRoomEvent, IndexedDBStickyRoomEvent>(
        objectStoreName = objectStoreName,
        firstKeyIndexName = "roomId",
        firstKeySerializer = { arrayOf(it.full) },
        secondKeySerializer = { arrayOf(it.full) },
        secondKeyDestructor = { EventId(it.eventId) },
        mapToRepresentation = { k1, k2, v ->
            IndexedDBStickyRoomEvent(
                roomId = k1.full,
                eventId = k2.full,
                fetchedAtMs = v.fetchedAtMs,
                stickyDurationTtlMs = v.stickyDurationTtlMs,
                event = v.event,
            )
        },
        mapFromRepresentation = {
            StickyRoomEvent(
                event = it.event,
                fetchedAtMs = it.fetchedAtMs,
                stickyDurationTtlMs = it.stickyDurationTtlMs,
            )
        },
        representationSerializer = IndexedDBStickyRoomEvent.serializer(),
        json = json,
    ) {
    companion object {
        const val objectStoreName = "sticky_room_event"

        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 10)
                createIndexedDBTwoDimensionsStoreRepository(
                    database = database,
                    objectStoreName = objectStoreName,
                    keyPath = KeyPath.Multiple("roomId", "eventId"),
                    firstKeyIndexName = "roomId",
                    firstKeyIndexKeyPath = KeyPath.Single("roomId"),
                ) { store ->
                    store.createIndex("roomId", KeyPath.Single("roomId"), unique = false)
                }
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId) = withIndexedDBWrite { store ->
        store.index("roomId").openCursor(keyOf(roomId.full))
            .collect {
                store.delete(it.primaryKey)
            }
    }
}
