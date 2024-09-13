package net.folivo.trixnity.client.media

import net.folivo.trixnity.client.store.Store
import net.folivo.trixnity.utils.ByteArrayFlow

interface MediaStore : Store {
    suspend fun addMedia(id: String, content: ByteArrayFlow)

    suspend fun getMedia(id: String): ByteArrayFlow?

    suspend fun deleteMedia(id: String)

    suspend fun changeMediaId(oldId: String, newId: String)
}

// FIXME
//  - delete media when message sending cancelled
//  - delete media when room deleted
//  - delete media when redacted
//  - delete media when user changed avatar
//  - delete media when room changed avatar
//  - MediaStore: id instead of uri?
