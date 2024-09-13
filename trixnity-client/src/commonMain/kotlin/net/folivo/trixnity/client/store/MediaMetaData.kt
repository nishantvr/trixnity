package net.folivo.trixnity.client.store

import kotlinx.serialization.Serializable
import net.folivo.trixnity.clientserverapi.model.media.ThumbnailResizingMethod
import net.folivo.trixnity.clientserverapi.model.media.ThumbnailResizingMethod.CROP
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.UserId

@Serializable
data class MediaMetaData(
    val mxcUri: String,
    val roomId: RoomId?,
    val userId: UserId?,
    val eventId: EventId?,
    val thumbnailData: ThumbnailData? = null,
) {
    @Serializable
    data class ThumbnailData(
        val width: Long,
        val height: Long,
        val method: ThumbnailResizingMethod = CROP,
    )
}
