package de.connect2x.trixnity.clientserverapi.client

import de.connect2x.trixnity.clientserverapi.model.delayed.CancelDelayedEvent
import de.connect2x.trixnity.clientserverapi.model.delayed.GetDelayedEvents
import de.connect2x.trixnity.clientserverapi.model.delayed.RestartDelayedEvent
import de.connect2x.trixnity.clientserverapi.model.delayed.SendDelayedEvent
import de.connect2x.trixnity.core.MSC4140

@MSC4140
interface DelayedEventsApiClient {
    suspend fun getDelayedEvents(
        status: GetDelayedEvents.Status? = null,
        delayIds: Set<String>? = null,
        from: String? = null,
    ): Result<GetDelayedEvents.Response>

    suspend fun sendDelayedEvent(delayId: String): Result<Unit>

    suspend fun cancelDelayedEvent(delayId: String): Result<Unit>

    suspend fun restartDelayedEvent(delayId: String): Result<Unit>
}

@MSC4140
class DelayedEventsApiClientImpl(
    private val baseClient: MatrixClientServerApiBaseClient,
) : DelayedEventsApiClient {
    override suspend fun getDelayedEvents(
        status: GetDelayedEvents.Status?,
        delayIds: Set<String>?,
        from: String?,
    ): Result<GetDelayedEvents.Response> =
        baseClient.request(GetDelayedEvents(status, delayIds, from))

    override suspend fun sendDelayedEvent(delayId: String): Result<Unit> =
        baseClient.request(SendDelayedEvent(delayId))

    override suspend fun cancelDelayedEvent(delayId: String): Result<Unit> =
        baseClient.request(CancelDelayedEvent(delayId))

    override suspend fun restartDelayedEvent(delayId: String): Result<Unit> =
        baseClient.request(RestartDelayedEvent(delayId))
}