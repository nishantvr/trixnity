@file:OptIn(de.connect2x.trixnity.core.MSC4354::class)

package de.connect2x.trixnity.client.store.repository.room

import androidx.room.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.RoomId

@Entity(
    tableName = "StickyRoomEvent",
    primaryKeys = ["roomId", "eventId"],
)
data class RoomStickyRoomEvent(
    val roomId: RoomId,
    val eventId: EventId,
    val value: String,
)

@Dao
interface StickyRoomEventDao {
    @Query("SELECT * FROM StickyRoomEvent WHERE roomId = :roomId")
    suspend fun getByRoomId(roomId: RoomId): List<RoomStickyRoomEvent>

    @Query("SELECT * FROM StickyRoomEvent WHERE roomId = :roomId AND eventId = :eventId LIMIT 1")
    suspend fun get(roomId: RoomId, eventId: EventId): RoomStickyRoomEvent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RoomStickyRoomEvent)

    @Query("DELETE FROM StickyRoomEvent WHERE roomId = :roomId")
    suspend fun deleteByRoomId(roomId: RoomId)

    @Query("DELETE FROM StickyRoomEvent WHERE roomId = :roomId AND eventId = :eventId")
    suspend fun delete(roomId: RoomId, eventId: EventId)

    @Query("DELETE FROM StickyRoomEvent")
    suspend fun deleteAll()
}

internal class RoomStickyRoomEventRepository(
    db: TrixnityRoomDatabase,
    private val json: Json,
) : StickyRoomEventRepository {

    private val dao = db.stickyRoomEvent()

    override suspend fun get(firstKey: RoomId): Map<EventId, StickyRoomEvent> = withRoomRead {
        dao.getByRoomId(firstKey).associate { entity ->
            entity.eventId to json.decodeFromString(entity.value)
        }
    }

    override suspend fun get(firstKey: RoomId, secondKey: EventId): StickyRoomEvent? = withRoomRead {
        dao.get(firstKey, secondKey)?.let { entity -> json.decodeFromString(entity.value) }
    }

    override suspend fun save(firstKey: RoomId, secondKey: EventId, value: StickyRoomEvent) = withRoomWrite {
        dao.insert(
            RoomStickyRoomEvent(
                roomId = firstKey,
                eventId = secondKey,
                value = json.encodeToString(value),
            )
        )
    }

    override suspend fun delete(firstKey: RoomId, secondKey: EventId) = withRoomWrite {
        dao.delete(firstKey, secondKey)
    }

    override suspend fun deleteByRoomId(roomId: RoomId) = withRoomWrite {
        dao.deleteByRoomId(roomId)
    }

    override suspend fun deleteAll() = withRoomWrite {
        dao.deleteAll()
    }
}
