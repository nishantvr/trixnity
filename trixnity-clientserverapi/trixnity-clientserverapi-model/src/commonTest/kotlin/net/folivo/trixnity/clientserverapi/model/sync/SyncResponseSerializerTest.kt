package net.folivo.trixnity.clientserverapi.model.sync

import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.core.model.events.ClientEvent
import net.folivo.trixnity.core.model.events.UnsignedRoomEventData
import net.folivo.trixnity.core.model.events.m.room.CreateEventContent
import net.folivo.trixnity.core.model.events.m.room.EncryptedMessageEventContent
import net.folivo.trixnity.core.model.events.m.room.EncryptionEventContent
import net.folivo.trixnity.core.model.events.m.room.JoinRulesEventContent
import net.folivo.trixnity.core.model.events.m.room.MemberEventContent
import net.folivo.trixnity.core.model.events.m.room.Membership
import net.folivo.trixnity.core.model.events.m.room.NameEventContent
import net.folivo.trixnity.core.model.keys.EncryptionAlgorithm
import net.folivo.trixnity.core.model.keys.KeyAlgorithm
import net.folivo.trixnity.core.model.keys.KeyValue
import net.folivo.trixnity.core.serialization.createMatrixEventJson
import net.folivo.trixnity.util.assertContentEquals
import kotlin.test.Test
import kotlin.test.assertEquals

class SyncResponseSerializerTest {
    @Test
    fun testJoin() {
        val json = createMatrixEventJson()
        val value = json.decodeFromString(
            Sync.Response.serializer(),
            "{\"next_batch\":\"nextbatchid\",\"device_lists\":{\"changed\":[\"@userid:example.tld\"]},\"device_one_time_keys_count\":{\"signed_curve25519\":50},\"org.matrix.msc2732.device_unused_fallback_key_types\":[\"signed_curve25519\"],\"device_unused_fallback_key_types\":[\"signed_curve25519\"],\"rooms\":{\"join\":{\"!roomid:example.tld\":{\"timeline\":{\"events\":[{\"content\":{\"algorithm\":\"m.megolm.v1.aes-sha2\",\"ciphertext\":\"ciphertext\",\"device_id\":\"deviceid\",\"sender_key\":\"Yy+JlhZtawC9oqLnOjFEUwzl/879kwyi8ivZ3u99a14\",\"session_id\":\"BGCwyqkDmnAe5L+dTw7wQNV8NPlPI2xoxHxwhfMMYtY\"},\"origin_server_ts\":1753141908323,\"sender\":\"@userid:example.tld\",\"type\":\"m.room.encrypted\",\"unsigned\":{\"membership\":\"join\",\"age\":254,\"transaction_id\":\"transactionid\"},\"event_id\":\"\$eventid\"}],\"prev_batch\":\"prevbatchid\",\"limited\":false},\"state\":{\"events\":[{\"content\":{\"avatar_url\":\"mxc://example.tld/resourceid\",\"displayname\":\"displayname\",\"membership\":\"join\"},\"origin_server_ts\":1748954082755,\"sender\":\"@userid:example.tld\",\"state_key\":\"@userid:example.tld\",\"type\":\"m.room.member\",\"unsigned\":{\"replaces_state\":\"\$eventid\",\"age\":4187825822},\"event_id\":\"\$eventid\"}]},\"account_data\":{\"events\":[]},\"ephemeral\":{\"events\":[]},\"unread_notifications\":{\"notification_count\":0,\"highlight_count\":0},\"summary\":{}}}}}"
        )
        assertEquals(
            expected = Sync.Response(
                nextBatch = "nextbatchid",
                deviceLists = Sync.Response.DeviceLists(
                    changed = setOf(UserId("@userid:example.tld"))
                ),
                oneTimeKeysCount = mapOf(
                    KeyAlgorithm.SignedCurve25519 to 50
                ),
                unusedFallbackKeyTypes = setOf(KeyAlgorithm.SignedCurve25519),
                room = Sync.Response.Rooms(
                    join = mapOf(
                        RoomId("!roomid:example.tld") to Sync.Response.Rooms.JoinedRoom(
                            timeline = Sync.Response.Rooms.Timeline(
                                events = listOf(
                                    ClientEvent.RoomEvent.MessageEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        content = EncryptedMessageEventContent.MegolmEncryptedMessageEventContent(
                                            ciphertext = "ciphertext",
                                            deviceId = "deviceid",
                                            senderKey = KeyValue.Curve25519KeyValue("Yy+JlhZtawC9oqLnOjFEUwzl/879kwyi8ivZ3u99a14"),
                                            sessionId = "BGCwyqkDmnAe5L+dTw7wQNV8NPlPI2xoxHxwhfMMYtY"
                                        ),
                                        originTimestamp = 1753141908323L,
                                        sender = UserId("@userid:example.tld"),
                                        unsigned = UnsignedRoomEventData.UnsignedMessageEventData(
                                            membership = Membership.JOIN,
                                            age = 254,
                                            transactionId = "transactionid",
                                        ),
                                        id = EventId("\$eventid"),
                                    )
                                ),
                                previousBatch = "prevbatchid",
                                limited = false
                            ),
                            state = Sync.Response.Rooms.State(
                                events = listOf(
                                    ClientEvent.RoomEvent.StateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        content = MemberEventContent(
                                            avatarUrl = "mxc://example.tld/resourceid",
                                            displayName = "displayname",
                                            membership = Membership.JOIN,
                                        ),
                                        originTimestamp = 1748954082755L,
                                        sender = UserId("@userid:example.tld"),
                                        stateKey = "@userid:example.tld",
                                        unsigned = UnsignedRoomEventData.UnsignedStateEventData(
                                            age = 4187825822,
                                        ),
                                        id = EventId("\$eventid")
                                    )
                                ),
                            ),
                            accountData = Sync.Response.Rooms.RoomAccountData(
                                events = emptyList(),
                            ),
                            ephemeral = Sync.Response.Rooms.JoinedRoom.Ephemeral(
                                events = emptyList(),
                            ),
                            unreadNotifications = Sync.Response.Rooms.JoinedRoom.UnreadNotificationCounts(
                                notificationCount = 0,
                                highlightCount = 0,
                            ),
                            summary = Sync.Response.Rooms.JoinedRoom.RoomSummary(),
                        ),
                    ),
                ),
            ),
            actual = value,
        )
        assertContentEquals(
            expected = buildJsonObject {
                put("next_batch", "nextbatchid")
                putJsonObject("device_lists") {
                    putJsonArray("changed") {
                        add("@userid:example.tld")
                    }
                }
                putJsonObject("device_one_time_keys_count") {
                    put("signed_curve25519", 50)
                }
                // Unsupported
                /*
                putJsonArray("org.matrix.msc2732.device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                */
                putJsonArray("device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                putJsonObject("rooms") {
                    putJsonObject("join") {
                        putJsonObject("!roomid:example.tld") {
                            putJsonObject("timeline") {
                                putJsonArray("events") {
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        putJsonObject("content") {
                                            put("algorithm", "m.megolm.v1.aes-sha2")
                                            put("ciphertext", "ciphertext")
                                            put("device_id", "deviceid")
                                            put("sender_key", "Yy+JlhZtawC9oqLnOjFEUwzl/879kwyi8ivZ3u99a14")
                                            put("session_id", "BGCwyqkDmnAe5L+dTw7wQNV8NPlPI2xoxHxwhfMMYtY")
                                        }
                                        put("origin_server_ts", 1753141908323)
                                        put("sender", "@userid:example.tld")
                                        put("type", "m.room.encrypted")
                                        putJsonObject("unsigned") {
                                            put("membership", "join")
                                            put("age", 254)
                                            put("transaction_id", "transactionid")
                                        }
                                        put("event_id", "\$eventid")
                                    }
                                }
                                put("prev_batch", "prevbatchid")
                                put("limited", false)
                            }
                            putJsonObject("state") {
                                putJsonArray("events") {
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        putJsonObject("content") {
                                            put("avatar_url", "mxc://example.tld/resourceid")
                                            put("displayname", "displayname")
                                            put("membership", "join")
                                        }
                                        put("origin_server_ts", 1748954082755)
                                        put("sender", "@userid:example.tld")
                                        put("state_key", "@userid:example.tld")
                                        put("type", "m.room.member")
                                        putJsonObject("unsigned") {
                                            // Unsupported
                                            //put("replaces_state", "\$eventid")
                                            put("age", 4187825822)
                                        }
                                        put("event_id", "\$eventid")
                                    }
                                }
                            }
                            putJsonObject("account_data") {
                                putJsonArray("events") {}
                            }
                            putJsonObject("ephemeral") {
                                putJsonArray("events") {}
                            }
                            putJsonObject("unread_notifications") {
                                put("notification_count", 0)
                                put("highlight_count", 0)
                            }
                            putJsonObject("summary") {}
                        }
                    }
                }
            },
            actual = json.encodeToJsonElement(Sync.Response.serializer(), value),
        )
    }

    @Test
    fun testInvite() {
        val json = createMatrixEventJson()
        val value = json.decodeFromString(
            Sync.Response.serializer(),
            "{\"next_batch\":\"nextbatchid\",\"device_one_time_keys_count\":{\"signed_curve25519\":69},\"org.matrix.msc2732.device_unused_fallback_key_types\":[\"signed_curve25519\"],\"device_unused_fallback_key_types\":[\"signed_curve25519\"],\"rooms\":{\"invite\":{\"!roomid:example.tld\":{\"invite_state\":{\"events\":[{\"type\":\"m.room.member\",\"state_key\":\"@userid:example.tld\",\"content\":{\"avatar_url\":\"mxc://example.tld/resourceid\",\"displayname\":\"displayname\",\"membership\":\"join\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.encryption\",\"state_key\":\"\",\"content\":{\"algorithm\":\"m.megolm.v1.aes-sha2\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.create\",\"state_key\":\"\",\"content\":{\"creator\":\"@userid:example.tld\",\"room_version\":\"10\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.name\",\"state_key\":\"\",\"content\":{\"name\":\"Testing\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.join_rules\",\"state_key\":\"\",\"content\":{\"join_rule\":\"invite\"},\"sender\":\"@userid:example.tld\"},{\"content\":{\"avatar_url\":\"mxc://example.tld/resourceid\",\"displayname\":\"displayname\",\"membership\":\"invite\"},\"origin_server_ts\":1755075717071,\"sender\":\"@userid:example.tld\",\"state_key\":\"@userid:example.tld\",\"type\":\"m.room.member\",\"unsigned\":{\"age\":19808},\"event_id\":\"\$eventid\"}]}}}}}"
        )
        assertEquals(
            expected = Sync.Response(
                nextBatch = "nextbatchid",
                oneTimeKeysCount = mapOf(
                    KeyAlgorithm.SignedCurve25519 to 69,
                ),
                unusedFallbackKeyTypes = setOf(KeyAlgorithm.SignedCurve25519),
                room = Sync.Response.Rooms(
                    invite = mapOf(
                        RoomId("!roomid:example.tld") to Sync.Response.Rooms.InvitedRoom(
                            inviteState = Sync.Response.Rooms.InvitedRoom.InviteState(
                                events = listOf(
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "@userid:example.tld",
                                        content = MemberEventContent(
                                            avatarUrl = "mxc://example.tld/resourceid",
                                            displayName = "displayname",
                                            membership = Membership.JOIN,
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = EncryptionEventContent(
                                            algorithm = EncryptionAlgorithm.Megolm,
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = CreateEventContent(
                                            roomVersion = "10",
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = NameEventContent(
                                            name = "Testing",
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = JoinRulesEventContent(
                                            joinRule = JoinRulesEventContent.JoinRule.Invite,
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        content = MemberEventContent(
                                            avatarUrl = "mxc://example.tld/resourceid",
                                            displayName = "displayname",
                                            membership = Membership.INVITE,
                                        ),
                                        originTimestamp = 1755075717071L,
                                        sender = UserId("@userid:example.tld"),
                                        stateKey = "@userid:example.tld",
                                        unsigned = UnsignedRoomEventData.UnsignedStateEventData(
                                            age = 19808,
                                        ),
                                        id = EventId("\$eventid"),
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
            actual = value,
        )
        assertContentEquals(
            expected = buildJsonObject {
                put("next_batch", "nextbatchid")
                putJsonObject("device_one_time_keys_count") {
                    put("signed_curve25519", 69)
                }
                // Unsupported
                /*
                putJsonArray("org.matrix.msc2732.device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                */
                putJsonArray("device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                putJsonObject("rooms") {
                    putJsonObject("invite") {
                        putJsonObject("!roomid:example.tld") {
                            putJsonObject("invite_state") {
                                putJsonArray("events") {
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.member")
                                        put("state_key", "@userid:example.tld")
                                        putJsonObject("content") {
                                            put("avatar_url", "mxc://example.tld/resourceid")
                                            put("displayname", "displayname")
                                            put("membership", "join")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.encryption")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            put("algorithm", "m.megolm.v1.aes-sha2")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.create")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            // Unsupported
                                            //put("creator", "@userid:example.tld")
                                            put("room_version", "10")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.name")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            put("name", "Testing")
                                        }

                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.join_rules")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            put("join_rule", "invite")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        putJsonObject("content") {
                                            put("avatar_url", "mxc://example.tld/resourceid")
                                            put("displayname", "displayname")
                                            put("membership", "invite")
                                        }
                                        put("origin_server_ts", 1755075717071)
                                        put("sender", "@userid:example.tld")
                                        put("state_key", "@userid:example.tld")
                                        put("type", "m.room.member")
                                        putJsonObject("unsigned") {
                                            put("age", 19808)
                                        }
                                        put("event_id", "\$eventid")
                                    }
                                }
                            }
                        }
                    }
                }
            },
            actual = json.encodeToJsonElement(Sync.Response.serializer(), value),
        )
    }

    @Test
    fun testBan() {
        val json = createMatrixEventJson()
        val value = json.decodeFromString(
            Sync.Response.serializer(),
            "{\"next_batch\":\"nextbatchid\",\"device_lists\":{\"left\":[\"@userid:example.tld\"]},\"device_one_time_keys_count\":{\"signed_curve25519\":69},\"org.matrix.msc2732.device_unused_fallback_key_types\":[\"signed_curve25519\"],\"device_unused_fallback_key_types\":[\"signed_curve25519\"],\"rooms\":{\"leave\":{\"!roomid:example.tld\":{\"timeline\":{\"events\":[{\"content\":{\"membership\":\"ban\",\"reason\":\"reason\"},\"origin_server_ts\":1755078718285,\"sender\":\"@userid:example.tld\",\"state_key\":\"@userid:example.tld\",\"type\":\"m.room.member\",\"unsigned\":{\"replaces_state\":\"\$eventid\",\"prev_content\":{\"avatar_url\":\"mxc://example.tld/resourceid\",\"displayname\":\"displayname\",\"membership\":\"join\"},\"prev_sender\":\"@userid:example.tld\",\"membership\":\"ban\",\"age\":3429},\"event_id\":\"\$eventid\"}],\"prev_batch\":\"prevbatchid\",\"limited\":false},\"state\":{\"events\":[]},\"account_data\":{\"events\":[]}}}}}"
        )
        assertEquals(
            expected = Sync.Response(
                nextBatch = "nextbatchid",
                deviceLists = Sync.Response.DeviceLists(
                    left = setOf(UserId("@userid:example.tld")),
                ),
                oneTimeKeysCount = mapOf(
                    KeyAlgorithm.SignedCurve25519 to 69,
                ),
                unusedFallbackKeyTypes = setOf(KeyAlgorithm.SignedCurve25519),
                room = Sync.Response.Rooms(
                    leave = mapOf(
                        RoomId("!roomid:example.tld") to Sync.Response.Rooms.LeftRoom(
                            timeline = Sync.Response.Rooms.Timeline(
                                events = listOf(
                                    ClientEvent.RoomEvent.StateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        content = MemberEventContent(
                                            membership = Membership.BAN,
                                            reason = "reason",
                                        ),
                                        originTimestamp = 1755078718285L,
                                        sender = UserId("@userid:example.tld"),
                                        stateKey = "@userid:example.tld",
                                        unsigned = UnsignedRoomEventData.UnsignedStateEventData(
                                            previousContent = MemberEventContent(
                                                avatarUrl = "mxc://example.tld/resourceid",
                                                displayName = "displayname",
                                                membership = Membership.JOIN,
                                            ),
                                            membership = Membership.BAN,
                                            age = 3429,
                                        ),
                                        id = EventId("\$eventid"),
                                    ),
                                ),
                                previousBatch = "prevbatchid",
                                limited = false,
                            ),
                            state = Sync.Response.Rooms.State(
                                events = emptyList(),
                            ),
                            accountData = Sync.Response.Rooms.RoomAccountData(
                                events = emptyList(),
                            ),
                        ),
                    ),
                ),
            ),
            actual = value,
        )
        assertContentEquals(
            expected = buildJsonObject {
                put("next_batch", "nextbatchid")
                putJsonObject("device_lists") {
                    putJsonArray("left") {
                        add("@userid:example.tld")
                    }
                }
                putJsonObject("device_one_time_keys_count") {
                    put("signed_curve25519", 69)
                }
                // Unsupported
                /*
                putJsonArray("org.matrix.msc2732.device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                */
                putJsonArray("device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                putJsonObject("rooms") {
                    putJsonObject("leave") {
                        putJsonObject("!roomid:example.tld") {
                            putJsonObject("timeline") {
                                putJsonArray("events") {
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        putJsonObject("content") {
                                            put("membership", "ban")
                                            put("reason", "reason")
                                        }
                                        put("origin_server_ts", 1755078718285)
                                        put("sender", "@userid:example.tld")
                                        put("state_key", "@userid:example.tld")
                                        put("type", "m.room.member")
                                        putJsonObject("unsigned") {
                                            // Unsupported
                                            //put("replaces_state", "\$eventid")
                                            putJsonObject("prev_content") {
                                                put("avatar_url", "mxc://example.tld/resourceid")
                                                put("displayname", "displayname")
                                                put("membership", "join")
                                            }
                                            // Unsupported
                                            //put("prev_sender", "@userid:example.tld")
                                            put("membership", "ban")
                                            put("age", 3429)
                                        }
                                        put("event_id", "\$eventid")
                                    }
                                }
                                put("prev_batch", "prevbatchid")
                                put("limited", false)
                            }
                            putJsonObject("state") {
                                putJsonArray("events") {}
                            }
                            putJsonObject("account_data") {
                                putJsonArray("events") {}
                            }
                        }
                    }
                }
            },
            actual = json.encodeToJsonElement(Sync.Response.serializer(), value),
        )
    }

    @Test
    fun testKick() {
        val json = createMatrixEventJson()
        val value = json.decodeFromString(
            Sync.Response.serializer(),
            "{\"next_batch\":\"nextbatchid\",\"device_lists\":{\"left\":[\"@userid:example.tld\"]},\"device_one_time_keys_count\":{\"signed_curve25519\":69},\"org.matrix.msc2732.device_unused_fallback_key_types\":[\"signed_curve25519\"],\"device_unused_fallback_key_types\":[\"signed_curve25519\"],\"rooms\":{\"leave\":{\"!roomid:example.tld\":{\"timeline\":{\"events\":[{\"content\":{\"membership\":\"leave\",\"reason\":\"reason\"},\"origin_server_ts\":1755076936580,\"sender\":\"@userid:example.tld\",\"state_key\":\"@userid:example.tld\",\"type\":\"m.room.member\",\"unsigned\":{\"replaces_state\":\"\$eventid\",\"prev_content\":{\"avatar_url\":\"mxc://example.tld/resourceid\",\"displayname\":\"displayname\",\"membership\":\"join\"},\"prev_sender\":\"@userid:example.tld\",\"membership\":\"leave\",\"age\":735},\"event_id\":\"\$eventid\"}],\"prev_batch\":\"prevbatchid\",\"limited\":false},\"state\":{\"events\":[]},\"account_data\":{\"events\":[]}}}}}"
        )
        assertEquals(
            expected = Sync.Response(
                nextBatch = "nextbatchid",
                deviceLists = Sync.Response.DeviceLists(
                    left = setOf(UserId("@userid:example.tld")),
                ),
                oneTimeKeysCount = mapOf(
                    KeyAlgorithm.SignedCurve25519 to 69,
                ),
                unusedFallbackKeyTypes = setOf(KeyAlgorithm.SignedCurve25519),
                room = Sync.Response.Rooms(
                    leave = mapOf(
                        RoomId("!roomid:example.tld") to Sync.Response.Rooms.LeftRoom(
                            timeline = Sync.Response.Rooms.Timeline(
                                events = listOf(
                                    ClientEvent.RoomEvent.StateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        content = MemberEventContent(
                                            membership = Membership.LEAVE,
                                            reason = "reason",
                                        ),
                                        originTimestamp = 1755076936580L,
                                        sender = UserId("@userid:example.tld"),
                                        stateKey = "@userid:example.tld",
                                        unsigned = UnsignedRoomEventData.UnsignedStateEventData(
                                            previousContent = MemberEventContent(
                                                avatarUrl = "mxc://example.tld/resourceid",
                                                displayName = "displayname",
                                                membership = Membership.JOIN,
                                            ),
                                            membership = Membership.LEAVE,
                                            age = 735,
                                        ),
                                        id = EventId("\$eventid"),
                                    ),
                                ),
                                previousBatch = "prevbatchid",
                                limited = false,
                            ),
                            state = Sync.Response.Rooms.State(
                                events = emptyList(),
                            ),
                            accountData = Sync.Response.Rooms.RoomAccountData(
                                events = emptyList(),
                            ),
                        ),
                    ),
                ),
            ),
            actual = value,
        )
        assertEquals(
            expected = buildJsonObject {
                put("next_batch", "nextbatchid")
                putJsonObject("device_lists") {
                    putJsonArray("left") {
                        add("@userid:example.tld")
                    }
                }
                putJsonObject("device_one_time_keys_count") {
                    put("signed_curve25519", 69)
                }
                // Unsupported
                /*
                putJsonArray("org.matrix.msc2732.device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                */
                putJsonArray("device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                putJsonObject("rooms") {
                    putJsonObject("leave") {
                        putJsonObject("!roomid:example.tld") {
                            putJsonObject("timeline") {
                                putJsonArray("events") {
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        putJsonObject("content") {
                                            put("membership", "leave")
                                            put("reason", "reason")
                                        }
                                        put("origin_server_ts", 1755076936580)
                                        put("sender", "@userid:example.tld")
                                        put("state_key", "@userid:example.tld")
                                        put("type", "m.room.member")
                                        putJsonObject("unsigned") {
                                            // Unsupported
                                            //put("replaces_state", "\$eventid")
                                            putJsonObject("prev_content") {
                                                put("avatar_url", "mxc://example.tld/resourceid")
                                                put("displayname", "displayname")
                                                put("membership", "join")
                                            }
                                            // Unsupported
                                            //put("prev_sender", "@userid:example.tld")
                                            put("membership", "leave")
                                            put("age", 735)
                                        }
                                        put("event_id", "\$eventid")
                                    }
                                }
                                put("prev_batch", "prevbatchid")
                                put("limited", false)
                            }
                            putJsonObject("state") {
                                putJsonArray("events") {}
                            }
                            putJsonObject("account_data") {
                                putJsonArray("events") {}
                            }
                        }
                    }
                }
            },
            actual = json.encodeToJsonElement(Sync.Response.serializer(), value),
        )
    }

    @Test
    fun testKnock() {
        val json = createMatrixEventJson()
        val value = json.decodeFromString(
            Sync.Response.serializer(),
            "{\"next_batch\":\"nextbatchid\",\"device_one_time_keys_count\":{\"signed_curve25519\":69},\"org.matrix.msc2732.device_unused_fallback_key_types\":[\"signed_curve25519\"],\"device_unused_fallback_key_types\":[\"signed_curve25519\"],\"rooms\":{\"knock\":{\"!roomid:example.tld\":{\"knock_state\":{\"events\":[{\"type\":\"m.room.encryption\",\"state_key\":\"\",\"content\":{\"algorithm\":\"m.megolm.v1.aes-sha2\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.create\",\"state_key\":\"\",\"content\":{\"creator\":\"@userid:example.tld\",\"room_version\":\"10\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.join_rules\",\"state_key\":\"\",\"content\":{\"join_rule\":\"knock\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.name\",\"state_key\":\"\",\"content\":{\"name\":\"Testing\"},\"sender\":\"@userid:example.tld\"},{\"content\":{\"avatar_url\":\"mxc://example.tld/resourceid\",\"displayname\":\"justJanne\",\"membership\":\"knock\"},\"origin_server_ts\":1755086203191,\"sender\":\"@userid:example.tld\",\"state_key\":\"@userid:example.tld\",\"type\":\"m.room.member\",\"unsigned\":{\"replaces_state\":\"\$eventid\",\"knock_room_state\":[{\"type\":\"m.room.encryption\",\"state_key\":\"\",\"content\":{\"algorithm\":\"m.megolm.v1.aes-sha2\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.create\",\"state_key\":\"\",\"content\":{\"creator\":\"@userid:example.tld\",\"room_version\":\"10\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.join_rules\",\"state_key\":\"\",\"content\":{\"join_rule\":\"knock\"},\"sender\":\"@userid:example.tld\"},{\"type\":\"m.room.name\",\"state_key\":\"\",\"content\":{\"name\":\"Testing\"},\"sender\":\"@userid:example.tld\"}],\"prev_content\":{\"membership\":\"leave\"},\"prev_sender\":\"@userid:example.tld\",\"age\":3137},\"event_id\":\"\$eventid\"}]}}}}}"
        )
        assertEquals(
            expected = Sync.Response(
                nextBatch = "nextbatchid",
                oneTimeKeysCount = mapOf(
                    KeyAlgorithm.SignedCurve25519 to 69,
                ),
                unusedFallbackKeyTypes = setOf(KeyAlgorithm.SignedCurve25519),
                room = Sync.Response.Rooms(
                    knock = mapOf(
                        RoomId("!roomid:example.tld") to Sync.Response.Rooms.KnockedRoom(
                            knockState = Sync.Response.Rooms.KnockedRoom.InviteState(
                                events = listOf(
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = EncryptionEventContent(
                                            algorithm = EncryptionAlgorithm.Megolm,
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = CreateEventContent(
                                            roomVersion = "10",
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = JoinRulesEventContent(
                                            joinRule = JoinRulesEventContent.JoinRule.Knock,
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        stateKey = "",
                                        content = NameEventContent(
                                            name = "Testing",
                                        ),
                                        sender = UserId("@userid:example.tld"),
                                    ),
                                    ClientEvent.StrippedStateEvent(
                                        roomId = RoomId("!roomid:example.tld"),
                                        content = MemberEventContent(
                                            avatarUrl = "mxc://example.tld/resourceid",
                                            displayName = "justJanne",
                                            membership = Membership.KNOCK,
                                        ),
                                        originTimestamp = 1755086203191L,
                                        sender = UserId("@userid:example.tld"),
                                        stateKey = "@userid:example.tld",
                                        unsigned = UnsignedRoomEventData.UnsignedStateEventData(
                                            previousContent = MemberEventContent(
                                                membership = Membership.LEAVE,
                                            ),
                                            age = 3137,
                                        ),
                                        id = EventId("\$eventid"),
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
            actual = value,
        )
        assertContentEquals(
            expected = buildJsonObject {
                put("next_batch", "nextbatchid")
                putJsonObject("device_one_time_keys_count") {
                    put("signed_curve25519", 69)
                }
                // Unsupported
                /*
                putJsonArray("org.matrix.msc2732.device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                 */
                putJsonArray("device_unused_fallback_key_types") {
                    add("signed_curve25519")
                }
                putJsonObject("rooms") {
                    putJsonObject("knock") {
                        putJsonObject("!roomid:example.tld") {
                            putJsonObject("knock_state") {
                                putJsonArray("events") {
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.encryption")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            put("algorithm", "m.megolm.v1.aes-sha2")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.create")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            // Unsupported
                                            //put("creator", "@userid:example.tld")
                                            put("room_version", "10")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.join_rules")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            put("join_rule", "knock")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        put("type", "m.room.name")
                                        put("state_key", "")
                                        putJsonObject("content") {
                                            put("name", "Testing")
                                        }
                                        put("sender", "@userid:example.tld")
                                    }
                                    addJsonObject {
                                        // Not required, but we serialize it anyway
                                        put("room_id", "!roomid:example.tld")

                                        putJsonObject("content") {
                                            put("avatar_url", "mxc://example.tld/resourceid")
                                            put("displayname", "justJanne")
                                            put("membership", "knock")
                                        }
                                        put("origin_server_ts", 1755086203191)
                                        put("sender", "@userid:example.tld")
                                        put("state_key", "@userid:example.tld")
                                        put("type", "m.room.member")
                                        putJsonObject("unsigned") {
                                            // Unsupported
                                            //put("replaces_state", "\$eventid")
                                            // Unsupported
                                            /*
                                            putJsonArray("knock_room_state") {
                                                addJsonObject {
                                                    // Not required, but we serialize it anyway
                                                    put("room_id", "!roomid:example.tld")

                                                    put("type", "m.room.encryption")
                                                    put("state_key", "")
                                                    putJsonObject("content") {
                                                        put("algorithm", "m.megolm.v1.aes-sha2")
                                                    }
                                                    put("sender", "@userid:example.tld")
                                                }
                                                addJsonObject {
                                                    // Not required, but we serialize it anyway
                                                    put("room_id", "!roomid:example.tld")

                                                    put("type", "m.room.create")
                                                    put("state_key", "")
                                                    putJsonObject("content") {
                                                        put("creator", "@userid:example.tld")
                                                        put("room_version", "10")
                                                    }
                                                    put("sender", "@userid:example.tld")
                                                }
                                                addJsonObject {
                                                    // Not required, but we serialize it anyway
                                                    put("room_id", "!roomid:example.tld")

                                                    put("type", "m.room.join_rules")
                                                    put("state_key", "")
                                                    putJsonObject("content") {
                                                        put("join_rule", "knock")
                                                    }
                                                    put("sender", "@userid:example.tld")
                                                }
                                                addJsonObject {
                                                    // Not required, but we serialize it anyway
                                                    put("room_id", "!roomid:example.tld")

                                                    put("type", "m.room.name")
                                                    put("state_key", "")
                                                    putJsonObject("content") {
                                                        put("name", "Testing")
                                                    }
                                                    put("sender", "@userid:example.tld")
                                                }
                                            }
                                            */
                                            putJsonObject("prev_content") {
                                                put("membership", "leave")
                                            }
                                            // Unsupported
                                            //put("prev_sender", "@userid:example.tld")
                                            put("age", 3137)
                                        }
                                        put("event_id", "\$eventid")
                                    }
                                }
                            }
                        }
                    }
                }
            },
            actual = json.encodeToJsonElement(Sync.Response.serializer(), value),
        )
    }
}
