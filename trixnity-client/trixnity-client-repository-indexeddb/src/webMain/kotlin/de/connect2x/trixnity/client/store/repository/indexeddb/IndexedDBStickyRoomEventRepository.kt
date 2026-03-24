package de.connect2x.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepositoryKey
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import de.connect2x.trixnity.idb.utils.KeyPath
import de.connect2x.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase
import kotlin.math.min
import kotlin.time.Instant

@OptIn(MSC4354::class)
@Serializable
internal class IndexedDBStickyRoomEvent(
    val roomId: String,
    val eventId: String,
    val startTime: Instant? = null,
    val endTime: Instant? = null,
    // Derived field used for cleanup queries. Semantics: 0 = never expires.
    val endTimeMs: Long = 0,
    // Legacy fields (kept for backward compatible decoding).
    val fetchedAtMs: Long? = null,
    val stickyDurationTtlMs: Long? = null,
    @Contextual
    val event: RoomEvent<*>,
)

@OptIn(MSC4354::class)
internal class IndexedDBStickyRoomEventRepository(
    json: Json,
) : StickyRoomEventRepository,
    IndexedDBMapRepository<RoomId, String, StickyRoomEvent, IndexedDBStickyRoomEvent>(
        objectStoreName = objectStoreName,
        firstKeyIndexName = "roomId",
        firstKeySerializer = { arrayOf(it.full) },
        secondKeySerializer = { arrayOf(it) },
        secondKeyDestructor = { it.eventId },
        mapToRepresentation = { k1, k2, v ->
            IndexedDBStickyRoomEvent(
                roomId = k1.full,
                eventId = k2,
                startTime = v.startTime,
                endTime = v.endTime,
                endTimeMs = v.endTime?.toEpochMilliseconds() ?: 0,
                event = v.event,
            )
        },
        mapFromRepresentation = {
            val startTime = it.startTime
                ?: run {
                    val fetchedAtMs = it.fetchedAtMs
                    val startTimeMs = min(fetchedAtMs ?: it.event.originTimestamp, it.event.originTimestamp)
                    Instant.fromEpochMilliseconds(startTimeMs)
                }
            val endTime = it.endTime
                ?: it.endTimeMs
                    .takeIf { endTimeMs -> endTimeMs != 0L }
                    ?.let(Instant::fromEpochMilliseconds)
                ?: it.stickyDurationTtlMs?.let { ttl ->
                    Instant.fromEpochMilliseconds(startTime.toEpochMilliseconds() + ttl)
                }
            StickyRoomEvent(event = it.event, startTime = startTime, endTime = endTime)
        },
        representationSerializer = IndexedDBStickyRoomEvent.serializer(),
        json = json,
    ) {
    companion object {
        const val objectStoreName = "sticky_room_event"

        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 11)
                createIndexedDBTwoDimensionsStoreRepository(
                    database = database,
                    objectStoreName = objectStoreName,
                    keyPath = KeyPath.Multiple("roomId", "eventId"),
                    firstKeyIndexName = "roomId",
                    firstKeyIndexKeyPath = KeyPath.Single("roomId"),
                )
        }
    }

    override suspend fun getExpiredKeys(nowMs: Long): Set<StickyRoomEventRepositoryKey> = withIndexedDBRead { store ->
        val result = mutableSetOf<StickyRoomEventRepositoryKey>()
        store.openCursor().collect {
            val value = json.decodeFromDynamicNullable(representationSerializer, it.value) ?: return@collect
            if (value.endTimeMs != 0L && value.endTimeMs <= nowMs) {
                result.add(StickyRoomEventRepositoryKey(RoomId(value.roomId), value.eventId))
            }
        }
        result
    }

    override suspend fun deleteByRoomId(roomId: RoomId) = withIndexedDBWrite { store ->
        store.index("roomId").openCursor(keyOf(roomId.full))
            .collect {
                store.delete(it.primaryKey)
            }
    }
}
