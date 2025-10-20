package net.folivo.trixnity.core.serialization.events

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.jsonObject
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent.ScheduledDelayedMessageEvent
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent.ScheduledDelayedStateEvent
import net.folivo.trixnity.core.serialization.canonicalJson

@OptIn(MSC4140::class)
class DelayedEventSerializer(
    private val messageEventSerializer: KSerializer<ScheduledDelayedMessageEvent<*>>,
    private val stateEventSerializer: KSerializer<ScheduledDelayedStateEvent<*>>,
) : KSerializer<ScheduledDelayedEvent<*>> {
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("DelayedEventSerializer")

    override fun deserialize(decoder: Decoder): ScheduledDelayedEvent<*> {
        require(decoder is JsonDecoder)
        val jsonObj = decoder.decodeJsonElement().jsonObject
        val hasStateKey = "state_key" in jsonObj
        val serializer = if (hasStateKey) stateEventSerializer else messageEventSerializer
        return decoder.json.decodeFromJsonElement(serializer, jsonObj)
    }

    override fun serialize(encoder: Encoder, value: ScheduledDelayedEvent<*>) {
        require(encoder is JsonEncoder)
        val jsonElement = when (value) {
            is ScheduledDelayedMessageEvent -> encoder.json.encodeToJsonElement(messageEventSerializer, value)
            is ScheduledDelayedStateEvent -> encoder.json.encodeToJsonElement(stateEventSerializer, value)
        }
        encoder.encodeJsonElement(canonicalJson(jsonElement))
    }
}
