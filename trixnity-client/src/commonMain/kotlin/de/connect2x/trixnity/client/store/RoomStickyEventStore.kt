package de.connect2x.trixnity.client.store

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import de.connect2x.trixnity.client.MatrixClientConfiguration
import de.connect2x.trixnity.client.store.cache.MapDeleteByRoomIdRepositoryObservableCache
import de.connect2x.trixnity.client.store.cache.MapRepositoryCoroutinesCacheKey
import de.connect2x.trixnity.client.store.cache.ObservableCacheStatisticCollector
import de.connect2x.trixnity.client.store.repository.RepositoryTransactionManager
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import de.connect2x.trixnity.core.model.events.stickyDurationTtlMs
import kotlin.time.Clock

@MSC4354
class RoomStickyEventStore(
    stickyRoomEventRepository: StickyRoomEventRepository,
    tm: RepositoryTransactionManager,
    config: MatrixClientConfiguration,
    statisticCollector: ObservableCacheStatisticCollector,
    storeScope: CoroutineScope,
    clock: Clock,
) : Store {
    private val stickyRoomEventCache = MapDeleteByRoomIdRepositoryObservableCache(
        stickyRoomEventRepository,
        tm,
        storeScope,
        clock,
        config.cacheExpireDurations.timelineEvent,
    ) { it.firstKey }.also(statisticCollector::addCache)

    override suspend fun clearCache() = deleteAll()
    override suspend fun deleteAll() {
        stickyRoomEventCache.deleteAll()
    }

    suspend fun deleteByRoomId(roomId: RoomId) {
        stickyRoomEventCache.deleteByRoomId(roomId)
    }

    fun get(roomId: RoomId): Flow<Map<EventId, Flow<StickyRoomEvent?>>> =
        stickyRoomEventCache.readByFirstKey(roomId)

    fun getByEventId(roomId: RoomId, eventId: EventId): Flow<StickyRoomEvent?> =
        stickyRoomEventCache.get(MapRepositoryCoroutinesCacheKey(roomId, eventId))

    @OptIn(MSC4354::class)
    suspend fun replaceAll(roomId: RoomId, events: List<RoomEvent<*>>, fetchedAtMs: Long) {
        deleteByRoomId(roomId)
        events.forEach { event ->
            stickyRoomEventCache.set(
                MapRepositoryCoroutinesCacheKey(roomId, event.id),
                StickyRoomEvent(
                    event = event,
                    fetchedAtMs = fetchedAtMs,
                    stickyDurationTtlMs = event.unsigned?.stickyDurationTtlMs,
                )
            )
        }
    }

    suspend fun snapshot(roomId: RoomId): List<StickyRoomEvent> =
        get(roomId).first().values.mapNotNull { it.first() }
}
