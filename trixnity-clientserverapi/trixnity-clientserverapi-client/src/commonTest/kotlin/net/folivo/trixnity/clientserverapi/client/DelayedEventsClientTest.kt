package net.folivo.trixnity.clientserverapi.client

import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.fullPath
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.DelayId
import net.folivo.trixnity.test.utils.TrixnityBaseTest
import net.folivo.trixnity.testutils.scopedMockEngine
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(MSC4140::class)
class DelayedEventsClientTest : TrixnityBaseTest() {

    @Test
    fun shouldGetDelayedEvents() = runTest {
        // FIXME: "content" cannot be deserialized
        val response = """
            {
              "scheduled": [
                {
                  "delay_id": "d1",
                  "room_id": "!room:server",
                  "type": "m.room.message",
                  "delay": 1000,
                  "running_since": 123456789,
                  "content": {
                    "body": "This is a delayed message.",
                    "msgtype": "m.text"
                  }
                }
              ],
              "finalised": [
                {
                    "delayed_event": {
                        "delay_id": "d2",
                        "room_id": "!room:server",
                        "type": "m.call",
                        "state_key": "m.call#ROOM",
                        "delay": 1000,
                        "running_since": 123456789,
                        "content": {
                          "name": "This is another delayed message."
                        }
                    },
                    "outcome": "send",
                    "reason": "delay",
                    "event_id": "123",
                    "origin_server_ts": 123456789
                }
              ],
              "next_batch": "foo1234"
            }
        """.trimIndent()
        val matrixRestClient = MatrixClientServerApiClientImpl(
            baseUrl = Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events",
                        request.url.fullPath)
                    assertEquals(HttpMethod.Get, request.method)
                    respond(
                        response,
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
            })
        val result = matrixRestClient.delayedEvents.getDelayedEvents().getOrThrow()
        result.scheduled.first().delayId shouldBe DelayId("d1")
        result.finalised.first().delayedEvent.delayId shouldBe DelayId("d2")
    }

    @Test
    fun shouldSendDelayedEvent() = runTest {
        val matrixRestClient = MatrixClientServerApiClientImpl(
            baseUrl = Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events/d1",
                        request.url.fullPath
                    )
                    assertEquals(HttpMethod.Post, request.method)
                    assertEquals("{\"action\":\"send\"}", request.body.toByteArray().decodeToString())
                    respond(
                        "{}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
            })
        matrixRestClient.delayedEvents.sendDelayedEvent(DelayId("d1")).getOrThrow()
    }

    @Test
    fun shouldCancelDelayedEvent() = runTest {
        val matrixRestClient = MatrixClientServerApiClientImpl(
            baseUrl = Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events/d1",
                        request.url.fullPath)
                    assertEquals(HttpMethod.Post, request.method)
                    assertEquals("{\"action\":\"cancel\"}", request.body.toByteArray().decodeToString())
                    respond(
                        "{}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
            })
        matrixRestClient.delayedEvents.cancelDelayedEvent(DelayId("d1")).getOrThrow()
    }

    @Test
    fun shouldRestartDelayedEvent() = runTest {
        val matrixRestClient = MatrixClientServerApiClientImpl(
            baseUrl = Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events/d1",
                        request.url.fullPath)
                    assertEquals(HttpMethod.Post, request.method)
                    assertEquals("{\"action\":\"restart\"}", request.body.toByteArray().decodeToString())
                    respond(
                        "{}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
            })
        matrixRestClient.delayedEvents.restartDelayedEvent(DelayId("d1")).getOrThrow()
    }
}
