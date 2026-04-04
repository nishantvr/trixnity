package de.connect2x.trixnity.clientserverapi.server

import de.connect2x.trixnity.api.server.matrixEndpoint
import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.serialization.events.EventContentSerializerMappings
import io.ktor.server.routing.Route
import kotlinx.serialization.json.Json

@OptIn(MSC4140::class)
internal fun Route.delayedEventsApiRoutes(
    handler: DelayedEventsApiHandler,
    json: Json,
    contentMappings: EventContentSerializerMappings,
) {
    matrixEndpoint(json, contentMappings, handler::getDelayedEvents)
    matrixEndpoint(json, contentMappings, handler::sendDelayedEvent)
    matrixEndpoint(json, contentMappings, handler::cancelDelayedEvent)
    matrixEndpoint(json, contentMappings, handler::restartDelayedEvent)
}