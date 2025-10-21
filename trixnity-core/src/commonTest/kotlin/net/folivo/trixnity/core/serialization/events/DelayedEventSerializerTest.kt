package net.folivo.trixnity.core.serialization.events

import io.kotest.matchers.shouldBe
import net.folivo.trixnity.core.ErrorResponse
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.OpaqueId
import net.folivo.trixnity.core.model.RoomAliasId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.events.FinalizedDelayedEvent
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent.ScheduledDelayedMessageEvent
import net.folivo.trixnity.core.model.events.ScheduledDelayedEvent.ScheduledDelayedStateEvent
import net.folivo.trixnity.core.model.events.m.room.CanonicalAliasEventContent
import net.folivo.trixnity.core.model.events.m.room.RoomMessageEventContent
import net.folivo.trixnity.core.serialization.createMatrixEventJson
import net.folivo.trixnity.core.serialization.trimToFlatJson
import net.folivo.trixnity.test.utils.TrixnityBaseTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(MSC4140::class)
class DelayedEventSerializerTest : TrixnityBaseTest() {

    private val json = createMatrixEventJson()

    val scheduledDelayedStateEvent = ScheduledDelayedStateEvent(
        content = CanonicalAliasEventContent(RoomAliasId("somewhere", "example.org")),
        delayId = OpaqueId("delay123"),
        roomId = RoomId("!jEsUZKDJdhlrceRyVU:example.org"),
        stateKey = "",
        delayMs = 1000,
        runningSince = 123456789,
    )

    val serializedScheduledDelayedStateEvent = """{
          "content": {
            "alias":"#somewhere:example.org"
          },
          "delay": 1000,
          "delay_id": "delay123",
          "room_id": "!jEsUZKDJdhlrceRyVU:example.org",
          "running_since": 123456789,
          "state_key": "",
          "type": "m.room.canonical_alias"
        }""".trimToFlatJson()

    @Test
    fun shouldSerializeScheduledDelayedStateEvent() {
        val result = json.encodeToString(
            DelayedStateEventSerializer(
                DefaultEventContentSerializerMappings.state
            ), scheduledDelayedStateEvent
        )
        result shouldBe serializedScheduledDelayedStateEvent
    }

    @Test
    fun shouldDeserializeDelayedStateEvent() {
        val result = json.decodeFromString(
            DelayedStateEventSerializer(
                DefaultEventContentSerializerMappings.state
            ), serializedScheduledDelayedStateEvent
        )
        assertEquals(scheduledDelayedStateEvent, result)
    }

    val scheduledDelayedMessageEvent = ScheduledDelayedMessageEvent(
        content = RoomMessageEventContent.TextBased.Text("Hello world!"),
        delayId = OpaqueId("delay456"),
        roomId = RoomId("!anotherRoom:example.org"),
        delayMs = 2000,
        runningSince = 987654321,
    )

    val serializedScheduledDelayedMessageEvent = """{
          "content": {
            "body": "Hello world!",
            "msgtype": "m.text"
          },
          "delay": 2000,
          "delay_id": "delay456",
          "room_id": "!anotherRoom:example.org",
          "running_since": 987654321,
          "type": "m.room.message"
        }""".trimToFlatJson()

    @Test
    fun shouldSerializeScheduledDelayedMessageEvent() {
        val result = json.encodeToString(
            DelayedMessageEventSerializer(
                DefaultEventContentSerializerMappings.message
            ), scheduledDelayedMessageEvent
        )
        result shouldBe serializedScheduledDelayedMessageEvent
    }

    @Test
    fun shouldDeserializeScheduledDelayedMessageEvent() {
        val result = json.decodeFromString(
            DelayedMessageEventSerializer(
                DefaultEventContentSerializerMappings.message
            ), serializedScheduledDelayedMessageEvent
        )
        assertEquals(scheduledDelayedMessageEvent, result)
    }

    private val finalizedDelayedEvent: FinalizedDelayedEvent<ScheduledDelayedStateEvent<*>>
            = FinalizedDelayedEvent(
        delayedEvent = scheduledDelayedStateEvent,
        outcome = FinalizedDelayedEvent.Outcome.CANCEL,
        reason = FinalizedDelayedEvent.Reason.ACTION,
        originServerTs = 987654321,
    )
    private val serializedFinalizedDelayedEvent = """{
      "delayed_event": $serializedScheduledDelayedStateEvent,
      "outcome": "cancel",
      "reason": "action",
      "origin_server_ts": 987654321
    }""".trimToFlatJson()

    @Test
    fun shouldSerializeFinalizedDelayedEvent() {
        val result = json.encodeToString(
            FinalizedDelayedEvent.serializer(
                DelayedStateEventSerializer(
                    DefaultEventContentSerializerMappings.state
                )
            ), finalizedDelayedEvent
        )
        result shouldBe serializedFinalizedDelayedEvent
    }

    @Test
    fun shouldDeserializeFinalizedDelayedEvent() {
        val result = json.decodeFromString(
            FinalizedDelayedEvent.serializer(
                DelayedStateEventSerializer(
                    DefaultEventContentSerializerMappings.state
                )
            ), serializedFinalizedDelayedEvent
        )
        assertEquals(finalizedDelayedEvent, result)
    }

    private val finalizedDelayedEventWithAllProperties: FinalizedDelayedEvent<ScheduledDelayedMessageEvent<*>>
            = FinalizedDelayedEvent(
        delayedEvent = scheduledDelayedMessageEvent,
        outcome = FinalizedDelayedEvent.Outcome.SEND,
        reason = FinalizedDelayedEvent.Reason.DELAY,
        error = ErrorResponse.Unknown("something went wrong"),
        eventId = EventId("$143273582443PhrSn:example.org"),
        originServerTs = 987654321,
    )
    private val serializedFinalizedDelayedEventWithAllProperties = """{
      "delayed_event": $serializedScheduledDelayedMessageEvent,
      "outcome": "send",
      "reason": "delay",
      "error": {
        "errcode": "M_UNKNOWN",
        "error": "something went wrong"
      },
      "event_id": "$143273582443PhrSn:example.org",
      "origin_server_ts": 987654321
    }""".trimToFlatJson()

    @Test
    fun shouldSerializeFinalizedDelayedEventWithAllProperties() {
        val result = json.encodeToString(
            FinalizedDelayedEvent.serializer(
                DelayedMessageEventSerializer(
                    DefaultEventContentSerializerMappings.message
                )
            ), finalizedDelayedEventWithAllProperties
        )
        result shouldBe serializedFinalizedDelayedEventWithAllProperties
    }

    @Test
    fun shouldDeserializeFinalizedDelayedEventWithAllProperties() {
        val result = json.decodeFromString(
            FinalizedDelayedEvent.serializer(
                DelayedMessageEventSerializer(
                    DefaultEventContentSerializerMappings.message
                )
            ), serializedFinalizedDelayedEventWithAllProperties
        )
        assertEquals(finalizedDelayedEventWithAllProperties, result)
    }
}
