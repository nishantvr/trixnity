package de.connect2x.trixnity.clientserverapi.model.delayed

import de.connect2x.trixnity.core.HttpMethod
import de.connect2x.trixnity.core.HttpMethodType.PUT
import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.MatrixEndpoint
import de.connect2x.trixnity.core.model.RoomId
import io.ktor.resources.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * @see <a href="https://github.com/matrix-org/matrix-spec-proposals/pull/4140">MSC4140</a>
 */
@MSC4140
@Serializable
@Resource("/_matrix/client/unstable/org.matrix.msc4140/rooms/{roomId}/delayed_event/{eventType}/{txnId}")
@HttpMethod(PUT)
data class ScheduleDelayedEvent(
    @SerialName("roomId") val roomId: RoomId,
    @SerialName("eventType") val eventType: String,
    @SerialName("txnId") val txnId: String,
) : MatrixEndpoint<ScheduleDelayedEvent.Request, ScheduleDelayedEvent.Response> {

    @Serializable
    data class Request(
        @SerialName("delay") val delay: Long,
        @SerialName("state_key") val stateKey: String? = null,
        @SerialName("content") val content: JsonObject,
    )

    @Serializable
    data class Response(
        @SerialName("delay_id") val delayId: String,
    )
}