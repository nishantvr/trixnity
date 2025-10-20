package net.folivo.trixnity.clientserverapi.model.delayed_events

import io.ktor.resources.Resource
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.folivo.trixnity.core.HttpMethod
import net.folivo.trixnity.core.HttpMethodType.GET
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.MatrixEndpoint
import net.folivo.trixnity.core.model.DelayId
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings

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
    @SerialName("delay_id") val delayIds: List<DelayId>?,
    @SerialName("from") val from: String?,
) : MatrixEndpoint<Unit, DelayedEvents> {
    override fun responseSerializerBuilder(
        mappings: EventContentSerializerMappings,
        json: Json,
        value: DelayedEvents?
    ): KSerializer<DelayedEvents> {
        return requireNotNull(json.serializersModule.getContextual(DelayedEvents::class))
    }
}
