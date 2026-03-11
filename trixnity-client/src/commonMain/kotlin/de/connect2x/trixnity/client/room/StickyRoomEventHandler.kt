package de.connect2x.trixnity.client.room

import de.connect2x.lognity.api.logger.Logger
import kotlinx.coroutines.CoroutineScope
import de.connect2x.trixnity.client.store.RoomStickyEventStore
import de.connect2x.trixnity.client.store.TransactionManager
import de.connect2x.trixnity.clientserverapi.client.MatrixClientServerApiClient
import de.connect2x.trixnity.clientserverapi.client.SyncEvents
import de.connect2x.trixnity.core.ClientEventEmitter.Priority
import de.connect2x.trixnity.core.EventHandler
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.unsubscribeOnCompletion
import kotlin.time.Clock

private val log = Logger("de.connect2x.trixnity.client.room.StickyRoomEventHandler")

@MSC4354
class StickyRoomEventHandler(
    private val api: MatrixClientServerApiClient,
    private val roomStickyEventStore: RoomStickyEventStore,
    private val tm: TransactionManager,
    private val clock: Clock,
) : EventHandler {
    override fun startInCoroutineScope(scope: CoroutineScope) {
        api.sync.subscribe(Priority.STORE_TIMELINE_EVENTS, ::handleSyncResponse).unsubscribeOnCompletion(scope)
    }

    internal suspend fun handleSyncResponse(syncEvents: SyncEvents) {
        val syncResponse = syncEvents.syncResponse
        val nowMs = clock.now().toEpochMilliseconds()
        syncResponse.room?.join?.entries?.forEach { room ->
            val roomId = room.key
            val stickySection = room.value.sticky ?: room.value.msc4354Sticky
            if (stickySection != null) {
                val events = stickySection.events.orEmpty()
                log.debug { "start save ${events.size} sticky events in $roomId" }
                tm.writeTransaction {
                    roomStickyEventStore.replaceAll(roomId, events, nowMs)
                }
                log.debug { "finished save ${events.size} sticky events in $roomId" }
            }
        }
        syncResponse.room?.leave?.keys?.forEach { roomId ->
            log.debug { "delete sticky events for left room $roomId" }
            tm.writeTransaction {
                roomStickyEventStore.deleteByRoomId(roomId)
            }
        }
    }
}
