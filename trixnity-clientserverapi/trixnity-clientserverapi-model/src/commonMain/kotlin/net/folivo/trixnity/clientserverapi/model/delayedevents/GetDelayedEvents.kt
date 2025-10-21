package net.folivo.trixnity.clientserverapi.model.delayedevents

import io.ktor.resources.Resource
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.folivo.trixnity.core.HttpMethod
import net.folivo.trixnity.core.HttpMethodType.GET
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.MatrixEndpoint
import net.folivo.trixnity.core.model.OpaqueId
import net.folivo.trixnity.core.model.events.DelayedEventStatus
import net.folivo.trixnity.core.model.events.FinalizedDelayedEvent
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent

/**
 * @see <a href="https://github.com/matrix-org/matrix-spec-proposals/blob/toger5/expiring-events-keep-alive/proposals/4140-delayed-events-futures.md#scheduling-a-delayed-event">matrix spec</a>
 */
@MSC4140
@Serializable
//@Resource("/_matrix/client/v1/delayed_events")
@Resource("/_matrix/client/unstable/org.matrix.msc4140/delayed_events")
@HttpMethod(GET)
data class GetDelayedEvents(
    @SerialName("status") val status: DelayedEventStatus?,
    @SerialName("delay_id") val delayIds: List<OpaqueId>?,
    @SerialName("from") val from: String?,
) : MatrixEndpoint<Unit, GetDelayedEvents.Response> {

    @Serializable
    data class Response(
        @SerialName("scheduled") val scheduled: List<@Contextual ScheduledDelayedEvent<*>>? = null,
        @SerialName("finalised") val finalised: List<FinalizedDelayedEvent<@Contextual ScheduledDelayedEvent<*>>>? = null,
        @SerialName("next_batch") val nextBatch: String? = null,
    )
}
