package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.serverApiRoutes(
    handler: ServerApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::getVersions)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getCapabilities)
    matrixEndpoint(json, contentMappings, rateLimits, handler::search)
    matrixEndpoint(json, contentMappings, rateLimits, handler::whoIs)
}