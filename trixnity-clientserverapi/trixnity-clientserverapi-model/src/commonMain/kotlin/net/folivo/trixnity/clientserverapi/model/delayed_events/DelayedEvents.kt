package net.folivo.trixnity.clientserverapi.model.delayed_events

import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.folivo.trixnity.core.ErrorResponse
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.DelayId
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.events.EventContent

@MSC4140
@Serializable
enum class DelayedEventStatus {
    @SerialName("scheduled")
    SCHEDULED,

    @SerialName("finalised")
    FINALIZED,
}

/**
 * @see <a href="https://github.com/matrix-org/matrix-spec-proposals/pull/4140">MSC4140</a>
 * @param delayId Required. The ID of the delayed event.
 * @param roomId Required. The room ID of the delayed event.
 * @param type Required. The event type of the delayed event.
 * @param stateKey Optional. The state key of the delayed event if it is a state event.
 * @param delayMs Required. The delay in milliseconds before the event is to be sent.
 * @param runningSince Required. The timestamp (as Unix time in milliseconds) when the delayed event was scheduled or last restarted.
 * @param content Required. The content of the delayed event. This is the body of the original PUT request, not a preview of the full event after sending.
 */
@MSC4140
@Serializable
data class ScheduledDelayedEvent(
    @SerialName("delay_id") val delayId: DelayId,
    @SerialName("room_id") val roomId: RoomId,
    @SerialName("type") val type: String,
    @SerialName("state_key") val stateKey: String? = null,
    @SerialName("delay") val delayMs: Long,
    @SerialName("running_since") val runningSince: Long,
    @SerialName("content") val content: @Contextual EventContent,
)

/**
 * @see <a href="https://github.com/matrix-org/matrix-spec-proposals/pull/4140">MSC4140</a>
 * @param delayedEvent Required. Describes the original delayed event in the same format as the items in the scheduled array.
 * @param outcome Whether the delayed event was sent, or was cancelled by an error or the management endpoint with an action of "cancel".
 * @param reason What caused the delayed event to become finalised. "error" means the delayed event failed to be sent due to an error; "action" means it was sent or cancelled by the management endpoint; and "delay" means it was sent automatically on its scheduled delivery time.
 * @param error Optional. A Matrix error (as defined by Standard error response) to explain why this event failed to be sent.
 * @param eventId Optional. The event_id this event got in case it was sent.
 * @param originServerTs Required. The timestamp of when the event was finalised.
 */
@MSC4140
@Serializable
data class FinalizedDelayedEvent(
    @SerialName("delayed_event") val delayedEvent: ScheduledDelayedEvent,
    @SerialName("outcome") val outcome: Outcome,
    @SerialName("reason") val reason: Reason,
    @SerialName("error") val error: ErrorResponse? = null,
    @SerialName("event_id") val eventId: EventId? = null,
    @SerialName("origin_server_ts") val originServerTs: Long,
) {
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

@MSC4140
@Serializable
data class DelayedEvents(
    @SerialName("scheduled") val scheduled: List<ScheduledDelayedEvent>,
    @SerialName("finalised") val finalised: List<FinalizedDelayedEvent>,
    @SerialName("next_batch") val nextBatch: String? = null,
)
