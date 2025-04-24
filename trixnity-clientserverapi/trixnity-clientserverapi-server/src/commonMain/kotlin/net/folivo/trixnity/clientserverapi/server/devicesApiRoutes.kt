package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.devicesApiRoutes(
    handler: DevicesApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig,
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::getDevices)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getDevice)
    matrixEndpoint(json, contentMappings, rateLimits, handler::updateDevice)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::deleteDevices)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::deleteDevice)
}