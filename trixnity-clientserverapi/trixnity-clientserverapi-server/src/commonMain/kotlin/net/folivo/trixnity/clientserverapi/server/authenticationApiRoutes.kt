package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.api.server.matrixEndpoint
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

internal fun Route.authenticationApiRoutes(
    handler: AuthenticationApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig
) {
    matrixEndpoint(json, contentMappings, rateLimits, handler::whoAmI)
    matrixEndpoint(json, contentMappings, rateLimits, handler::isRegistrationTokenValid)
    matrixEndpoint(json, contentMappings, rateLimits, handler::isUsernameAvailable)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getEmailRequestTokenForPassword)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getEmailRequestTokenForRegistration)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getMsisdnRequestTokenForPassword)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getMsisdnRequestTokenForRegistration)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::register)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getLoginTypes)
    matrixEndpoint(json, contentMappings, rateLimits, handler::login)
    matrixEndpoint(json, contentMappings, rateLimits, handler::logout)
    matrixEndpoint(json, contentMappings, rateLimits, handler::logoutAll)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::deactivateAccount)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::changePassword)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getThirdPartyIdentifiers)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::addThirdPartyIdentifiers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::bindThirdPartyIdentifiers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::deleteThirdPartyIdentifiers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::unbindThirdPartyIdentifiers)
    matrixEndpoint(json, contentMappings, rateLimits, handler::getOIDCRequestToken)
    matrixEndpoint(json, contentMappings, rateLimits, handler::refresh)
    matrixUIAEndpoint(json, contentMappings, rateLimits, handler::getToken)
}