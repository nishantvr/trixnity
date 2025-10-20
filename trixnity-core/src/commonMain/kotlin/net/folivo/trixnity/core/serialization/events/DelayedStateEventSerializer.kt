package net.folivo.trixnity.core.serialization.events

import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent.ScheduledDelayedStateEvent
import net.folivo.trixnity.core.model.events.StateEventContent

@MSC4140
class DelayedStateEventSerializer(
    stateEventContentSerializers: Set<EventContentSerializerMapping<StateEventContent>>,
) : BaseEventSerializer<StateEventContent, ScheduledDelayedStateEvent<*>>(
    "ScheduledDelayedStateEvent",
    RoomEventContentToEventSerializerMappings(
        baseMapping = stateEventContentSerializers,
        eventDeserializer = { ScheduledDelayedStateEvent.serializer(it.serializer) },
        unknownEventSerializer = { ScheduledDelayedStateEvent.serializer(UnknownEventContentSerializer(it)) },
        redactedEventSerializer = { ScheduledDelayedStateEvent.serializer(RedactedEventContentSerializer(it)) },
    )
)
