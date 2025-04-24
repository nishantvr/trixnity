package net.folivo.trixnity.serverserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.discoveryApiRoutes(
    handler: DiscoveryApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig,
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::getWellKnown)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getServerVersion)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getServerKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::queryServerKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::queryKeysByServer)
}