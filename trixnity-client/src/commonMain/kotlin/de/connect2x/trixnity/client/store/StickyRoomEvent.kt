package de.connect2x.trixnity.client.store

import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent

@MSC4354
@Serializable
data class StickyRoomEvent(
    @Contextual
    val event: RoomEvent<*>,
    @SerialName("fetched_at_ms")
    val fetchedAtMs: Long,
    @SerialName("sticky_duration_ttl_ms")
    val stickyDurationTtlMs: Long? = null,
    @SerialName("end_time_ms")
    val endTimeMs: Long = 0,
)
