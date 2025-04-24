package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.keysApiRoutes(
    handler: KeysApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::setKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::claimKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getKeyChanges)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::setCrossSigningKeys)
    matrixEndpoint(json, contentMappings, rateLimits, handler::addSignatures)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRoomsKeyBackup)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRoomKeyBackup)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRoomKeyBackupData)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setRoomsKeyBackup)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setRoomKeyBackup)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setRoomKeyBackupData)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deleteRoomsKeyBackup)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deleteRoomKeyBackup)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deleteRoomKeyBackupData)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRoomKeyBackupVersion)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getRoomKeyBackupVersionByVersion)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setRoomKeyBackupVersion)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setRoomKeyBackupVersionByVersion)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deleteRoomKeyBackupVersion)
}