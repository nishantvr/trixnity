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
import net.folivo.trixnity.clientserverapi.model.delayed_events.FinalizedDelayedEvent
import net.folivo.trixnity.clientserverapi.model.delayed_events.GetDelayedEvents
import net.folivo.trixnity.clientserverapi.model.delayed_events.ScheduledDelayedEvent.ScheduledDelayedMessageEvent
import net.folivo.trixnity.clientserverapi.model.delayed_events.ScheduledDelayedEvent.ScheduledDelayedStateEvent
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.model.DelayId
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.events.m.room.NameEventContent
import net.folivo.trixnity.core.model.events.m.room.RoomMessageEventContent
import net.folivo.trixnity.core.serialization.createMatrixEventJson
import net.folivo.trixnity.test.utils.TrixnityBaseTest
import net.folivo.trixnity.testutils.scopedMockEngine
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(MSC4140::class)
class DelayedEventsClientTest : TrixnityBaseTest() {

    private val json = createMatrixEventJson()

    @Test
    fun shouldGetDelayedEvents() = runTest {
        val response = GetDelayedEvents.Response(
            scheduled = listOf(
                ScheduledDelayedMessageEvent(
                    delayId = DelayId("d1"),
                    roomId = RoomId("room:server"),
                    type = "m.room.message",
                    delayMs = 1000,
                    runningSince = 123456789,
                    content = RoomMessageEventContent.Location(
                        body = "Somewhere",
                        geoUri = "geo:0,0?q=Somewhere"
                    )
                )
            ),
            finalised = listOf(
                FinalizedDelayedEvent(
                    delayedEvent = ScheduledDelayedStateEvent<NameEventContent>(
                        delayId = DelayId("d2"),
                        roomId = RoomId("room:server"),
                        type = "m.room.name",
                        stateKey = "m.room.name#ROOM",
                        delayMs = 1000,
                        runningSince = 123456789,
                        content = NameEventContent(
                            name = "This is another delayed message."
                        ),
                    ),
                    outcome = FinalizedDelayedEvent.Outcome.SEND,
                    reason = FinalizedDelayedEvent.Reason.DELAY,
                    eventId = EventId("$123"),
                    originServerTs = 123456789,
                )
            ),
            nextBatch = "foo1234",
        )
        val matrixRestClient = MatrixClientServerApiClientImpl(
            baseUrl = Url("https://matrix.host"),
            httpClientEngine = scopedMockEngine {
                addHandler { request ->
                    assertEquals(
                        "/_matrix/client/unstable/org.matrix.msc4140/delayed_events",
                        request.url.fullPath)
                    assertEquals(HttpMethod.Get, request.method)
                    respond(
                        json.encodeToString(response),
                        HttpStatusCode.OK,
                        headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
            })
        val result = matrixRestClient.delayedEvents.getDelayedEvents().getOrThrow()
        result.scheduled!!.first().delayId shouldBe DelayId("d1")
        result.finalised!!.first().delayedEvent.delayId shouldBe DelayId("d2")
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
