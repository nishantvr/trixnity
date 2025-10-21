package net.folivo.trixnity.clientserverapi.model.delayedevents

import io.ktor.resources.Resource
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.folivo.trixnity.core.HttpMethod
import net.folivo.trixnity.core.HttpMethodType.POST
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.MatrixEndpoint
import net.folivo.trixnity.core.model.OpaqueId

/**
 * @see <a href="https://github.com/matrix-org/matrix-spec-proposals/blob/toger5/expiring-events-keep-alive/proposals/4140-delayed-events-futures.md#scheduling-a-delayed-event">matrix spec</a>
 */
@MSC4140
@Serializable
//@Resource("/_matrix/client/v1/delayed_events/{delayId}")
@Resource("/_matrix/client/unstable/org.matrix.msc4140/delayed_events/{delayId}")
@HttpMethod(POST)
data class RestartDelayedEvent(
    @SerialName("delayId") val delayId: OpaqueId,
) : MatrixEndpoint<RestartDelayedEvent.Request, Unit> {
    @Serializable
    data class Request(
        @SerialName("action") val action: String = "restart",
    )
}
