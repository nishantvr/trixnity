package de.connect2x.trixnity.client.store.repository.exposed

import kotlinx.serialization.encodeToString
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Contextual
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepositoryKey
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import kotlin.math.min
import kotlin.time.Instant
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.not
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.upsert

internal object ExposedStickyRoomEvent : Table("room_sticky_event") {
    val roomId = varchar("room_id", length = 255)
    val stickyKey = varchar("sticky_key", length = 255)
    override val primaryKey = PrimaryKey(roomId, stickyKey)
    val endTimeMs = long("end_time_ms")
    val value = text("value")
}

internal class ExposedStickyRoomEventRepository(private val json: Json) : StickyRoomEventRepository {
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

    override suspend fun get(firstKey: RoomId): Map<String, StickyRoomEvent> = withExposedRead {
        ExposedStickyRoomEvent.selectAll()
            .where { ExposedStickyRoomEvent.roomId.eq(firstKey.full) }
            .associate {
                it[ExposedStickyRoomEvent.stickyKey] to decodeStickyRoomEvent(it[ExposedStickyRoomEvent.value])
            }
    }

    override suspend fun get(firstKey: RoomId, secondKey: String): StickyRoomEvent? = withExposedRead {
        ExposedStickyRoomEvent.selectAll()
            .where {
                ExposedStickyRoomEvent.roomId.eq(firstKey.full) and ExposedStickyRoomEvent.stickyKey.eq(secondKey)
            }
            .firstOrNull()
            ?.let { decodeStickyRoomEvent(it[ExposedStickyRoomEvent.value]) }
    }

    override suspend fun save(firstKey: RoomId, secondKey: String, value: StickyRoomEvent): Unit = withExposedWrite {
        ExposedStickyRoomEvent.upsert {
            it[roomId] = firstKey.full
            it[stickyKey] = secondKey
            it[endTimeMs] = value.endTime?.toEpochMilliseconds() ?: 0
            it[ExposedStickyRoomEvent.value] = json.encodeToString(value)
        }
    }

    override suspend fun delete(firstKey: RoomId, secondKey: String): Unit = withExposedWrite {
        ExposedStickyRoomEvent.deleteWhere {
            roomId.eq(firstKey.full) and stickyKey.eq(secondKey)
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId): Unit = withExposedWrite {
        ExposedStickyRoomEvent.deleteWhere { ExposedStickyRoomEvent.roomId.eq(roomId.full) }
    }

    override suspend fun deleteAll(): Unit = withExposedWrite {
        ExposedStickyRoomEvent.deleteAll()
    }

    override suspend fun getExpiredKeys(nowMs: Long): Set<StickyRoomEventRepositoryKey> = withExposedRead {
        ExposedStickyRoomEvent.selectAll()
            .where { ExposedStickyRoomEvent.endTimeMs.lessEq(nowMs) and not(ExposedStickyRoomEvent.endTimeMs.eq(0)) }
            .map {
                StickyRoomEventRepositoryKey(RoomId(it[ExposedStickyRoomEvent.roomId]), it[ExposedStickyRoomEvent.stickyKey])
            }
            .toSet()
    }
}
