package net.folivo.trixnity.client.store

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import net.folivo.trixnity.client.MatrixClientConfiguration
import net.folivo.trixnity.client.store.cache.MinimalRepositoryObservableCache
import net.folivo.trixnity.client.store.cache.ObservableCacheStatisticCollector
import net.folivo.trixnity.client.store.repository.MediaCacheMappingRepository
import net.folivo.trixnity.client.store.repository.MediaMetaDataRepository
import net.folivo.trixnity.client.store.repository.RepositoryTransactionManager
import net.folivo.trixnity.core.model.RoomId

class MediaMetaDataStore(
    mediaCacheMappingRepository: MediaCacheMappingRepository,
    private val mediaMetaDataRepository: MediaMetaDataRepository,
    private val tm: RepositoryTransactionManager,
    config: MatrixClientConfiguration,
    statisticCollector: ObservableCacheStatisticCollector,
    storeScope: CoroutineScope,
    clock: Clock,
) : Store {
    override suspend fun clearCache() = deleteAll()
    override suspend fun deleteAll() {
        uploadMediaCache.deleteAll()
        tm.writeTransaction { mediaMetaDataRepository.deleteAll() }
    }

    private val uploadMediaCache = MinimalRepositoryObservableCache(
        mediaCacheMappingRepository,
        tm,
        storeScope,
        clock,
        config.cacheExpireDurations.mediaCacheMapping
    ).also(statisticCollector::addCache)

    suspend fun getMediaCacheMapping(cacheUri: String): MediaCacheMapping? =
        uploadMediaCache.get(cacheUri).first()

    suspend fun updateMediaCacheMapping(
        cacheUri: String,
        updater: suspend (oldMediaCacheMapping: MediaCacheMapping?) -> MediaCacheMapping?
    ) = uploadMediaCache.update(cacheUri, updater = updater)

    suspend fun saveMediaCacheMapping(
        cacheUri: String,
        mediaCacheMapping: MediaCacheMapping
    ) = uploadMediaCache.set(cacheUri, mediaCacheMapping)

    suspend fun deleteMediaCacheMapping(cacheUri: String) = uploadMediaCache.set(cacheUri, null)
    suspend fun deleteMediaCacheMapping(cacheUri: String) = uploadMediaCache.write(cacheUri, null)

    suspend fun saveMediaMetaData(mediaMetaData: MediaMetaData) = tm.writeTransaction {
        mediaMetaDataRepository.saveAll(listOf(mediaMetaData))
    }

    suspend fun saveAllMediaMetaData(mediaMetaData: List<MediaMetaData>) = tm.writeTransaction {
        mediaMetaDataRepository.saveAll(mediaMetaData)
    }

    suspend fun deleteAllMediaMetaData(mediaMetaData: List<MediaMetaData>) = tm.writeTransaction {
        mediaMetaDataRepository.deleteAll(mediaMetaData)
    }

    suspend fun getMediaMetaData(uri: String) = tm.readTransaction { mediaMetaDataRepository.getByMxcUri(uri) }
    suspend fun getMediaMetaData(roomId: RoomId) = tm.readTransaction { mediaMetaDataRepository.getByRoomId(roomId) }
    suspend fun deleteMediaMetaData(mediaMetaData: MediaMetaData) =
        tm.readTransaction { mediaMetaDataRepository.delete(mediaMetaData) }

    suspend fun deleteMediaMetaData(uri: String) = tm.readTransaction { mediaMetaDataRepository.deleteByMxcUri(uri) }
}