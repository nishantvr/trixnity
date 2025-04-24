package net.folivo.trixnity.serverserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.federationApiRoutes(
    handler: FederationApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig,
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::sendTransaction)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getEventAuthChain)
    matrixEndpoint(json, contentMappings, rateLimits, handler::backfillRoom)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getMissingEvents)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getState)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getStateIds)
    matrixEndpoint(json, contentMappings, rateLimits, handler::makeJoin)
    matrixEndpoint(json, contentMappings, rateLimits, handler::sendJoin)
    matrixEndpoint(json, contentMappings, rateLimits, handler::makeKnock)
    matrixEndpoint(json, contentMappings, rateLimits, handler::sendKnock)
    matrixEndpoint(json, contentMappings, rateLimits, handler::invite)
    matrixEndpoint(json, contentMappings, rateLimits, handler::makeLeave)
    matrixEndpoint(json, contentMappings, rateLimits, handler::sendLeave)
    matrixEndpoint(json, contentMappings, rateLimits, handler::onBindThirdPid)
    matrixEndpoint(json, contentMappings, rateLimits, handler::exchangeThirdPartyInvite)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPublicRooms)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPublicRoomsWithFilter)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getHierarchy)
    matrixEndpoint(json, contentMappings, rateLimits, handler::queryDirectory)
    matrixEndpoint(json, contentMappings, rateLimits, handler::queryProfile)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getOIDCUserInfo)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getDevices)
    matrixEndpoint(json, contentMappings, rateLimits, handler::claimKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::timestampToEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::downloadMedia)
    matrixEndpoint(json, contentMappings, rateLimits, handler::downloadThumbnail)
}