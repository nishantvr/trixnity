package de.connect2x.trixnity.clientserverapi.model.delayed

import de.connect2x.trixnity.core.HttpMethod
import de.connect2x.trixnity.core.HttpMethodType.GET
import de.connect2x.trixnity.core.ErrorResponse
import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.MatrixEndpoint
import de.connect2x.trixnity.core.model.EventId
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
@Resource("/_matrix/client/unstable/org.matrix.msc4140/delayed_events")
@HttpMethod(GET)
data class GetDelayedEvents(
    @SerialName("status") val status: Status? = null,
    @SerialName("delay_id") val delayId: Set<String>? = null,
    @SerialName("from") val from: String? = null,
) : MatrixEndpoint<Unit, GetDelayedEvents.Response> {

    @Serializable
    enum class Status {
        @SerialName("scheduled")
        SCHEDULED,

        @SerialName("finalised")
        FINALISED,
    }

    @Serializable
    data class Response(
        @SerialName("scheduled") val scheduled: List<ScheduledDelayedEvent>? = null,
        @SerialName("finalised") val finalised: List<FinalisedDelayedEvent>? = null,
        @SerialName("next_batch") val nextBatch: String? = null,
    )

    @Serializable
    data class ScheduledDelayedEvent(
        @SerialName("delay_id") val delayId: String,
        @SerialName("room_id") val roomId: RoomId,
        @SerialName("type") val type: String,
        @SerialName("state_key") val stateKey: String? = null,
        @SerialName("delay") val delay: Long,
        @SerialName("running_since") val runningSince: Long,
        @SerialName("content") val content: JsonObject,
    )

    @Serializable
    data class FinalisedDelayedEvent(
        @SerialName("delayed_event") val delayedEvent: ScheduledDelayedEvent,
        @SerialName("outcome") val outcome: Outcome,
        @SerialName("reason") val reason: Reason,
        @Serializable(with = ErrorResponse.Serializer::class)
        @SerialName("error") val error: ErrorResponse? = null,
        @SerialName("event_id") val eventId: EventId? = null,
        @SerialName("origin_server_ts") val originServerTs: Long,
    )

    @Serializable
    enum class Outcome {
        @SerialName("send")
        SEND,

        @SerialName("cancel")
        CANCEL,
    }

    @Serializable
    enum class Reason {
        @SerialName("error")
        ERROR,

        @SerialName("action")
        ACTION,

        @SerialName("delay")
        DELAY,
    }
}