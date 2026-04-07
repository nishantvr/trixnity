package de.connect2x.trixnity.clientserverapi.model.delayed

import de.connect2x.trixnity.core.ErrorResponse
import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.serialization.createMatrixEventJson
import de.connect2x.trixnity.test.utils.TrixnityBaseTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(MSC4140::class)
class GetDelayedEventsMsc4140Test : TrixnityBaseTest() {

    private val json = createMatrixEventJson()

    @Test
    fun shouldDeserializeFinalisedErrorAsTypedErrorResponse() {
        val finalised = json.decodeFromString(
            GetDelayedEvents.FinalisedDelayedEvent.serializer(),
            """
            {
              "delayed_event": {
                "delay_id": "delay-1",
                "room_id": "!room:server",
                "type": "m.room.message",
                "delay": 1000,
                "running_since": 123456789,
                "content": {"msgtype":"m.text","body":"hello"}
              },
              "outcome": "send",
              "reason": "error",
              "error": {"errcode":"M_FORBIDDEN","error":"nope"},
              "origin_server_ts": 123456999
            }
            """.trimIndent(),
        )

        val error = assertIs<ErrorResponse.Forbidden>(finalised.error)
        assertEquals("nope", error.error)
    }
}