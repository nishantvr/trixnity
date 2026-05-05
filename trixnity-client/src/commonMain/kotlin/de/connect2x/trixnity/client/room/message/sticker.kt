package de.connect2x.trixnity.client.room.message

import de.connect2x.trixnity.core.model.events.m.room.ImageInfo
import de.connect2x.trixnity.core.model.events.m.room.RoomMessageEventContent
import de.connect2x.trixnity.utils.ByteArrayFlow
import io.ktor.http.ContentType
import kotlinx.coroutines.flow.first

suspend fun MessageBuilder.sticker(
    body: String,
    stickerImage: ByteArrayFlow,
    type: ContentType? = null,
    size: Long? = null,
    height: Int? = null,
    width: Int? = null
) {
    val isEncryptedRoom = roomService.getById(roomId).first()?.encrypted == true
    lateinit var imageUrl: String
    lateinit var imageInfo: ImageInfo
    if (isEncryptedRoom) {
        imageUrl = mediaService.prepareUploadEncryptedMedia(stickerImage).url
        imageInfo = ImageInfo(
            height = height,
            width = width,
            mimeType = type?.toString(),
            size = size
        )
    } else {
        imageUrl = mediaService.prepareUploadMedia(stickerImage, type)
        imageInfo = ImageInfo(
            height = height,
            width = width,
            mimeType = type?.toString(),
            size = size
        )
    }

    roomMessageBuilder(body, null, null) {
        RoomMessageEventContent.FileBased.Sticker(
            body = body,
            url = imageUrl,
            info = imageInfo
        )
    }
}
