package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.store.RoomUserReceipts
import net.folivo.trixnity.client.store.repository.RoomUserReceiptsRepository
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.idb.utils.KeyPath
import net.folivo.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase

@Serializable
internal class IndexedDBRoomUserReceipts(
    val roomId: String,
    val userId: String,
    val value: RoomUserReceipts,
)

internal class IndexedDBRoomUserReceiptsRepository(
    json: Json
) : RoomUserReceiptsRepository,
    IndexedDBMapRepository<RoomId, UserId, RoomUserReceipts, IndexedDBRoomUserReceipts>(
        objectStoreName = objectStoreName,
        firstKeyIndexName = "roomId",
        firstKeySerializer = { arrayOf(it.full) },
        secondKeySerializer = { arrayOf(it.full) },
        secondKeyDestructor = { UserId(it.userId) },
        mapToRepresentation = { k1, k2, v -> IndexedDBRoomUserReceipts(k1.full, k2.full, v) },
        mapFromRepresentation = { it.value },
        representationSerializer = IndexedDBRoomUserReceipts.serializer(),
        json = json,
    ) {
    companion object {
        const val objectStoreName = "room_user_receipts"
        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 2)
                createIndexedDBTwoDimensionsStoreRepository(
                    database = database,
                    objectStoreName = objectStoreName,
                    keyPath = KeyPath.Multiple("roomId", "userId"),
                    firstKeyIndexName = "roomId",
                    firstKeyIndexKeyPath = KeyPath.Single("roomId"),
                )
        }
    }

    override suspend fun deleteByRoomId(roomId: RoomId): Unit = withIndexedDBWrite { store ->
        store.index(firstKeyIndexName).openCursor(keyOf(roomId.full))
            .collect {
                store.delete(it.primaryKey)
            }
    }
}