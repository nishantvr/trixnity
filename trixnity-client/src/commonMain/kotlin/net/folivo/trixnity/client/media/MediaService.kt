package net.folivo.trixnity.client.media

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonPrimitive
import net.folivo.trixnity.client.store.MediaCacheMapping
import net.folivo.trixnity.client.store.MediaCacheMappingStore
import net.folivo.trixnity.client.store.MediaMetaData
import net.folivo.trixnity.client.store.MediaMetaDataStore
import net.folivo.trixnity.clientserverapi.client.MatrixClientServerApiClient
import net.folivo.trixnity.clientserverapi.client.MediaApiClient
import net.folivo.trixnity.clientserverapi.model.media.FileTransferProgress
import net.folivo.trixnity.clientserverapi.model.media.Media
import net.folivo.trixnity.clientserverapi.model.media.ThumbnailResizingMethod
import net.folivo.trixnity.clientserverapi.model.media.ThumbnailResizingMethod.CROP
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.events.m.room.EncryptedFile
import net.folivo.trixnity.crypto.core.SecureRandom
import net.folivo.trixnity.crypto.core.decryptAes256Ctr
import net.folivo.trixnity.crypto.core.encryptAes256Ctr
import net.folivo.trixnity.crypto.core.sha256
import net.folivo.trixnity.utils.*
import okio.ByteString.Companion.toByteString
import okio.ByteString.Companion.toByteString

private val log = KotlinLogging.logger("net.folivo.trixnity.client.media.MediaService")

interface MediaService {
    suspend fun getMedia(
        uri: String,
        progress: MutableStateFlow<FileTransferProgress?>? = null,
        saveToCache: Boolean = true,
    ): Result<PlatformMedia>

    suspend fun getEncryptedMedia(
        encryptedFile: EncryptedFile,
        progress: MutableStateFlow<FileTransferProgress?>? = null,
        saveToCache: Boolean = true,
    ): Result<PlatformMedia>

    suspend fun getThumbnail(
        uri: String,
        width: Long,
        height: Long,
        method: ThumbnailResizingMethod = CROP,
        progress: MutableStateFlow<FileTransferProgress?>? = null,
        saveToCache: Boolean = true,
    ): Result<PlatformMedia>

    suspend fun prepareUploadMedia(content: ByteArrayFlow, contentType: ContentType?): String

    suspend fun prepareUploadEncryptedMedia(content: ByteArrayFlow): EncryptedFile

    suspend fun uploadMedia(
        cacheUri: String,
        progress: MutableStateFlow<FileTransferProgress?>? = null,
        keepMediaInCache: Boolean = true
    ): Result<String>

    suspend fun deleteMedia(roomId: RoomId)
    suspend fun deleteMedia(uri: String)
}

class MediaServiceImpl(
    private val api: MatrixClientServerApiClient,
    private val mediaStore: MediaStore,
    private val serverDataStore: ServerDataStore,
    private val mediaMetaDataStore: MediaMetaDataStore,
) : MediaService {
    companion object {
        private const val MATRIX_SPEC_1_11 = "v1.11"
        const val UPLOAD_MEDIA_CACHE_URI_PREFIX = "upload://"
        const val UPLOAD_MEDIA_MXC_URI_PREFIX = "mxc://"
    }

    private fun uriToId(
        mxcUri: String,
        width: Long? = null,
        height: Long? = null,
        method: ThumbnailResizingMethod? = null,
    ): String {
        val finalUri = if (width != null && height != null && method != null) {
            "$mxcUri/${width}x$height/${api.json.encodeToJsonElement(method).jsonPrimitive.content}"
        } else mxcUri

        // FIXME use our sha256?
        return finalUri.encodeToByteArray().toByteString().sha256().base64Url().substringBefore("=")
    }

    private suspend fun <T : ByteArrayFlow> Media.saveMedia(
        uri: String,
        transform: ByteArrayFlow.() -> T
    ) {
        val media = content.toByteArrayFlow().transform()
        log.debug { "save media to store: $uri" }
        mediaStore.addMedia(uri, media)
        log.debug { "completed save media to store: $uri" }
    }

    private suspend fun MediaApiClient.downloadDependingOnServerVersion(
        mxcUri: String,
        progress: MutableStateFlow<FileTransferProgress?>? = null,
        downloadHandler: suspend (Media) -> Unit
    ): Result<Unit> =
        if (serverDataStore.getServerData().versions.versions.contains(MATRIX_SPEC_1_11)) {
            download(mxcUri, progress = progress, downloadHandler = downloadHandler)
        } else {
            downloadLegacy(mxcUri, progress = progress, downloadHandler = downloadHandler)
        }

    private suspend fun getMedia(
        uri: String,
        saveToCache: Boolean,
        sha256Hash: String?,
        progress: MutableStateFlow<FileTransferProgress?>?,
    ): Result<PlatformMedia> = kotlin.runCatching {
        when {
            uri.startsWith(UPLOAD_MEDIA_MXC_URI_PREFIX) -> {
                val existingMedia = mediaStore.getMedia(uriToId(uri))
                if (existingMedia == null) {
                    log.debug { "download media: $uri" }
                    if (sha256Hash == null) {
                        api.media.downloadDependingOnServerVersion(uri, progress = progress) {
                            it.saveMedia(uri) { this }
                        }.getOrThrow()
                    } else {
                        api.media.downloadDependingOnServerVersion(uri, progress = progress) {
                            it.saveMedia(uri) {
                                val sha256ByteFlow = sha256()
                                sha256ByteFlow.onCompletion {
                                    val expectedHash = sha256ByteFlow.hash.value
                                    if (expectedHash != sha256Hash) {
                                        mediaStore.deleteMedia(uriToId(uri))
                                        throw MediaValidationException(expectedHash, sha256Hash)
                                    }
                                }
                            }
                        }.getOrThrow()
                    }
                    requireNotNull(mediaStore.getMedia(uri)) { "media should not be null, because it has just been saved" }
                        .transformByteArrayFlow { it.onCompletion { if (!saveToCache) mediaStore.deleteMedia(uri) } }
                } else {
                    log.debug { "found media in store: $uri" }
                    existingMedia
                }
            }

            uri.startsWith(UPLOAD_MEDIA_CACHE_URI_PREFIX) -> mediaStore.getMedia(uriToId(uri))
                ?: mediaMetaDataStore.getMediaCacheMapping(uri)?.mediaId
                    ?.let { getMedia(it, saveToCache, sha256Hash, progress).getOrThrow() }
                ?: throw IllegalArgumentException("cache uri $uri does not exists")

            else -> throw IllegalArgumentException("uri $uri is no valid cache or mxc uri")
        }
    }

    override suspend fun getMedia(
        uri: String,
        progress: MutableStateFlow<FileTransferProgress?>?,
        saveToCache: Boolean
    ): Result<PlatformMedia> =
        getMedia(uri, saveToCache, null, progress)

    override suspend fun getEncryptedMedia(
        encryptedFile: EncryptedFile,
        progress: MutableStateFlow<FileTransferProgress?>?,
        saveToCache: Boolean
    ): Result<PlatformMedia> = kotlin.runCatching {
        val originalHash = encryptedFile.hashes["sha256"]
            ?: throw MediaValidationException(null, null)
        getMedia(encryptedFile.url, saveToCache, originalHash, progress).getOrThrow()
            .transformByteArrayFlow {
                it.decryptAes256Ctr(
                    initialisationVector = encryptedFile.initialisationVector.decodeUnpaddedBase64Bytes(),
                    // url-safe base64 is given
                    key = encryptedFile.key.key.replace("-", "+").replace("_", "/")
                        .decodeUnpaddedBase64Bytes()
                )
            }
    }

    private suspend fun MediaApiClient.downloadThumbnailDependingOnServerVersion(
        mxcUri: String,
        width: Long,
        height: Long,
        method: ThumbnailResizingMethod,
        progress: MutableStateFlow<FileTransferProgress?>? = null,
        downloadHandler: suspend (Media) -> Unit
    ): Result<Unit> =
        if (serverDataStore.getServerData().versions.versions.contains(MATRIX_SPEC_1_11)) {
            downloadThumbnail(mxcUri, width, height, method, progress = progress, downloadHandler = downloadHandler)
        } else {
            downloadThumbnailLegacy(
                mxcUri,
                width,
                height,
                method,
                progress = progress,
                downloadHandler = downloadHandler
            )
        }

    override suspend fun getThumbnail(
        uri: String,
        width: Long,
        height: Long,
        method: ThumbnailResizingMethod,
        progress: MutableStateFlow<FileTransferProgress?>?,
        saveToCache: Boolean
    ): Result<PlatformMedia> = kotlin.runCatching {
        val mediaId = uriToId(uri, width, height, method)
        val existingMedia = mediaStore.getMedia(mediaId)
        if (existingMedia == null) {
            // FIXME test
            mediaMetaDataStore.saveMediaMetaData(
                MediaMetaData(
                    mxcUri = uri,
                    roomId = null,
                    userId = null,
                    eventId = null,
                    thumbnailData = MediaMetaData.ThumbnailData(width, height, method)
                )
            )
            api.media.downloadThumbnailDependingOnServerVersion(uri, width, height, method, progress = progress) {
                it.saveMedia(mediaId) { this }
            }.getOrThrow()
            requireNotNull(mediaStore.getMedia(mediaId)) { "media should not be null, because it has just been saved" }
                .transformByteArrayFlow { it.onCompletion { if (!saveToCache) mediaStore.deleteMedia(mediaId) } }
        } else existingMedia
    }

    override suspend fun prepareUploadMedia(content: ByteArrayFlow, contentType: ContentType?): String {
        return "$UPLOAD_MEDIA_CACHE_URI_PREFIX${SecureRandom.nextString(22)}".also { cacheUri ->
            var fileSize = 0L
            val mediaId = uriToId(cacheUri)
            mediaStore.addMedia(mediaId, content.onEach { fileSize += it.size })
            mediaMetaDataStore.saveMediaCacheMapping(
                mediaId,
                MediaCacheMapping(mediaId, size = fileSize, contentType = contentType.toString())
            )
        }
    }

    override suspend fun prepareUploadEncryptedMedia(content: ByteArrayFlow): EncryptedFile {
        val key = SecureRandom.nextBytes(32)
        val nonce = SecureRandom.nextBytes(8)
        val initialisationVector = nonce + ByteArray(8)
        val encrypted =
            content.encryptAes256Ctr(key = key, initialisationVector = initialisationVector).sha256()
        val cacheUri = prepareUploadMedia(encrypted, ContentType.Application.OctetStream)

        val hash = requireNotNull(encrypted.hash.value) { "hash was null" }

        return EncryptedFile(
            url = cacheUri,
            key = EncryptedFile.JWK(
                // url-safe base64 is required
                key = key.encodeUnpaddedBase64().replace("+", "-").replace("/", "_")
            ),
            initialisationVector = initialisationVector.encodeUnpaddedBase64(),
            hashes = mapOf("sha256" to hash)
        )
    }

    override suspend fun uploadMedia(
        cacheUri: String,
        progress: MutableStateFlow<FileTransferProgress?>?,
        keepMediaInCache: Boolean
    ): Result<String> {
        if (!cacheUri.startsWith(UPLOAD_MEDIA_CACHE_URI_PREFIX)) throw IllegalArgumentException("$cacheUri is no cacheUri")

        val cacheMediaId = uriToId(cacheUri)
        val uploadMediaCache = requireNotNull(mediaCacheMappingStore.getMediaCacheMapping(cacheUri))
        val cachedMxcUri = uploadMediaCache.mxcUri
        if (uploadMediaCache.size > (serverDataStore.getServerData().mediaConfig.maxUploadSize ?: Long.MAX_VALUE))
            throw MediaTooLargeException

        return if (cachedMxcUri == null) {
            val content =
                mediaStore.getMedia(cacheMediaId)
                    ?: throw IllegalArgumentException("content for cacheUri $cacheUri not found")
            api.media.upload(
                Media(
                    content = content.toByteReadChannel(),
                    contentLength = uploadMediaCache.size,
                    contentType = uploadMediaCache.contentType
                        ?.let {
                            try {
                                ContentType.parse(it)
                            } catch (exception: Exception) {
                                null
                            }
                        }
                        ?: ContentType.Application.OctetStream,
                    null
                ),
                progress = progress
            ).map { response ->
                response.contentUri.also { mxcUri ->
                    if (keepMediaInCache) {
                        val mediaId = uriToId(mxcUri)
                        mediaStore.changeMediaId(cacheMediaId, mediaId)
                        mediaMetaDataStore.updateMediaCacheMapping(cacheMediaId) { it?.copy(mediaId = mediaId) }
                    } else {
                        mediaStore.deleteMedia(cacheMediaId)
                        mediaMetaDataStore.deleteMediaCacheMapping(cacheMediaId)
                    }
                }
            }
        } else Result.success(cachedMxcUri)
    }

    // FIXME test
    override suspend fun deleteMedia(roomId: RoomId) {
        mediaMetaDataStore.getMediaMetaData(roomId).map {
            // this is not really efficient, but as long as we have no issues it is just simpler to keep it that way
            val mediaMetaData = mediaMetaDataStore.getMediaMetaData(it.mxcUri)
            val otherUsage = mediaMetaData.any { other -> other != it && other.thumbnailData != null }
            if (otherUsage) emptyList()
            else mediaMetaData
        }.flatten().forEach {
            mediaStore.deleteMedia(
                uriToId(
                    mxcUri = it.mxcUri,
                    width = it.thumbnailData?.width,
                    height = it.thumbnailData?.height,
                    method = it.thumbnailData?.method
                )
            )
            mediaMetaDataStore.deleteMediaMetaData(it)
        }
    }

    // FIXME test
    override suspend fun deleteMedia(uri: String) {
        val mediaMetaData = mediaMetaDataStore.getMediaMetaData(uri)
        val otherUsage = mediaMetaData.any { other -> other.thumbnailData != null }
        if (otherUsage) {
            log.info { "don't delete media as it is still in use in other rooms" }
        } else {
            log.debug { "delete media of uri $uri" }
            mediaMetaData.forEach {
                mediaStore.deleteMedia(
                    uriToId(
                        mxcUri = it.mxcUri,
                        width = it.thumbnailData?.width,
                        height = it.thumbnailData?.height,
                        method = it.thumbnailData?.method
                    )
                )
            }
            mediaMetaDataStore.deleteMediaMetaData(uri)
        }
    }
}