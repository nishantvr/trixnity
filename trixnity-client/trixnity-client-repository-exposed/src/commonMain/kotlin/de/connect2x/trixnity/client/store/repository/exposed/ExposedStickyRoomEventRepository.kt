@file:OptIn(de.connect2x.trixnity.core.MSC4354::class)

package de.connect2x.trixnity.client.store.repository.exposed

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.RoomId
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.upsert

internal object ExposedStickyRoomEvent : Table("room_sticky_event") {
    val roomId = varchar("room_id", length = 255)
    val eventId = varchar("event_id", length = 255)
    override val primaryKey = PrimaryKey(roomId, eventId)
    val value = text("value")
}

internal class ExposedStickyRoomEventRepository(private val json: Json) : StickyRoomEventRepository {
    override suspend fun get(firstKey: RoomId): Map<EventId, StickyRoomEvent> = withExposedRead {
        ExposedStickyRoomEvent.selectAll()
            .where { ExposedStickyRoomEvent.roomId.eq(firstKey.full) }
            .associate {
                EventId(it[ExposedStickyRoomEvent.eventId]) to json.decodeFromString(it[ExposedStickyRoomEvent.value])
            }
    }

    override suspend fun get(firstKey: RoomId, secondKey: EventId): StickyRoomEvent? = withExposedRead {
        ExposedStickyRoomEvent.selectAll()
            .where {
                ExposedStickyRoomEvent.roomId.eq(firstKey.full) and ExposedStickyRoomEvent.eventId.eq(secondKey.full)
            }
            .firstOrNull()
            ?.let { json.decodeFromString(it[ExposedStickyRoomEvent.value]) }
    }

    override suspend fun save(firstKey: RoomId, secondKey: EventId, value: StickyRoomEvent): Unit = withExposedWrite {
        ExposedStickyRoomEvent.upsert {
            it[roomId] = firstKey.full
            it[eventId] = secondKey.full
            it[ExposedStickyRoomEvent.value] = json.encodeToString(value)
        }
    }

    override suspend fun delete(firstKey: RoomId, secondKey: EventId): Unit = withExposedWrite {
        ExposedStickyRoomEvent.deleteWhere {
            roomId.eq(firstKey.full) and eventId.eq(secondKey.full)
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId): Unit = withExposedWrite {
        ExposedStickyRoomEvent.deleteWhere { ExposedStickyRoomEvent.roomId.eq(roomId.full) }
    }

    override suspend fun deleteAll(): Unit = withExposedWrite {
        ExposedStickyRoomEvent.deleteAll()
    }
}
