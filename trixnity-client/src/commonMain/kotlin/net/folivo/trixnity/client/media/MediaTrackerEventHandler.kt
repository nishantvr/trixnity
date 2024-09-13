package net.folivo.trixnity.client.media

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import net.folivo.trixnity.client.store.MediaMetaDataStore
import net.folivo.trixnity.client.store.RoomStateStore
import net.folivo.trixnity.client.store.RoomTimelineStore
import net.folivo.trixnity.client.store.TransactionManager
import net.folivo.trixnity.clientserverapi.client.MatrixClientServerApiClient
import net.folivo.trixnity.core.ClientEventEmitter.Priority
import net.folivo.trixnity.core.EventHandler
import net.folivo.trixnity.core.model.events.ClientEvent
import net.folivo.trixnity.core.model.events.RoomEventContent
import net.folivo.trixnity.core.model.events.StateEventContent
import net.folivo.trixnity.core.model.events.m.room.RedactionEventContent
import net.folivo.trixnity.core.subscribeEventList
import net.folivo.trixnity.core.unsubscribeOnCompletion

private val log = KotlinLogging.logger { }

class MediaTrackerEventHandler(
    private val api: MatrixClientServerApiClient,
    private val mediaTrackerMappings: MediaTrackerMappings,
    private val mediaMetaDataStore: MediaMetaDataStore,
    private val mediaService: MediaService,
    private val roomTimelineStore: RoomTimelineStore,
    private val roomStateStore: RoomStateStore,
    private val tm: TransactionManager,
) : EventHandler {
    override fun startInCoroutineScope(scope: CoroutineScope) {
        api.sync.subscribeEventList<RoomEventContent, ClientEvent.RoomEvent<RoomEventContent>>(
            Priority.DEFAULT,
            ::trackMediaOfRoomEvents
        ).unsubscribeOnCompletion(scope)
    }

    // FIXME test
    // FIXME move to getTimelineEvent ???
    suspend fun trackMediaOfRoomEvents(events: List<ClientEvent.RoomEvent<RoomEventContent>>) = coroutineScope {
        val mediaMetaData = events.mapNotNull { event ->
            val content = event.content
            val previousEvent = if (event is ClientEvent.RoomEvent.StateEvent) {
                roomStateStore.getByStateKey(event.roomId, (content as StateEventContent)::class, event.stateKey)
                    .first()
            } else null
            if (content is RedactionEventContent) {
                val redactedEvent = roomTimelineStore.get(content.redacts, event.roomId).first()?.event
                if (redactedEvent != null) {
                    mediaTrackerMappings.trackMedia(redactedEvent, previousEvent as ClientEvent.RoomEvent<*>, true)
                } else null
            } else {
                mediaTrackerMappings.trackMedia(event, previousEvent as ClientEvent.RoomEvent<*>, false)
            }
        }
        val addMediaMetaData = mediaMetaData.map { it.add }.flatten()
        val deleteMediaMetaData = mediaMetaData.map { it.add }.flatten()
        deleteMediaMetaData.forEach {
            mediaService.deleteMedia(it.mxcUri)
        }
        tm.transaction {
            mediaMetaDataStore.saveAllMediaMetaData(addMediaMetaData)
            mediaMetaDataStore.deleteAllMediaMetaData(deleteMediaMetaData)
        }
    }
}