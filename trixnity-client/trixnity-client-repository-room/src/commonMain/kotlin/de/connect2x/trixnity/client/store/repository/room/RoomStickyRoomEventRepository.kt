package de.connect2x.trixnity.client.store.repository.room

import androidx.room.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepositoryKey
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.core.model.RoomId

@Entity(
    tableName = "StickyRoomEvent",
    primaryKeys = ["roomId", "eventId"],
)
data class RoomStickyRoomEvent(
    val roomId: RoomId,
    @ColumnInfo(name = "eventId")
    val stickyKey: String,
    @ColumnInfo(defaultValue = "0")
    val endTimeMs: Long = 0,
    val value: String,
)

data class RoomStickyRoomEventKey(
    val roomId: RoomId,
    @ColumnInfo(name = "eventId")
    val stickyKey: String,
)

@Dao
interface StickyRoomEventDao {
    @Query("SELECT * FROM StickyRoomEvent WHERE roomId = :roomId")
    suspend fun getByRoomId(roomId: RoomId): List<RoomStickyRoomEvent>

    @Query("SELECT * FROM StickyRoomEvent WHERE roomId = :roomId AND eventId = :stickyKey LIMIT 1")
    suspend fun get(roomId: RoomId, stickyKey: String): RoomStickyRoomEvent?

    @Query("SELECT roomId, eventId FROM StickyRoomEvent WHERE endTimeMs <= :nowMs")
    suspend fun getExpiredKeys(nowMs: Long): List<RoomStickyRoomEventKey>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RoomStickyRoomEvent)

    @Query("DELETE FROM StickyRoomEvent WHERE roomId = :roomId")
    suspend fun deleteByRoomId(roomId: RoomId)

    @Query("DELETE FROM StickyRoomEvent WHERE roomId = :roomId AND eventId = :stickyKey")
    suspend fun delete(roomId: RoomId, stickyKey: String)

    @Query("DELETE FROM StickyRoomEvent")
    suspend fun deleteAll()
}

internal class RoomStickyRoomEventRepository(
    db: TrixnityRoomDatabase,
    private val json: Json,
) : StickyRoomEventRepository {

    private val dao = db.stickyRoomEvent()

    override suspend fun get(firstKey: RoomId): Map<String, StickyRoomEvent> = withRoomRead {
        dao.getByRoomId(firstKey).associate { entity ->
            entity.stickyKey to json.decodeFromString(entity.value)
        }
    }

    override suspend fun get(firstKey: RoomId, secondKey: String): StickyRoomEvent? = withRoomRead {
        dao.get(firstKey, secondKey)?.let { entity -> json.decodeFromString(entity.value) }
    }

    override suspend fun save(firstKey: RoomId, secondKey: String, value: StickyRoomEvent) = withRoomWrite {
        dao.insert(
            RoomStickyRoomEvent(
                roomId = firstKey,
                stickyKey = secondKey,
                endTimeMs = value.endTimeMs,
                value = json.encodeToString(value),
            )
        )
    }

    override suspend fun delete(firstKey: RoomId, secondKey: String) = withRoomWrite {
        dao.delete(firstKey, secondKey)
    }

    override suspend fun getExpiredKeys(nowMs: Long): Set<StickyRoomEventRepositoryKey> = withRoomRead {
        dao.getExpiredKeys(nowMs)
            .map { StickyRoomEventRepositoryKey(it.roomId, it.stickyKey) }
            .toSet()
    }

    override suspend fun deleteByRoomId(roomId: RoomId) = withRoomWrite {
        dao.deleteByRoomId(roomId)
    }

    override suspend fun deleteAll() = withRoomWrite {
        dao.deleteAll()
    }
}
