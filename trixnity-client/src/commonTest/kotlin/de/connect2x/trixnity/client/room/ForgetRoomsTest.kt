@file:OptIn(de.connect2x.trixnity.core.MSC4354::class, de.connect2x.trixnity.core.MSC4143::class)

package de.connect2x.trixnity.client.room

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.flow.first
import de.connect2x.trixnity.client.*
import de.connect2x.trixnity.client.store.*
import de.connect2x.trixnity.core.model.EventId
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.UserId
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomAccountDataEvent
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent.MessageEvent
import de.connect2x.trixnity.core.model.events.ClientEvent.RoomEvent.StateEvent
import de.connect2x.trixnity.core.model.events.StickyEventData
import de.connect2x.trixnity.core.model.events.m.FullyReadEventContent
import de.connect2x.trixnity.core.model.events.m.RelationType
import de.connect2x.trixnity.core.model.events.m.room.MemberEventContent
import de.connect2x.trixnity.core.model.events.m.room.Membership
import de.connect2x.trixnity.core.model.events.m.room.RoomMessageEventContent
import de.connect2x.trixnity.core.model.events.m.rtc.RtcMemberEventContent
import de.connect2x.trixnity.test.utils.TrixnityBaseTest
import de.connect2x.trixnity.test.utils.runTest
import de.connect2x.trixnity.test.utils.testClock
import kotlin.time.Instant
import kotlin.test.Test

class ForgetRoomsTest : TrixnityBaseTest() {

    private val room = simpleRoom.roomId

    private val roomStore = getInMemoryRoomStore()
    private val roomUserStore = getInMemoryRoomUserStore()
    private val roomStateStore = getInMemoryRoomStateStore()
    private val roomAccountDataStore = getInMemoryRoomAccountDataStore()
    private val roomTimelineStore = getInMemoryRoomTimelineStore()
    private val roomStickyEventStore = getInMemoryRoomStickyEventStore()
    private val roomOutboxMessageStore = getInMemoryRoomOutboxMessageStore()
    private val notificationStore = getInMemoryNotificationStore()

    private val cut = ForgetRoomServiceImpl(
        roomStore = roomStore,
        roomUserStore = roomUserStore,
        roomStateStore = roomStateStore,
        roomAccountDataStore = roomAccountDataStore,
        roomTimelineStore = roomTimelineStore,
        roomStickyEventStore = roomStickyEventStore,
        roomOutboxMessageStore = roomOutboxMessageStore,
        notificationStore = notificationStore
    )

    @Test
    fun `invoke » forget rooms when membership is leave`() = runTest {
        roomStore.update(room) { simpleRoom.copy(room, membership = Membership.LEAVE) }

        fun timelineEvent(roomId: RoomId, i: Int) =
            TimelineEvent(
                MessageEvent(
                    RoomMessageEventContent.TextBased.Text("$i"),
                    EventId("$i"),
                    UserId("sender", "server"),
                    roomId,
                    1234L,
                ),
                previousEventId = null,
                nextEventId = null,
                gap = null,
            )
        roomTimelineStore.addAll(
            listOf(
                timelineEvent(room, 1),
                timelineEvent(room, 2),
            )
        )

        fun timelineEventRelation(roomId: RoomId, i: Int) =
            TimelineEventRelation(roomId, EventId("r$i"), RelationType.Replace, EventId("$i"))
        roomTimelineStore.addRelation(timelineEventRelation(room, 1))
        roomTimelineStore.addRelation(timelineEventRelation(room, 2))

        fun stateEvent(roomId: RoomId, i: Int) =
            StateEvent(
                MemberEventContent(membership = Membership.JOIN),
                EventId("$i"),
                UserId("sender", "server"),
                roomId,
                1234L,
                stateKey = "$i",
            )
        roomStateStore.save(stateEvent(room, 1))
        roomStateStore.save(stateEvent(room, 2))

        fun roomAccountDataEvent(roomId: RoomId, i: Int) =
            RoomAccountDataEvent(
                FullyReadEventContent(EventId("$i")),
                roomId,
                key = "$i",
            )
        roomAccountDataStore.save(roomAccountDataEvent(room, 1))
        roomAccountDataStore.save(roomAccountDataEvent(room, 2))

        fun roomUser(roomId: RoomId, i: Int) =
            RoomUser(roomId, UserId("user$i", "server"), "$i", stateEvent(roomId, i))
        roomUserStore.update(UserId("1"), room) { roomUser(room, 1) }
        roomUserStore.update(UserId("2"), room) { roomUser(room, 2) }

        roomOutboxMessageStore.update(room, "t1") {
            RoomOutboxMessage(
                room, "t1",
                RoomMessageEventContent.TextBased.Text("hi"),
                testClock.now(),
            )
        }

        val stickyKey = "sticky"
        val startTime = testClock.now()
        val durationMs = 60_000L
        val endTime = Instant.fromEpochMilliseconds(startTime.toEpochMilliseconds() + durationMs)
        val stickyEvent = StickyRoomEvent(
            event = MessageEvent(
                content = RtcMemberEventContent(slotId = "slot", stickyKey = stickyKey),
                id = EventId("${'$'}sticky"),
                sender = UserId("sender", "server"),
                roomId = room,
                originTimestamp = 1234L,
                sticky = StickyEventData(durationMs = durationMs),
            ),
            startTime = startTime,
            endTime = endTime,
        )
        roomStickyEventStore.save(room, stickyKey, stickyEvent)
        roomStickyEventStore.getByStickyKey(room, stickyKey).first() shouldNotBe null

        notificationStore.update("notif") {
            StoredNotification.Message("s", room, EventId("notif"), setOf())
        }

        roomStore.getAll().first { it.size == 1 }

        cut(room, false)

        roomStore.get(room).first() shouldBe null

        roomTimelineStore.get(EventId("1"), room).first() shouldBe null
        roomTimelineStore.get(EventId("2"), room).first() shouldBe null

        roomTimelineStore.getRelations(EventId("1"), room, RelationType.Replace)
            .first().values.firstOrNull()?.first() shouldBe null
        roomTimelineStore.getRelations(EventId("2"), room, RelationType.Replace)
            .first().values.firstOrNull()?.first() shouldBe null

        roomStateStore.getByStateKey<MemberEventContent>(room, "1").first() shouldBe null
        roomStateStore.getByStateKey<MemberEventContent>(room, "2").first() shouldBe null

        roomAccountDataStore.get<FullyReadEventContent>(room, "1").first() shouldBe null
        roomAccountDataStore.get<FullyReadEventContent>(room, "2").first() shouldBe null

        roomUserStore.get(UserId("1"), room).first() shouldBe null
        roomUserStore.get(UserId("2"), room).first() shouldBe null

        roomOutboxMessageStore.get(room, "t1").first() shouldBe null
        notificationStore.getById("notif").first() shouldBe null

        roomStickyEventStore.getByStickyKey(room, stickyKey).first() shouldBe null
    }

    @Test
    fun `invoke » not forget rooms when membership is not leave`() = runTest {
        roomStore.update(room) { simpleRoom.copy(room) }
        roomStore.getAll().first { it.size == 1 }
        cut(room, false)
        roomStore.get(room).first() shouldNotBe null
    }

    @Test
    fun `invoke » forget rooms when membership is not leave if forced`() = runTest {
        roomStore.update(room) { simpleRoom.copy(room) }
        roomStore.getAll().first { it.size == 1 }
        cut(room, true)
        roomStore.get(room).first() shouldBe null
    }

}
