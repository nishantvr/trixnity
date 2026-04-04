package de.connect2x.trixnity.clientserverapi.server

import de.connect2x.trixnity.api.server.MatrixEndpointContext
import de.connect2x.trixnity.clientserverapi.model.delayed.CancelDelayedEvent
import de.connect2x.trixnity.clientserverapi.model.delayed.GetDelayedEvents
import de.connect2x.trixnity.clientserverapi.model.delayed.RestartDelayedEvent
import de.connect2x.trixnity.clientserverapi.model.delayed.SendDelayedEvent
import de.connect2x.trixnity.core.MSC4140

@MSC4140
interface DelayedEventsApiHandler {
    /**
     * @see [GetDelayedEvents]
     */
    suspend fun getDelayedEvents(context: MatrixEndpointContext<GetDelayedEvents, Unit, GetDelayedEvents.Response>): GetDelayedEvents.Response

    /**
     * @see [SendDelayedEvent]
     */
    suspend fun sendDelayedEvent(context: MatrixEndpointContext<SendDelayedEvent, Unit, Unit>)

    /**
     * @see [CancelDelayedEvent]
     */
    suspend fun cancelDelayedEvent(context: MatrixEndpointContext<CancelDelayedEvent, Unit, Unit>)

    /**
     * @see [RestartDelayedEvent]
     */
    suspend fun restartDelayedEvent(context: MatrixEndpointContext<RestartDelayedEvent, Unit, Unit>)
}