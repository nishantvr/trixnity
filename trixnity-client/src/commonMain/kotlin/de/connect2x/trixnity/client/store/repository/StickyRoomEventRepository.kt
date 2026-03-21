package de.connect2x.trixnity.client.store.repository

import de.connect2x.trixnity.client.store.StickyRoomEvent
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.RoomId

@MSC4354
data class StickyRoomEventRepositoryKey(
    val roomId: RoomId,
    val stickyKey: String,
)

@MSC4354
interface StickyRoomEventRepository : DeleteByRoomIdMapRepository<RoomId, String, StickyRoomEvent> {
    override fun serializeKey(firstKey: RoomId, secondKey: String): String =
        firstKey.full + secondKey

    /**
     * Returns keys for expired sticky events. Used for periodic cleanup.
     */
    suspend fun getExpiredKeys(nowMs: Long): Set<StickyRoomEventRepositoryKey>
}
