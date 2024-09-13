package net.folivo.trixnity.client.media

val DefaultMediaTrackerMappings = createMediaTrackerMappings {
    of(AvatarMediaTracker)
    of(MemberMediaTracker)
    of(FileBasedMessageMediaTracker)
}