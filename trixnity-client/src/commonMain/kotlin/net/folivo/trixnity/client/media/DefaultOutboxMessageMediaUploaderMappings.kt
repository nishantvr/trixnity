package net.folivo.trixnity.client.media

import net.folivo.trixnity.core.model.events.m.room.RoomMessageEventContent

val DefaultOutboxMessageMediaUploaderMappings = createOutboxMessageMediaUploaderMappings {
    of<RoomMessageEventContent.FileBased.File>(::fileRoomMessageEventContentMediaUploader)
    of<RoomMessageEventContent.FileBased.Image>(::imageRoomMessageEventContentMediaUploader)
    of<RoomMessageEventContent.FileBased.Video>(::videoRoomMessageEventContentMediaUploader)
    of<RoomMessageEventContent.FileBased.Audio>(::audioRoomMessageEventContentMediaUploader)
}