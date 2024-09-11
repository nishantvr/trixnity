package net.folivo.trixnity.client.room.outbox

val DefaultOutboxMessageMediaUploaderMappings = createOutboxMessageMediaUploaderMappings {
    of(fileRoomMessageEventContentMediaUploader)
    of(imageRoomMessageEventContentMediaUploader)
    of(videoRoomMessageEventContentMediaUploader)
    of(audioRoomMessageEventContentMediaUploader)
}