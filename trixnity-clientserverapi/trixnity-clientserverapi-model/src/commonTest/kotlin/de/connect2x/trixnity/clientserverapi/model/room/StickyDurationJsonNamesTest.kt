package de.connect2x.trixnity.clientserverapi.model.room

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import de.connect2x.trixnity.core.MSC4354
import de.connect2x.trixnity.core.model.RoomId
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@OptIn(MSC4354::class)
class StickyDurationJsonNamesTest {
    private val json = Json { ignoreUnknownKeys = false }

    @Test
    fun shouldDecodeSendStateEventFromUnstableStickyDurationMs() {
        val endpoint = json.decodeFromString<SendStateEvent>(
            """{"roomId":"!room:server","type":"m.room.name","org.matrix.msc4354.sticky_duration_ms":60000}"""
        )
        assertEquals(RoomId("!room:server"), endpoint.roomId)
        assertEquals("m.room.name", endpoint.type)
        assertEquals(60000L, endpoint.stickyDurationMs)
    }

    @Test
    fun shouldDecodeSendMessageEventFromUnstableStickyDurationMs() {
        val endpoint = json.decodeFromString<SendMessageEvent>(
            """{"roomId":"!room:server","type":"m.room.message","txnId":"someTxnId","org.matrix.msc4354.sticky_duration_ms":60000}"""
        )
        assertEquals(RoomId("!room:server"), endpoint.roomId)
        assertEquals("m.room.message", endpoint.type)
        assertEquals("someTxnId", endpoint.txnId)
        assertEquals(60000L, endpoint.stickyDurationMs)
    }

    @Test
    fun shouldEncodeUsingStableStickyDurationMs() {
        val stateJson = json.decodeFromString<JsonObject>(
            json.encodeToString(
                SendStateEvent(
                    roomId = RoomId("!room:server"),
                    type = "m.room.name",
                    stickyDurationMs = 60000,
                )
            )
        ).jsonObject

        assertTrue(stateJson.containsKey("sticky_duration_ms"))
        assertFalse(stateJson.containsKey("org.matrix.msc4354.sticky_duration_ms"))
        assertEquals(60000, stateJson.getValue("sticky_duration_ms").jsonPrimitive.content.toLong())

        val messageJson = json.decodeFromString<JsonObject>(
            json.encodeToString(
                SendMessageEvent(
                    roomId = RoomId("!room:server"),
                    type = "m.room.message",
                    txnId = "someTxnId",
                    stickyDurationMs = 60000,
                )
            )
        ).jsonObject

        assertTrue(messageJson.containsKey("sticky_duration_ms"))
        assertFalse(messageJson.containsKey("org.matrix.msc4354.sticky_duration_ms"))
        assertEquals(60000, messageJson.getValue("sticky_duration_ms").jsonPrimitive.content.toLong())
    }
}
