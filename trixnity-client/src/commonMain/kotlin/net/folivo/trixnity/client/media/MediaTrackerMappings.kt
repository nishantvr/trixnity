package net.folivo.trixnity.client.media

import io.ktor.util.reflect.*
import net.folivo.trixnity.core.model.events.ClientEvent
import net.folivo.trixnity.core.model.events.RoomEventContent

data class MediaTrackerMappings(val mappings: List<MediaTrackerMapping<*>>)

suspend fun MediaTrackerMappings.trackMedia(
    event: ClientEvent.RoomEvent<*>,
    previousEvent: ClientEvent.RoomEvent<*>,
    isRedaction: Boolean
): MediaTrackerResult? {
    val foundMapping = mappings.find { event.content.instanceOf(it.kClass) }
    val tracker = if (foundMapping != null) {
        @Suppress("UNCHECKED_CAST")
        (foundMapping as MediaTrackerMapping<RoomEventContent>).tracker
    } else null
    @Suppress("UNCHECKED_CAST")
    return tracker?.invoke(
        event = event as ClientEvent.RoomEvent<RoomEventContent>,
        previousEvent = previousEvent as ClientEvent.RoomEvent<RoomEventContent>,
        isRedaction = isRedaction
    )
}

operator fun MediaTrackerMappings.plus(other: MediaTrackerMappings) =
    MediaTrackerMappings(this.mappings + other.mappings)

operator fun MediaTrackerMappings.plus(other: MediaTrackerMapping<*>) =
    MediaTrackerMappings(this.mappings + other)

class MediaTrackerMappingsBuilder {
    val mappings = mutableListOf<MediaTrackerMapping<*>>()
    inline fun <reified C : RoomEventContent> of(
        mediaTracker: MediaTracker<C>
    ) {
        mappings.add(MediaTrackerMapping(C::class, mediaTracker))
    }
}

fun createMediaTrackerMappings(builder: MediaTrackerMappingsBuilder.() -> Unit): MediaTrackerMappings =
    MediaTrackerMappings(
        MediaTrackerMappingsBuilder().apply(builder).mappings.toList()
    )
