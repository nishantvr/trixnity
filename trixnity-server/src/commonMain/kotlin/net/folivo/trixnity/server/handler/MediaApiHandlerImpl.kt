package net.folivo.trixnity.server.handler

import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.media.*
import net.folivo.trixnity.clientserverapi.server.MediaApiHandler
import net.folivo.trixnity.server.MatrixServerConfiguration
import net.folivo.trixnity.server.findMatrixServerConfiguration

class MediaApiHandlerImpl(
    private val configs: List<MatrixServerConfiguration>,
) : MediaApiHandler {
    override suspend fun getMediaConfigLegacy(context: MatrixEndpointContext<GetMediaConfigLegacy, Unit, GetMediaConfigLegacy.Response>): GetMediaConfigLegacy.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getMediaConfig(context: MatrixEndpointContext<GetMediaConfig, Unit, GetMediaConfig.Response>): GetMediaConfig.Response {
        val maxUploadSize = context.findMatrixServerConfiguration(configs).maxUploadSize
        return GetMediaConfig.Response(maxUploadSize = maxUploadSize)
    }

    override suspend fun createMedia(context: MatrixEndpointContext<CreateMedia, Unit, CreateMedia.Response>): CreateMedia.Response {
        TODO("Not yet implemented")
    }

    override suspend fun uploadMedia(context: MatrixEndpointContext<UploadMedia, Media, UploadMedia.Response>): UploadMedia.Response {
        TODO("needed - 1")
    }

    override suspend fun uploadMediaByContentUri(context: MatrixEndpointContext<UploadMediaByContentUri, Media, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun downloadMediaLegacy(context: MatrixEndpointContext<DownloadMediaLegacy, Unit, Media>): Media {
        TODO("Not yet implemented")
    }

    override suspend fun downloadMedia(context: MatrixEndpointContext<DownloadMedia, Unit, Media>): Media {
        TODO("needed - 1")
    }

    override suspend fun downloadThumbnailLegacy(context: MatrixEndpointContext<DownloadThumbnailLegacy, Unit, Media>): Media {
        TODO("Not yet implemented")
    }

    override suspend fun downloadThumbnail(context: MatrixEndpointContext<DownloadThumbnail, Unit, Media>): Media {
        TODO("needed - 1")
    }

    override suspend fun getUrlPreviewLegacy(context: MatrixEndpointContext<GetUrlPreviewLegacy, Unit, GetUrlPreviewLegacy.Response>): GetUrlPreviewLegacy.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getUrlPreview(context: MatrixEndpointContext<GetUrlPreview, Unit, GetUrlPreview.Response>): GetUrlPreview.Response {
        TODO("Not yet implemented")
    }

}