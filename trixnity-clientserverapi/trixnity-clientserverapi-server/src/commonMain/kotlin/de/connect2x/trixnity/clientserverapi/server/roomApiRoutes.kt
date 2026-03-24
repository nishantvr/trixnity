package de.connect2x.trixnity.clientserverapi.server

import io.ktor.http.Parameters
import io.ktor.server.routing.*
import de.connect2x.trixnity.core.MSC4354
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import de.connect2x.trixnity.api.server.matrixEndpoint
import de.connect2x.trixnity.api.server.MatrixEndpointContext
import de.connect2x.trixnity.clientserverapi.model.room.SendEventResponse
import de.connect2x.trixnity.clientserverapi.model.room.SendMessageEvent
import de.connect2x.trixnity.clientserverapi.model.room.SendStateEvent
import de.connect2x.trixnity.core.serialization.events.EventContentSerializerMappings
import de.connect2x.trixnity.core.model.events.MessageEventContent
import de.connect2x.trixnity.core.model.events.StateEventContent

internal fun Route.roomApiRoutes(
    handler: RoomApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings
) {
    matrixEndpoint(json, contentMappings, handler::getEvent)
    matrixEndpoint(json, contentMappings, handler::getStateEvent)
    matrixEndpoint(json, contentMappings, handler::getState)
    matrixEndpoint(json, contentMappings, handler::getMembers)
    matrixEndpoint(json, contentMappings, handler::getJoinedMembers)
    matrixEndpoint(json, contentMappings, handler::getEvents)
    matrixEndpoint(json, contentMappings, handler::getRelations)
    matrixEndpoint(json, contentMappings, handler::getRelationsByRelationType)
    matrixEndpoint(json, contentMappings, handler::getRelationsByRelationTypeAndEventType)
    matrixEndpoint(json, contentMappings, handler::getThreads)

    matrixEndpoint<SendStateEvent, StateEventContent, SendEventResponse>(json, contentMappings) {
        handler.sendStateEvent(
            MatrixEndpointContext(
                endpoint = endpoint.normalizeStickyDurationAlias(call.request.queryParameters),
                requestBody = requestBody,
                call = call,
            )
        )
    }
    matrixEndpoint<SendMessageEvent, MessageEventContent, SendEventResponse>(json, contentMappings) {
        handler.sendMessageEvent(
            MatrixEndpointContext(
                endpoint = endpoint.normalizeStickyDurationAlias(call.request.queryParameters),
                requestBody = requestBody,
                call = call,
            )
        )
    }

    matrixEndpoint(json, contentMappings, handler::redactEvent)
    matrixEndpoint(json, contentMappings, handler::createRoom)
    matrixEndpoint(json, contentMappings, handler::setRoomAlias)
    matrixEndpoint(json, contentMappings, handler::getRoomAlias)
    matrixEndpoint(json, contentMappings, handler::getRoomAliases)
    matrixEndpoint(json, contentMappings, handler::deleteRoomAlias)
    matrixEndpoint(json, contentMappings, handler::getJoinedRooms)
    matrixEndpoint(json, contentMappings, handler::inviteUser)
    matrixEndpoint(json, contentMappings, handler::kickUser)
    matrixEndpoint(json, contentMappings, handler::banUser)
    matrixEndpoint(json, contentMappings, handler::unbanUser)
    matrixEndpoint(json, contentMappings, handler::joinRoom)
    matrixEndpoint(json, contentMappings, handler::knockRoom)
    matrixEndpoint(json, contentMappings, handler::forgetRoom)
    matrixEndpoint(json, contentMappings, handler::leaveRoom)
    matrixEndpoint(json, contentMappings, handler::setReceipt)
    matrixEndpoint(json, contentMappings, handler::setReadMarkers)
    matrixEndpoint(json, contentMappings, handler::setTyping)
    matrixEndpoint(json, contentMappings, handler::getAccountData)
    matrixEndpoint(json, contentMappings, handler::setAccountData)
    matrixEndpoint(json, contentMappings, handler::getDirectoryVisibility)
    matrixEndpoint(json, contentMappings, handler::setDirectoryVisibility)
    matrixEndpoint(json, contentMappings, handler::getPublicRooms)
    matrixEndpoint(json, contentMappings, handler::getPublicRoomsWithFilter)
    matrixEndpoint(json, contentMappings, handler::getTags)
    matrixEndpoint(json, contentMappings, handler::setTag)
    matrixEndpoint(json, contentMappings, handler::deleteTag)
    matrixEndpoint(json, contentMappings, handler::getEventContext)
    matrixEndpoint(json, contentMappings, handler::reportRoom)
    matrixEndpoint(json, contentMappings, handler::reportEvent)
    matrixEndpoint(json, contentMappings, handler::upgradeRoom)
    matrixEndpoint(json, contentMappings, handler::getHierarchy)
    matrixEndpoint(json, contentMappings, handler::timestampToEvent)
    matrixEndpoint(json, contentMappings, handler::getSummary)
}

private const val MSC4354_STICKY_DURATION_MS_UNSTABLE = "org.matrix.msc4354.sticky_duration_ms"

@OptIn(MSC4354::class)
private fun SendStateEvent.normalizeStickyDurationAlias(queryParameters: Parameters): SendStateEvent {
    if (stickyDurationMs != null) return this
    val raw = queryParameters[MSC4354_STICKY_DURATION_MS_UNSTABLE] ?: return this
    val parsed = raw.toLongOrNull()
        ?: throw SerializationException("invalid $MSC4354_STICKY_DURATION_MS_UNSTABLE: '$raw'")
    return copy(stickyDurationMs = parsed)
}

@OptIn(MSC4354::class)
private fun SendMessageEvent.normalizeStickyDurationAlias(queryParameters: Parameters): SendMessageEvent {
    if (stickyDurationMs != null) return this
    val raw = queryParameters[MSC4354_STICKY_DURATION_MS_UNSTABLE] ?: return this
    val parsed = raw.toLongOrNull()
        ?: throw SerializationException("invalid $MSC4354_STICKY_DURATION_MS_UNSTABLE: '$raw'")
    return copy(stickyDurationMs = parsed)
}
