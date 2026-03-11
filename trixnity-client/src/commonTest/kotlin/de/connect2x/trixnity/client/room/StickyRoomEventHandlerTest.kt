@file:OptIn(de.connect2x.trixnity.core.MSC4354::class)

package de.connect2x.trixnity.client.room

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import de.connect2x.trixnity.client.getInMemoryRoomStickyEventStore
import de.connect2x.trixnity.client.mockMatrixClientServerApiClient
import de.connect2x.trixnity.client.mocks.TransactionManagerMock
import de.connect2x.trixnity.clientserverapi.client.SyncEvents
import de.connect2x.trixnity.clientserverapi.model.sync.Sync
import de.connect2x.trixnity.clientserverapi.model.sync.Sync.Response.Rooms.RoomMap.Companion.roomMapOf
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.UserId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent.MessageEvent
import de.connect2x.trixnity.core.model.events.m.room.RoomMessageEventContent
import de.connect2x.trixnity.test.utils.TrixnityBaseTest
import de.connect2x.trixnity.test.utils.runTest
import de.connect2x.trixnity.test.utils.testClock
import de.connect2x.trixnity.testutils.PortableMockEngineConfig
import kotlin.test.Test

class StickyRoomEventHandlerTest : TrixnityBaseTest() {
    private val roomId = RoomId("!room:server")
    private val alice = UserId("alice", "server")

    private val apiConfig = PortableMockEngineConfig()
    private val api = mockMatrixClientServerApiClient(config = apiConfig)
    private val store = getInMemoryRoomStickyEventStore()

    private val cut = StickyRoomEventHandler(
        api = api,
        roomStickyEventStore = store,
        tm = TransactionManagerMock(),
        clock = testScope.testClock,
    )

    @Test
    fun `handleSyncResponse stores sticky events`() = runTest {
        val event = MessageEvent(
            content = RoomMessageEventContent.TextBased.Text("hello"),
            id = EventId("\$event1"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 1,
        )

        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb",
                    room = Sync.Response.Rooms(
                        join = roomMapOf(
                            roomId to Sync.Response.Rooms.JoinedRoom(
                                sticky = Sync.Response.Rooms.JoinedRoom.Sticky(events = listOf(event))
                            )
                        )
                    )
                ),
                emptyList()
            )
        )

        val snapshot = store.snapshot(roomId)
        snapshot shouldHaveSize 1
        snapshot.first().event.id shouldBe event.id
    }

    @Test
    fun `handleSyncResponse clears sticky events on leave`() = runTest {
        val event = MessageEvent(
            content = RoomMessageEventContent.TextBased.Text("hello"),
            id = EventId("\$event1"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 1,
        )
        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb",
                    room = Sync.Response.Rooms(
                        join = roomMapOf(
                            roomId to Sync.Response.Rooms.JoinedRoom(
                                sticky = Sync.Response.Rooms.JoinedRoom.Sticky(events = listOf(event))
                            )
                        )
                    )
                ),
                emptyList()
            )
        )

        store.snapshot(roomId) shouldHaveSize 1

        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb2",
                    room = Sync.Response.Rooms(
                        leave = roomMapOf(
                            roomId to Sync.Response.Rooms.LeftRoom()
                        )
                    )
                ),
                emptyList()
            )
        )

        store.snapshot(roomId) shouldHaveSize 0
    }
}
