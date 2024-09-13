package net.folivo.trixnity.client.media

import net.folivo.trixnity.client.store.MediaMetaData
import net.folivo.trixnity.core.model.events.ClientEvent
import net.folivo.trixnity.core.model.events.RoomEventContent

data class MediaTrackerResult(val add: List<MediaMetaData>, val delete: List<MediaMetaData>)

fun interface MediaTracker<C : RoomEventContent> {
    suspend operator fun invoke(
        event: ClientEvent.RoomEvent<C>,
        previousEvent: ClientEvent.RoomEvent<C>?,
        isRedaction: Boolean
    ): MediaTrackerResult
}