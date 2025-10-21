package net.folivo.trixnity.clientserverapi.client

import net.folivo.trixnity.clientserverapi.model.delayedevents.CancelDelayedEvent
import net.folivo.trixnity.core.model.events.DelayedEventStatus
import net.folivo.trixnity.clientserverapi.model.delayedevents.GetDelayedEvents
import net.folivo.trixnity.clientserverapi.model.delayedevents.RestartDelayedEvent
import net.folivo.trixnity.clientserverapi.model.delayedevents.SendDelayedEvent
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.OpaqueId

@MSC4140
interface DelayedEventsClient {

    /**
     * @see [GetDelayedEvents]
     */
    suspend fun getDelayedEvents(
        status: DelayedEventStatus? = null,
        delayIds: List<OpaqueId>? = null,
        from: String? = null,
    ): Result<GetDelayedEvents.Response>

    /**
     * @see [SendDelayedEvent]
     */
    suspend fun sendDelayedEvent(delayId: OpaqueId): Result<Unit>

    /**
     * @see [CancelDelayedEvent]
     */
    suspend fun cancelDelayedEvent(delayId: OpaqueId): Result<Unit>

    /**
     * @see [RestartDelayedEvent]
     */
    suspend fun restartDelayedEvent(delayId: OpaqueId): Result<Unit>
}

@MSC4140
class DelayedEventsClientImpl(
    private val baseClient: MatrixClientServerApiBaseClient,
) : DelayedEventsClient {

    override suspend fun getDelayedEvents(
        status: DelayedEventStatus?,
        delayIds: List<OpaqueId>?,
        from: String?,
    ): Result<GetDelayedEvents.Response> =
        baseClient.request(GetDelayedEvents(status, delayIds, from))

    override suspend fun sendDelayedEvent(delayId: OpaqueId): Result<Unit> =
        baseClient.request(SendDelayedEvent(delayId), SendDelayedEvent.Request())

    override suspend fun cancelDelayedEvent(delayId: OpaqueId): Result<Unit> =
        baseClient.request(CancelDelayedEvent(delayId), CancelDelayedEvent.Request())

    override suspend fun restartDelayedEvent(delayId: OpaqueId): Result<Unit> =
        baseClient.request(RestartDelayedEvent(delayId), RestartDelayedEvent.Request())
}
