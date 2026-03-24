package de.connect2x.trixnity.client.room

import de.connect2x.lognity.api.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import de.connect2x.trixnity.client.store.RoomStickyEventStore
import de.connect2x.trixnity.client.store.TransactionManager
import de.connect2x.trixnity.client.store.isEncrypted
import de.connect2x.trixnity.clientserverapi.client.MatrixClientServerApiClient
import de.connect2x.trixnity.clientserverapi.client.SyncEvents
import de.connect2x.trixnity.core.ClientEventEmitter.Priority
import de.connect2x.trixnity.core.EventHandler
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.unsubscribeOnCompletion
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import de.connect2x.trixnity.core.model.events.MessageEventContent
import de.connect2x.trixnity.core.model.events.StickyEventContent
import kotlin.time.Clock

private val log = Logger("de.connect2x.trixnity.client.room.StickyRoomEventHandler")

@MSC4354
class StickyRoomEventHandler(
    private val api: MatrixClientServerApiClient,
    private val roomStickyEventStore: RoomStickyEventStore,
    private val roomEventEncryptionServices: List<RoomEventEncryptionService>,
    private val tm: TransactionManager,
    private val clock: Clock,
) : EventHandler {
    private var handlerScope: CoroutineScope? = null

    override fun startInCoroutineScope(scope: CoroutineScope) {
        handlerScope = scope
        api.sync.subscribe(Priority.STORE_TIMELINE_EVENTS, ::handleSyncResponse).unsubscribeOnCompletion(scope)

        scope.launch {
            while (isActive) {
                delay(60_000)
                val nowMs = clock.now().toEpochMilliseconds()
                roomStickyEventStore.deleteExpired(nowMs)
            }
        }
    }

    internal suspend fun handleSyncResponse(syncEvents: SyncEvents) {
        val syncResponse = syncEvents.syncResponse
        val fetchedAt = clock.now()
        syncResponse.room?.join?.entries?.forEach { room ->
            val roomId = room.key
            val stickySection = room.value.sticky
            if (stickySection != null) {
                val events = stickySection.events.orEmpty()
                log.debug { "start save ${events.size} sticky events in $roomId" }
                val encryptedEvents = mutableListOf<RoomEvent.MessageEvent<*>>()
                events.forEach { event ->
                    val stickyKey = (event.content as? StickyEventContent)?.stickyKey
                    if (stickyKey != null) {
                        // compute start/end and save into store
                        val startTimeMs = min(fetchedAt.toEpochMilliseconds(), event.originTimestamp)
                        val durationMs = event.sticky?.durationMs
                        val clampedDurationMs = durationMs?.coerceAtMost(RoomStickyEventStore.MAX_STICKY_DURATION_MS)
                        val endTime = clampedDurationMs?.let { Instant.fromEpochMilliseconds(startTimeMs + it) }
                        val now = fetchedAt

                        if (endTime != null && endTime <= now) {
                            roomStickyEventStore.deleteByStickyKey(roomId, stickyKey)
                        } else {
                            val existing = roomStickyEventStore.getByStickyKey(roomId, stickyKey).first()
                            if (existing == null || when {
                                    existing.endTime == null -> false
                                    endTime == null -> true
                                    else -> endTime > existing.endTime
                                }) {
                                val stickyEvent = StickyRoomEvent(
                                    event = event,
                                    startTime = Instant.fromEpochMilliseconds(startTimeMs),
                                    endTime = endTime,
                                )
                                roomStickyEventStore.save(roomId, stickyKey, stickyEvent)
                            }
                        }
                    } else if (event is RoomEvent.MessageEvent<*> && event.isEncrypted) {
                        encryptedEvents += event
                    }
                }

                encryptedEvents.forEach { encryptedEvent ->
                    val scope = handlerScope ?: return@forEach
                    scope.launch {
                        val decryptedContent: MessageEventContent? =
                            roomEventEncryptionServices.decrypt(encryptedEvent)
                                ?.getOrNull()
                        val stickyKey = (decryptedContent as? StickyEventContent)?.stickyKey
                        if (decryptedContent != null && stickyKey != null) {
                            val decryptedEvent = RoomEvent.MessageEvent(
                                content = decryptedContent,
                                id = encryptedEvent.id,
                                sender = encryptedEvent.sender,
                                roomId = encryptedEvent.roomId,
                                originTimestamp = encryptedEvent.originTimestamp,
                                unsigned = encryptedEvent.unsigned,
                                sticky = encryptedEvent.sticky,
                            )
                            val insertNow = clock.now()
                            val startTimeMs = min(fetchedAt.toEpochMilliseconds(), decryptedEvent.originTimestamp)
                            val durationMs = decryptedEvent.sticky?.durationMs
                            val clampedDurationMs = durationMs?.coerceAtMost(RoomStickyEventStore.MAX_STICKY_DURATION_MS)
                            val endTime = clampedDurationMs?.let { Instant.fromEpochMilliseconds(startTimeMs + it) }
                            if (endTime != null && endTime <= insertNow) {
                                roomStickyEventStore.deleteByStickyKey(roomId, stickyKey)
                            } else {
                                val existing = roomStickyEventStore.getByStickyKey(roomId, stickyKey).first()
                                if (existing == null || when {
                                        existing.endTime == null -> false
                                        endTime == null -> true
                                        else -> endTime > existing.endTime
                                    }) {
                                    val stickyEvent = StickyRoomEvent(
                                        event = decryptedEvent,
                                        startTime = Instant.fromEpochMilliseconds(startTimeMs),
                                        endTime = endTime,
                                    )
                                    roomStickyEventStore.save(roomId, stickyKey, stickyEvent)
                                }
                            }
                        } else if (decryptedContent == null) {
                            log.debug { "could not decrypt sticky event ${encryptedEvent.id} in $roomId" }
                        }
                    }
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
