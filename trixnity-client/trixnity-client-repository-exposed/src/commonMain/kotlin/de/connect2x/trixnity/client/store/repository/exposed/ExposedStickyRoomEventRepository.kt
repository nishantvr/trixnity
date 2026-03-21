package de.connect2x.trixnity.client.store.repository.exposed

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepositoryKey
import de.connect2x.trixnity.core.model.RoomId
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.and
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
    override suspend fun get(firstKey: RoomId): Map<String, StickyRoomEvent> = withExposedRead {
        ExposedStickyRoomEvent.selectAll()
            .where { ExposedStickyRoomEvent.roomId.eq(firstKey.full) }
            .associate {
                it[ExposedStickyRoomEvent.stickyKey] to json.decodeFromString(it[ExposedStickyRoomEvent.value])
            }
    }

    override suspend fun get(firstKey: RoomId, secondKey: String): StickyRoomEvent? = withExposedRead {
        ExposedStickyRoomEvent.selectAll()
            .where {
                ExposedStickyRoomEvent.roomId.eq(firstKey.full) and ExposedStickyRoomEvent.stickyKey.eq(secondKey)
            }
            .firstOrNull()
            ?.let { json.decodeFromString(it[ExposedStickyRoomEvent.value]) }
    }

    override suspend fun save(firstKey: RoomId, secondKey: String, value: StickyRoomEvent): Unit = withExposedWrite {
        ExposedStickyRoomEvent.upsert {
            it[roomId] = firstKey.full
            it[stickyKey] = secondKey
            it[endTimeMs] = value.endTimeMs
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
            .where { ExposedStickyRoomEvent.endTimeMs.lessEq(nowMs) }
            .map {
                StickyRoomEventRepositoryKey(RoomId(it[ExposedStickyRoomEvent.roomId]), it[ExposedStickyRoomEvent.stickyKey])
            }
            .toSet()
    }
}
