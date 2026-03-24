package de.connect2x.trixnity.client.store.repository.room

import androidx.room.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Contextual
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepositoryKey
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import kotlin.math.min
import kotlin.time.Instant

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

    @Query("SELECT roomId, eventId FROM StickyRoomEvent WHERE endTimeMs != 0 AND endTimeMs <= :nowMs")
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

    @Serializable
    private data class LegacyStickyRoomEvent(
        @Contextual
        val event: RoomEvent<*>,
        @SerialName("fetched_at_ms")
        val fetchedAtMs: Long,
        @SerialName("sticky_duration_ttl_ms")
        val stickyDurationTtlMs: Long? = null,
        @SerialName("end_time_ms")
        val endTimeMs: Long = 0,
    )

    private fun decodeStickyRoomEvent(value: String): StickyRoomEvent =
        try {
            json.decodeFromString(value)
        } catch (_: Exception) {
            val legacy: LegacyStickyRoomEvent = json.decodeFromString(value)
            val startTimeMs = min(legacy.fetchedAtMs, legacy.event.originTimestamp)
            val endTime = legacy.endTimeMs
                .takeIf { it != 0L }
                ?.let(Instant::fromEpochMilliseconds)
                ?: legacy.stickyDurationTtlMs?.let { ttl -> Instant.fromEpochMilliseconds(startTimeMs + ttl) }
            StickyRoomEvent(
                event = legacy.event,
                startTime = Instant.fromEpochMilliseconds(startTimeMs),
                endTime = endTime,
            )
        }

    override suspend fun get(firstKey: RoomId): Map<String, StickyRoomEvent> = withRoomRead {
        dao.getByRoomId(firstKey).associate { entity ->
            entity.stickyKey to decodeStickyRoomEvent(entity.value)
        }
    }

    override suspend fun get(firstKey: RoomId, secondKey: String): StickyRoomEvent? = withRoomRead {
        dao.get(firstKey, secondKey)?.let { entity -> decodeStickyRoomEvent(entity.value) }
    }

    override suspend fun save(firstKey: RoomId, secondKey: String, value: StickyRoomEvent) = withRoomWrite {
        dao.insert(
            RoomStickyRoomEvent(
                roomId = firstKey,
                stickyKey = secondKey,
                endTimeMs = value.endTime?.toEpochMilliseconds() ?: 0,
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
