package de.connect2x.trixnity.client.store

import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import kotlin.time.Instant

@MSC4354
@Serializable
data class StickyRoomEvent(
    @Contextual
    val event: RoomEvent<*>,
    @SerialName("start_time")
    val startTime: Instant,
    @SerialName("end_time")
    val endTime: Instant? = null,
)
