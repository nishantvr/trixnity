package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.usersApiRoutes(
    handler: UsersApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::getDisplayName)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setDisplayName)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getAvatarUrl)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setAvatarUrl)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getProfile)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPresence)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setPresence)
    matrixEndpoint(json, contentMappings, rateLimits, handler::sendToDevice)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getFilter)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setFilter)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getAccountData)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setAccountData)
    matrixEndpoint(json, contentMappings, rateLimits, handler::searchUsers)
}