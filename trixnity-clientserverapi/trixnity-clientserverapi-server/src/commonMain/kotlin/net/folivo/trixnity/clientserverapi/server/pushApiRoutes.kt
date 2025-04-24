package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.pushApiRoutes(
    handler: PushApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPushers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setPushers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getNotifications)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPushRules)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPushRule)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setPushRule)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deletePushRule)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPushRuleActions)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setPushRuleActions)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getPushRuleEnabled)
    matrixEndpoint(json, contentMappings, rateLimits, handler::setPushRuleEnabled)
}