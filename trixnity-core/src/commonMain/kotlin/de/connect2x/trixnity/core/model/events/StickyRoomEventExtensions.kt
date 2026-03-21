package de.connect2x.trixnity.core.model.events

import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent.MessageEvent
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent.StateEvent
import de.connect2x.trixnity.core.model.events.UnsignedRoomEventData.UnsignedMessageEventData
import de.connect2x.trixnity.core.model.events.UnsignedRoomEventData.UnsignedStateEventData

@MSC4354
val RoomEvent<*>.sticky: StickyEventData?
    get() = stickyData

@MSC4354
val UnsignedRoomEventData.stickyDurationTtlMs: Long?
    get() = stickyDurationTtlMsData
