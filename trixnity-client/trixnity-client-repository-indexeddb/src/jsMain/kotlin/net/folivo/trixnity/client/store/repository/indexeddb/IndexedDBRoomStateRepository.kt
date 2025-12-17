package net.folivo.trixnity.client.store.repository.indexeddb

import js.objects.unsafeJso
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.store.repository.RoomStateRepository
import net.folivo.trixnity.client.store.repository.RoomStateRepositoryKey
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.events.ClientEvent.StateBaseEvent
import web.events.EventHandler
import web.idb.IDBDatabase
import kotlin.js.JsAny

@Serializable
internal class IndexedDBRoomState(
    val roomId: String,
    val type: String,
    val stateKey: String,
    @Contextual
    val event: StateBaseEvent<*>,
)

internal class IndexedDBRoomStateRepository(
    json: Json
) : RoomStateRepository,
    IndexedDBMapRepository<RoomStateRepositoryKey, String, StateBaseEvent<*>, IndexedDBRoomState>(
        objectStoreName = objectStoreName,
        firstKeyIndexName = "roomId|type",
        firstKeySerializer = { arrayOf(it.roomId.full, it.type) },
        secondKeySerializer = { arrayOf(it) },
        secondKeyDestructor = { it.stateKey },
        mapToRepresentation = { k1, k2, v -> IndexedDBRoomState(k1.roomId.full, k1.type, k2, v) },
        mapFromRepresentation = { it.event },
        representationSerializer = IndexedDBRoomState.serializer(),
        json = json,
    ) {
    companion object {
        const val objectStoreName = "room_state"
        fun migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 1)
                createIndexedDBTwoDimensionsStoreRepository(
                    database = database,
                    objectStoreName = objectStoreName,
                    keyPath = jsStringArrayOf("roomId", "type", "stateKey"),
                    firstKeyIndexName = "roomId|type",
                    firstKeyIndexKeyPath = jsStringArrayOf("roomId", "type"),
                ) {
                    createIndex("roomId", jsStringArrayOf("roomId"), unsafeJso { unique = false })
                    createIndex("type|stateKey", jsStringArrayOf("type", "stateKey"), unsafeJso { unique = false })
                }
        }
    }

    override suspend fun getByRooms(roomIds: Set<RoomId>, type: String, stateKey: String): List<StateBaseEvent<*>> {
        val result = mutableListOf<JsAny?>()

        withIndexedDBRead { store ->

            store.index("type|stateKey")
                .openCursor(keyOf(arrayOf(type, stateKey)))
                .onsuccess = EventHandler { event ->
                    val cursor = event.target.result ?: return@EventHandler
                result.add(cursor.value)
                cursor.`continue`()
            }
        }

        val roomIdStrings = roomIds.map { it.full }


        return result.asSequence()
            .mapNotNull { json.decodeFromDynamicNullable(representationSerializer, it) }
            .filter { roomIdStrings.contains(it.roomId) }
            .map { mapFromRepresentation(it) }
            .toList()
    }


    override suspend fun deleteByRoomId(roomId: RoomId) = withIndexedDBWrite { store ->
        store.index("roomId")
            .openCursor(IDBValidKey(roomId.full))
            .onsuccess = EventHandler { event ->
                val cursor = event.target.result ?: return@EventHandler
                store.delete(cursor.primaryKey)
                cursor.`continue`()
            }
    }
}