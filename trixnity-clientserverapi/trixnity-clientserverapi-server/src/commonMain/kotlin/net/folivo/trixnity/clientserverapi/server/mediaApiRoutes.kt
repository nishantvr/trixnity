package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.mediaApiRoutes(
    handler: MediaApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::getMediaConfigLegacy)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getMediaConfig)
    matrixEndpoint(json, contentMappings, rateLimits, handler::createMedia)
    matrixEndpoint(json, contentMappings, rateLimits, handler::uploadMedia)
    matrixEndpoint(json, contentMappings, rateLimits, handler::uploadMediaByContentUri)
    matrixEndpoint(json, contentMappings, rateLimits, handler::downloadMediaLegacy)
    matrixEndpoint(json, contentMappings, rateLimits, handler::downloadMedia)
    matrixEndpoint(json, contentMappings, rateLimits, handler::downloadMediaWithFileName)
    matrixEndpoint(json, contentMappings, rateLimits, handler::downloadThumbnailLegacy)
    matrixEndpoint(json, contentMappings, rateLimits, handler::downloadThumbnail)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getUrlPreviewLegacy)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getUrlPreview)
}