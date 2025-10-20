package net.folivo.trixnity.clientserverapi.model.delayed_events

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.folivo.trixnity.core.ErrorResponse
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.DelayId
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.events.MessageEventContent
import net.folivo.trixnity.core.model.events.RoomEventContent
import net.folivo.trixnity.core.model.events.StateEventContent

@MSC4140
@Serializable
enum class DelayedEventStatus {
    @SerialName("scheduled")
    SCHEDULED,

    @SerialName("finalised")
    FINALIZED,
}

/**
 * Matrix scheduled delayed event. Either a delayed state event or a delayed message event.
 *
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
sealed interface ScheduledDelayedEvent<C : RoomEventContent> {
    val delayId: DelayId
    val roomId: RoomId
    val type: String
    val stateKey: String?
    val delayMs: Long
    val runningSince: Long
    val content: C

    @Serializable
    data class ScheduledDelayedStateEvent<C : StateEventContent>(
        @SerialName("delay_id") override val delayId: DelayId,
        @SerialName("room_id") override val roomId: RoomId,
        @SerialName("type") override val type: String,
        @SerialName("state_key") override val stateKey: String? = null,
        @SerialName("delay") override val delayMs: Long,
        @SerialName("running_since") override val runningSince: Long,
        @SerialName("content") override val content: C,
    ): ScheduledDelayedEvent<C>


    @Serializable
    data class ScheduledDelayedMessageEvent<C : MessageEventContent>(
        @SerialName("delay_id") override val delayId: DelayId,
        @SerialName("room_id") override val roomId: RoomId,
        @SerialName("type") override val type: String,
        @SerialName("state_key") override val stateKey: String? = null,
        @SerialName("delay") override val delayMs: Long,
        @SerialName("running_since") override val runningSince: Long,
        @SerialName("content") override val content: C,
    ): ScheduledDelayedEvent<C>
}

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
data class FinalizedDelayedEvent<E: ScheduledDelayedEvent<*>>(
    @SerialName("delayed_event") val delayedEvent: E,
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
