package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.server.MatrixRateLimitConfig
import net.folivo.trixnity.core.serialization.createMatrixEventJson
import net.folivo.trixnity.core.serialization.events.DefaultEventContentSerializerMappings
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

fun Route.matrixClientServerApiServerRoutes(
    appserviceApiHandler: AppserviceApiHandler,
    authenticationApiHandler: AuthenticationApiHandler,
    devicesApiHandler: DevicesApiHandler,
    discoveryApiHandler: DiscoveryApiHandler,
    keysApiHandler: KeysApiHandler,
    mediaApiHandler: MediaApiHandler,
    pushApiHandler: PushApiHandler,
    roomsApiHandler: RoomsApiHandler,
    serverApiHandler: ServerApiHandler,
    syncApiHandler: SyncApiHandler,
    usersApiHandler: UsersApiHandler,
    eventContentSerializerMappings: EventContentSerializerMappings = DefaultEventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig = DefaultClientServerApiRateLimitConfig,
    json: Json = createMatrixEventJson(eventContentSerializerMappings),
) {
    appserviceApiRoutes(appserviceApiHandler, json, eventContentSerializerMappings, rateLimits)
    authenticationApiRoutes(authenticationApiHandler, json, eventContentSerializerMappings, rateLimits)
    devicesApiRoutes(devicesApiHandler, json, eventContentSerializerMappings, rateLimits)
    discoveryApiRoutes(discoveryApiHandler, json, eventContentSerializerMappings, rateLimits)
    keysApiRoutes(keysApiHandler, json, eventContentSerializerMappings, rateLimits)
    mediaApiRoutes(mediaApiHandler, json, eventContentSerializerMappings, rateLimits)
    pushApiRoutes(pushApiHandler, json, eventContentSerializerMappings, rateLimits)
    roomsApiRoutes(roomsApiHandler, json, eventContentSerializerMappings, rateLimits)
    serverApiRoutes(serverApiHandler, json, eventContentSerializerMappings, rateLimits)
    syncApiRoutes(syncApiHandler, json, eventContentSerializerMappings, rateLimits)
    usersApiRoutes(usersApiHandler, json, eventContentSerializerMappings, rateLimits)
}