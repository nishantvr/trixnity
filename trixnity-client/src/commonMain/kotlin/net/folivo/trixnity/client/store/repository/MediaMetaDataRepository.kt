package net.folivo.trixnity.client.store.repository

import net.folivo.trixnity.client.store.MediaMetaData
import net.folivo.trixnity.core.model.RoomId

interface MediaMetaDataRepository {
    suspend fun saveAll(mediaMetaData: List<MediaMetaData>)
    suspend fun getByMxcUri(uri: String): List<MediaMetaData>
    suspend fun getByRoomId(roomId: RoomId): List<MediaMetaData>
    suspend fun delete(mediaMetaData: MediaMetaData)
    suspend fun deleteByMxcUri(uri: String)
    suspend fun deleteAll(mediaMetaData: List<MediaMetaData>)
    suspend fun deleteAll()
}