package net.folivo.trixnity.clientserverapi.client

import net.folivo.trixnity.clientserverapi.model.delayed_events.CancelDelayedEvent
import net.folivo.trixnity.clientserverapi.model.delayed_events.DelayedEventStatus
import net.folivo.trixnity.clientserverapi.model.delayed_events.DelayedEvents
import net.folivo.trixnity.clientserverapi.model.delayed_events.GetDelayedEvents
import net.folivo.trixnity.clientserverapi.model.delayed_events.RestartDelayedEvent
import net.folivo.trixnity.clientserverapi.model.delayed_events.SendDelayedEvent
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.DelayId

@MSC4140
interface DelayedEventsClient {

    /**
     * @see [GetDelayedEvents]
     */
    suspend fun getDelayedEvents(
        status: DelayedEventStatus? = null,
        delayIds: List<DelayId>? = null,
        from: String? = null,
    ): Result<DelayedEvents>

    /**
     * @see [SendDelayedEvent]
     */
    suspend fun sendDelayedEvent(delayId: DelayId): Result<Unit>

    /**
     * @see [CancelDelayedEvent]
     */
    suspend fun cancelDelayedEvent(delayId: DelayId): Result<Unit>

    /**
     * @see [RestartDelayedEvent]
     */
    suspend fun restartDelayedEvent(delayId: DelayId): Result<Unit>
}

@MSC4140
class DelayedEventsClientImpl(
    private val baseClient: MatrixClientServerApiBaseClient,
) : DelayedEventsClient {

    override suspend fun getDelayedEvents(
        status: DelayedEventStatus?,
        delayIds: List<DelayId>?,
        from: String?,
    ): Result<DelayedEvents> =
        baseClient.request(GetDelayedEvents(status, delayIds, from))

    override suspend fun sendDelayedEvent(delayId: DelayId): Result<Unit> =
        baseClient.request(SendDelayedEvent(delayId), SendDelayedEvent.Request())

    override suspend fun cancelDelayedEvent(delayId: DelayId): Result<Unit> =
        baseClient.request(CancelDelayedEvent(delayId), CancelDelayedEvent.Request())

    override suspend fun restartDelayedEvent(delayId: DelayId): Result<Unit> =
        baseClient.request(RestartDelayedEvent(delayId), RestartDelayedEvent.Request())
}
