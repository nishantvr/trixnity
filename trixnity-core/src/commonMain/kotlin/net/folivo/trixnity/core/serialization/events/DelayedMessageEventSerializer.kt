package net.folivo.trixnity.core.serialization.events

import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.events.MessageEventContent
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent.ScheduledDelayedMessageEvent

@MSC4140
class DelayedMessageEventSerializer(
    messageEventContentSerializers: Set<EventContentSerializerMapping<MessageEventContent>>,
) : BaseEventSerializer<MessageEventContent, ScheduledDelayedMessageEvent<*>>(
    "ScheduledDelayedMessageEvent",
    RoomEventContentToEventSerializerMappings(
        baseMapping = messageEventContentSerializers,
        eventDeserializer = { ScheduledDelayedMessageEvent.serializer(it.serializer) },
        unknownEventSerializer = { ScheduledDelayedMessageEvent.serializer(UnknownEventContentSerializer(it)) },
        redactedEventSerializer = { ScheduledDelayedMessageEvent.serializer(RedactedEventContentSerializer(it)) },
    )
)
