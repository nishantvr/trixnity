package de.connect2x.trixnity.core.model.events

import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent.MessageEvent
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent.StateEvent
import de.connect2x.trixnity.core.model.events.UnsignedRoomEventData.UnsignedMessageEventData
import de.connect2x.trixnity.core.model.events.UnsignedRoomEventData.UnsignedStateEventData

@MSC4354
val RoomEvent<*>.sticky: StickyEventData?
    get() = when (this) {
        is MessageEvent<*> -> stickyData ?: msc4354StickyData
        is StateEvent<*> -> stickyData ?: msc4354StickyData
    }

@MSC4354
val UnsignedRoomEventData.stickyDurationTtlMs: Long?
    get() = when (this) {
        is UnsignedMessageEventData -> stickyDurationTtlMsData ?: msc4354StickyDurationTtlMsData
        is UnsignedStateEventData -> stickyDurationTtlMsData ?: msc4354StickyDurationTtlMsData
    }
