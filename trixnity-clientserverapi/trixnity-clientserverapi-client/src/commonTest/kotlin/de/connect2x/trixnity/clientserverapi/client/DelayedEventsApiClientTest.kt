package de.connect2x.trixnity.clientserverapi.client

import de.connect2x.trixnity.clientserverapi.model.delayed.GetDelayedEvents
import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.m.room.NameEventContent
import de.connect2x.trixnity.core.model.events.m.room.RoomMessageEventContent
import de.connect2x.trixnity.test.utils.TrixnityBaseTest
import de.connect2x.trixnity.testutils.scopedMockEngine
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(MSC4140::class)
class DelayedEventsApiClientTest : TrixnityBaseTest() {

    @Test
    fun shouldGetDelayedEvents() = runTest {
        val client = MatrixClientServerApiClientImpl(
            baseUrl = io.ktor.http.Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events?status=scheduled&delay_id=delay-1&from=batch",
                        request.url.fullPath,
                    )
                    respond(
                        "{\"scheduled\":[]}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            },
        )

        client.delayedEvents.getDelayedEvents(
            status = GetDelayedEvents.Status.SCHEDULED,
            delayIds = setOf("delay-1"),
            from = "batch",
        ).getOrThrow()
    }

    @Test
    fun shouldScheduleDelayedMessageEvent() = runTest {
        val client = MatrixClientServerApiClientImpl(
            baseUrl = io.ktor.http.Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/rooms/!room:server/delayed_event/m.room.message/txn0",
                        request.url.fullPath,
                    )
                    assertEquals(
                        """{"delay":60000,"content":{"body":"hello","msgtype":"m.text"}}""",
                        request.body.toByteArray().decodeToString(),
                    )
                    respond(
                        "{\"delay_id\":\"delay-1\"}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            },
        )

        val delayId = client.room.scheduleDelayedMessageEvent(
            roomId = RoomId("!room:server"),
            eventContent = RoomMessageEventContent.TextBased.Text("hello"),
            delayMs = 60000,
            txnId = "txn0",
        ).getOrThrow()

        assertEquals("delay-1", delayId)
    }

    @Test
    fun shouldScheduleDelayedStateEvent() = runTest {
        val client = MatrixClientServerApiClientImpl(
            baseUrl = io.ktor.http.Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/rooms/!room:server/delayed_event/m.room.name/txn1",
                        request.url.fullPath,
                    )
                    assertEquals(HttpStatusCode.OK, HttpStatusCode.OK)
                    assertEquals(
                        """{"delay":60000,"state_key":"someStateKey","content":{"name":"name"}}""",
                        request.body.toByteArray().decodeToString(),
                    )
                    respond(
                        "{\"delay_id\":\"delay-2\"}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            },
        )

        val delayId = client.room.scheduleDelayedStateEvent(
            roomId = RoomId("!room:server"),
            eventContent = NameEventContent("name"),
            delayMs = 60000,
            stateKey = "someStateKey",
            txnId = "txn1",
        ).getOrThrow()

        assertEquals("delay-2", delayId)
    }

    @Test
    fun shouldManageDelayedEvent() = runTest {
        val client = MatrixClientServerApiClientImpl(
            baseUrl = io.ktor.http.Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events/delay-1/restart",
                        request.url.fullPath,
                    )
                    request.body.toByteArray().decodeToString() shouldBe "{}"
                    respond(
                        "{}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            },
        )

        client.delayedEvents.restartDelayedEvent("delay-1").getOrThrow()
    }

    @Test
    fun shouldSendDelayedEvent() = runTest {
        val client = MatrixClientServerApiClientImpl(
            baseUrl = io.ktor.http.Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events/delay-1/send",
                        request.url.fullPath,
                    )
                    request.body.toByteArray().decodeToString() shouldBe "{}"
                    respond(
                        "{}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            },
        )

        client.delayedEvents.sendDelayedEvent("delay-1").getOrThrow()
    }

    @Test
    fun shouldCancelDelayedEvent() = runTest {
        val client = MatrixClientServerApiClientImpl(
            baseUrl = io.ktor.http.Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events/delay-1/cancel",
                        request.url.fullPath,
                    )
                    request.body.toByteArray().decodeToString() shouldBe "{}"
                    respond(
                        "{}",
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            },
        )

        client.delayedEvents.cancelDelayedEvent("delay-1").getOrThrow()
    }
}