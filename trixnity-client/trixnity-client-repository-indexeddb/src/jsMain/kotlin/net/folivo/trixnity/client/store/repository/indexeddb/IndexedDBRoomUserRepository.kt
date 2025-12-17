package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.store.RoomUser
import net.folivo.trixnity.client.store.repository.RoomUserRepository
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.UserId
import web.events.EventHandler
import web.idb.IDBDatabase

@Serializable
internal class IndexedDBRoomUser(
    val roomId: String,
    val userId: String,
    val value: RoomUser,
)

internal class IndexedDBRoomUserRepository(
    json: Json
) : RoomUserRepository,
    IndexedDBMapRepository<RoomId, UserId, RoomUser, IndexedDBRoomUser>(
        objectStoreName = objectStoreName,
        firstKeyIndexName = "roomId",
        firstKeySerializer = { arrayOf(it.full) },
        secondKeySerializer = { arrayOf(it.full) },
        secondKeyDestructor = { UserId(it.userId) },
        mapToRepresentation = { k1, k2, v -> IndexedDBRoomUser(k1.full, k2.full, v) },
        mapFromRepresentation = { it.value },
        representationSerializer = IndexedDBRoomUser.serializer(),
        json = json,
    ) {
    companion object {
        const val objectStoreName = "room_user"
        fun migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 1)
                createIndexedDBTwoDimensionsStoreRepository(
                    database = database,
                    objectStoreName = objectStoreName,
                    keyPath = jsStringArrayOf("roomId", "userId"),
                    firstKeyIndexName = "roomId",
                    firstKeyIndexKeyPath = jsStringArrayOf("roomId"),
                )
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId): Unit = withIndexedDBWrite { store ->
        store.index(firstKeyIndexName)
            .openCursor(IDBValidKey(roomId.full))
            .onsuccess = EventHandler { event ->
                val cursor = event.target.result ?: return@EventHandler
                store.delete(cursor.primaryKey)
            cursor.`continue`()
            }
    }
}