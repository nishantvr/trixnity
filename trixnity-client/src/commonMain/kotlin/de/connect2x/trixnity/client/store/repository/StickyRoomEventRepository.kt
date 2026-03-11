package de.connect2x.trixnity.client.store.repository

import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.RoomId

@MSC4354
interface StickyRoomEventRepository : DeleteByRoomIdMapRepository<RoomId, EventId, StickyRoomEvent> {
    override fun serializeKey(firstKey: RoomId, secondKey: EventId): String =
        firstKey.full + secondKey.full
}
