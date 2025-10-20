package net.folivo.trixnity.clientserverapi.model.rooms

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.DelayId

@MSC4140
@Serializable
data class SendDelayedEventResponse(
    @SerialName("delay_id") val delayId: DelayId,
)
