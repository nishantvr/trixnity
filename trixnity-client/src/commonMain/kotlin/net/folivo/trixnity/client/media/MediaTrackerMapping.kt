package net.folivo.trixnity.client.media

import net.folivo.trixnity.core.model.events.RoomEventContent
import kotlin.reflect.KClass

data class MediaTrackerMapping<C : RoomEventContent>(
    val kClass: KClass<C>,
    val tracker: MediaTracker<C>
)