package de.connect2x.trixnity.client.store

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import de.connect2x.trixnity.client.MatrixClientConfiguration
import de.connect2x.trixnity.client.store.cache.MapDeleteByRoomIdRepositoryObservableCache
import de.connect2x.trixnity.client.store.cache.MapRepositoryCoroutinesCacheKey
import de.connect2x.trixnity.client.store.cache.ObservableCacheStatisticCollector
import de.connect2x.trixnity.client.store.repository.RepositoryTransactionManager
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepository
import de.connect2x.trixnity.client.store.repository.StickyRoomEventRepositoryKey
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.events.sticky
import kotlin.time.Clock
import kotlin.math.min

@MSC4354
class RoomStickyEventStore(
    stickyRoomEventRepository: StickyRoomEventRepository,
    tm: RepositoryTransactionManager,
    config: MatrixClientConfiguration,
    statisticCollector: ObservableCacheStatisticCollector,
    storeScope: CoroutineScope,
    clock: Clock,
) : Store {
    private val stickyRoomEventRepository: StickyRoomEventRepository = stickyRoomEventRepository
    private val repositoryTm: RepositoryTransactionManager = tm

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

    suspend fun deleteByStickyKey(roomId: RoomId, stickyKey: String) {
        stickyRoomEventCache.set(
            MapRepositoryCoroutinesCacheKey(roomId, stickyKey),
            null,
        )
    }

    suspend fun deleteByEventId(roomId: RoomId, eventId: EventId) {
        val snapshot = snapshotByStickyKey(roomId)
        snapshot.entries
            .asSequence()
            .filter { (_, stickyEvent) -> stickyEvent.event.id == eventId }
            .map { (stickyKey, _) -> stickyKey }
            .forEach { stickyKey ->
                deleteByStickyKey(roomId, stickyKey)
            }
    }

    fun get(roomId: RoomId): Flow<Map<String, Flow<StickyRoomEvent?>>> =
        stickyRoomEventCache.readByFirstKey(roomId)

    fun getByStickyKey(roomId: RoomId, stickyKey: String): Flow<StickyRoomEvent?> =
        stickyRoomEventCache.get(MapRepositoryCoroutinesCacheKey(roomId, stickyKey))

    private companion object {
        const val MAX_STICKY_DURATION_MS: Long = 3_600_000
    }

    /**
     * Upserts a sticky event for a given [stickyKey].
     *
     * Semantics:
     * - computes start time as `min(fetchedAtMs, origin_server_ts)`
     * - clamps duration to 1h
     * - ignores/removes already-expired events
     * - for the same key: keeps the entry with the later [StickyRoomEvent.endTimeMs]
     */
    suspend fun upsert(roomId: RoomId, stickyKey: String, event: RoomEvent<*>, fetchedAtMs: Long, nowMs: Long) {
        val startTimeMs = min(fetchedAtMs, event.originTimestamp)
        val durationMs = event.sticky?.durationMs
        val clampedDurationMs = durationMs?.coerceAtMost(MAX_STICKY_DURATION_MS)
        val endTimeMs = clampedDurationMs?.let { startTimeMs + it } ?: 0

        if (endTimeMs != 0L && endTimeMs <= nowMs) {
            deleteByStickyKey(roomId, stickyKey)
            return
        }

        val existing = getByStickyKey(roomId, stickyKey).first()
        if (existing != null && endTimeMs <= existing.endTimeMs) return

        stickyRoomEventCache.set(
            MapRepositoryCoroutinesCacheKey(roomId, stickyKey),
            StickyRoomEvent(
                event = event,
                fetchedAtMs = fetchedAtMs,
                stickyDurationTtlMs = clampedDurationMs,
                endTimeMs = endTimeMs,
            )
        )
    }

    suspend fun deleteExpired(nowMs: Long) {
        val expiredKeys: Set<StickyRoomEventRepositoryKey> = repositoryTm.readTransaction {
            stickyRoomEventRepository.getExpiredKeys(nowMs)
        }
        expiredKeys.forEach { key ->
            deleteByStickyKey(key.roomId, key.stickyKey)
        }
    }

    suspend fun snapshot(roomId: RoomId): List<StickyRoomEvent> =
        get(roomId).first().values.mapNotNull { it.first() }

    suspend fun snapshotByStickyKey(roomId: RoomId): Map<String, StickyRoomEvent> =
        get(roomId).first().mapValues { (_, flow) -> flow.first() }
            .filterValues { it != null }
            .mapValues { (_, value) -> value!! }

    fun getByStickyKeyFiltered(roomId: RoomId, stickyKey: String, nowMs: () -> Long): Flow<StickyRoomEvent?> =
        getByStickyKey(roomId, stickyKey)
            .map { stickyEvent ->
                stickyEvent?.takeIf { it.endTimeMs == 0L || it.endTimeMs > nowMs() }
            }
}
