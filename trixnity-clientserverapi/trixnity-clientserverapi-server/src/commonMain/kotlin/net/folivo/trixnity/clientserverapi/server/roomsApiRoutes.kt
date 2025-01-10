package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.roomsApiRoutes(
    handler: RoomsApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::getEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getStateEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getState)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getMembers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getJoinedMembers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getEvents)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRelations)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRelationsByRelationType)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRelationsByRelationTypeAndEventType)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getThreads)
    matrixEndpoint(json, contentMappings, rateLimits, handler::sendStateEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::sendMessageEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::redactEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::createRoom)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setRoomAlias)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRoomAlias)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRoomAliases)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deleteRoomAlias)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getJoinedRooms)
    matrixEndpoint(json, contentMappings, rateLimits, handler::inviteUser)
    matrixEndpoint(json, contentMappings, rateLimits, handler::kickUser)
    matrixEndpoint(json, contentMappings, rateLimits, handler::banUser)
    matrixEndpoint(json, contentMappings, rateLimits, handler::unbanUser)
    matrixEndpoint(json, contentMappings, rateLimits, handler::joinRoom)
    matrixEndpoint(json, contentMappings, rateLimits, handler::knockRoom)
    matrixEndpoint(json, contentMappings, rateLimits, handler::forgetRoom)
    matrixEndpoint(json, contentMappings, rateLimits, handler::leaveRoom)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setReceipt)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setReadMarkers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setTyping)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getAccountData)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setAccountData)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getDirectoryVisibility)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setDirectoryVisibility)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPublicRooms)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPublicRoomsWithFilter)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getTags)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setTag)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deleteTag)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getEventContext)
    matrixEndpoint(json, contentMappings, rateLimits, handler::reportEvent)
    matrixEndpoint(json, contentMappings, rateLimits, handler::upgradeRoom)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getHierarchy)
    matrixEndpoint(json, contentMappings, rateLimits, handler::timestampToEvent)
}