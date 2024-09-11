package net.folivo.trixnity.client.room.outbox

import net.folivo.trixnity.core.model.events.m.room.RoomMessageEventContent.FileBased.*

// TODO test

val fileRoomMessageEventContentMediaUploader = UploadAndTransformMessageEventContent<File> { content, upload ->
    val encryptedContentUrl = content.file?.url
    val contentUrl = content.url
    if (encryptedContentUrl != null) {
        val thumbnailMxcUri = content.info?.thumbnailFile?.url?.let { upload(it) }
        val mxcUri = upload(encryptedContentUrl)
        content.copy(
            file = content.file?.copy(url = mxcUri),
            info = content.info?.copy(thumbnailFile = thumbnailMxcUri?.let {
                content.info?.thumbnailFile?.copy(
                    url = it
                )
            })
        )
    } else if (contentUrl != null) {
        val thumbnailMxcUri = content.info?.thumbnailUrl?.let { upload(it) }
        val mxcUri = upload(contentUrl)
        content.copy(
            url = mxcUri,
            info = content.info?.copy(thumbnailUrl = thumbnailMxcUri)
        )
    } else content
}

val imageRoomMessageEventContentMediaUploader = UploadAndTransformMessageEventContent<Image> { content, upload ->
    val encryptedContentUrl = content.file?.url
    val contentUrl = content.url
    if (encryptedContentUrl != null) {
        val thumbnailMxcUri = content.info?.thumbnailFile?.url?.let { upload(it) }
        val mxcUri = upload(encryptedContentUrl)
        content.copy(
            file = content.file?.copy(url = mxcUri),
            info = content.info?.copy(thumbnailFile = thumbnailMxcUri?.let {
                content.info?.thumbnailFile?.copy(
                    url = it
                )
            })
        )
    } else if (contentUrl != null) {
        val thumbnailMxcUri = content.info?.thumbnailUrl?.let { upload(it) }
        val mxcUri = upload(contentUrl)
        content.copy(
            url = mxcUri,
            info = content.info?.copy(thumbnailUrl = thumbnailMxcUri)
        )
    } else content
}

val videoRoomMessageEventContentMediaUploader = UploadAndTransformMessageEventContent<Video> { content, upload ->
    val encryptedContentUrl = content.file?.url
    val contentUrl = content.url
    if (encryptedContentUrl != null) {
        val thumbnailMxcUri = content.info?.thumbnailFile?.url?.let { upload(it) }
        val mxcUri = upload(encryptedContentUrl)
        content.copy(
            file = content.file?.copy(url = mxcUri),
            info = content.info?.copy(thumbnailFile = thumbnailMxcUri?.let {
                content.info?.thumbnailFile?.copy(
                    url = it
                )
            })
        )
    } else if (contentUrl != null) {
        val thumbnailMxcUri = content.info?.thumbnailUrl?.let { upload(it) }
        val mxcUri = upload(contentUrl)
        content.copy(
            url = mxcUri,
            info = content.info?.copy(thumbnailUrl = thumbnailMxcUri)
        )
    } else content
}

val audioRoomMessageEventContentMediaUploader = UploadAndTransformMessageEventContent<Audio> { content, upload ->
    val encryptedContentUrl = content.file?.url
    val contentUrl = content.url
    if (encryptedContentUrl != null) {
        val mxcUri = upload(encryptedContentUrl)
        content.copy(file = content.file?.copy(url = mxcUri))
    } else if (contentUrl != null) {
        val mxcUri = upload(contentUrl)
        content.copy(url = mxcUri)
    } else content
}