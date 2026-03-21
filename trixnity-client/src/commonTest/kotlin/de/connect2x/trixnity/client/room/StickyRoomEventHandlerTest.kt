@file:OptIn(
    de.connect2x.trixnity.core.MSC4354::class,
    de.connect2x.trixnity.core.MSC4143::class,
    kotlinx.coroutines.ExperimentalCoroutinesApi::class,
)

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
import de.connect2x.trixnity.core.model.events.StickyEventData
import de.connect2x.trixnity.core.model.events.m.rtc.RtcMemberEventContent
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
        roomEventEncryptionServices = emptyList(),
        tm = TransactionManagerMock(),
        clock = testScope.testClock,
    )

    @Test
    fun `handleSyncResponse stores sticky events`() = runTest {
        val event = MessageEvent(
            content = RtcMemberEventContent(slotId = "s", stickyKey = "k1"),
            id = EventId("\$event1"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 1,
            stickyData = StickyEventData(durationMs = 10_000),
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
    fun `handleSyncResponse does not replace old sticky events`() = runTest {
        val event1 = MessageEvent(
            content = RtcMemberEventContent(slotId = "s", stickyKey = "k1"),
            id = EventId("\$event1"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 1,
            stickyData = StickyEventData(durationMs = 10_000),
        )
        val event2 = MessageEvent(
            content = RtcMemberEventContent(slotId = "s", stickyKey = "k2"),
            id = EventId("\$event2"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 2,
            stickyData = StickyEventData(durationMs = 10_000),
        )

        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb",
                    room = Sync.Response.Rooms(
                        join = roomMapOf(
                            roomId to Sync.Response.Rooms.JoinedRoom(
                                sticky = Sync.Response.Rooms.JoinedRoom.Sticky(events = listOf(event1))
                            )
                        )
                    )
                ),
                emptyList()
            )
        )

        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb2",
                    room = Sync.Response.Rooms(
                        join = roomMapOf(
                            roomId to Sync.Response.Rooms.JoinedRoom(
                                sticky = Sync.Response.Rooms.JoinedRoom.Sticky(events = listOf(event2))
                            )
                        )
                    )
                ),
                emptyList()
            )
        )

        val snapshot = store.snapshotByStickyKey(roomId)
        snapshot.keys shouldBe setOf("k1", "k2")
    }

    @Test
    fun `handleSyncResponse keeps last-to-expire for same sticky key`() = runTest {
        val shorter = MessageEvent(
            content = RtcMemberEventContent(slotId = "s", stickyKey = "k1"),
            id = EventId("\$event1"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 1,
            stickyData = StickyEventData(durationMs = 1_000),
        )
        val longer = MessageEvent(
            content = RtcMemberEventContent(slotId = "s", stickyKey = "k1"),
            id = EventId("\$event2"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 1,
            stickyData = StickyEventData(durationMs = 2_000),
        )

        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb",
                    room = Sync.Response.Rooms(
                        join = roomMapOf(
                            roomId to Sync.Response.Rooms.JoinedRoom(
                                sticky = Sync.Response.Rooms.JoinedRoom.Sticky(events = listOf(shorter))
                            )
                        )
                    )
                ),
                emptyList()
            )
        )
        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb2",
                    room = Sync.Response.Rooms(
                        join = roomMapOf(
                            roomId to Sync.Response.Rooms.JoinedRoom(
                                sticky = Sync.Response.Rooms.JoinedRoom.Sticky(events = listOf(longer))
                            )
                        )
                    )
                ),
                emptyList()
            )
        )

        val stored = store.snapshotByStickyKey(roomId).getValue("k1")
        stored.event.id shouldBe longer.id
    }

    @Test
    fun `handleSyncResponse ignores already expired sticky events`() = runTest {
        testScheduler.advanceTimeBy(10_000)
        val expired = MessageEvent(
            content = RtcMemberEventContent(slotId = "s", stickyKey = "k1"),
            id = EventId("\$event1"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 0,
            stickyData = StickyEventData(durationMs = 1),
        )

        cut.handleSyncResponse(
            SyncEvents(
                Sync.Response(
                    nextBatch = "nb",
                    room = Sync.Response.Rooms(
                        join = roomMapOf(
                            roomId to Sync.Response.Rooms.JoinedRoom(
                                sticky = Sync.Response.Rooms.JoinedRoom.Sticky(events = listOf(expired))
                            )
                        )
                    )
                ),
                emptyList()
            )
        )

        store.snapshot(roomId) shouldHaveSize 0
    }

    @Test
    fun `handleSyncResponse clears sticky events on leave`() = runTest {
        val event = MessageEvent(
            content = RtcMemberEventContent(slotId = "s", stickyKey = "k1"),
            id = EventId("\$event1"),
            sender = alice,
            roomId = roomId,
            originTimestamp = 1,
            stickyData = StickyEventData(durationMs = 10_000),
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
