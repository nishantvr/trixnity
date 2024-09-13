package net.folivo.trixnity.client.media

import net.folivo.trixnity.client.store.MediaMetaData
import net.folivo.trixnity.core.model.events.ClientEvent
import net.folivo.trixnity.core.model.events.MessageEventContent
import net.folivo.trixnity.core.model.events.StateEventContent
import net.folivo.trixnity.core.model.events.m.room.AvatarEventContent
import net.folivo.trixnity.core.model.events.m.room.MemberEventContent
import net.folivo.trixnity.core.model.events.m.room.RoomMessageEventContent
import kotlin.reflect.KClass

private fun toMediaMetaData(mxcUri: String, event: ClientEvent.RoomEvent<*>) =
    MediaMetaData(mxcUri, event.roomId, null, event.id)

abstract class StateBasedMediaTracker<C : StateEventContent>(
    private val cKlass: KClass<C>,
) : MediaTracker<C> {
    protected abstract fun C.extractUris(): List<String>

    override suspend fun invoke(
        event: ClientEvent.RoomEvent<C>,
        previousEvent: ClientEvent.RoomEvent<C>?,
        isRedaction: Boolean
    ): MediaTrackerResult {
        val content = event.content
        return if (isRedaction) {
            MediaTrackerResult(
                add = emptyList(),
                delete = content.extractUris().map { toMediaMetaData(it, event) }
            )
        } else {
            MediaTrackerResult(
                add = content.extractUris().map { toMediaMetaData(it, event) },
                delete = previousEvent?.content?.extractUris()?.map { toMediaMetaData(it, previousEvent) }.orEmpty()
            )
        }
    }
}

abstract class MessageBasedMediaTracker<C : MessageEventContent> : MediaTracker<C> {
    protected abstract fun C.extractUris(): List<String>

    override suspend fun invoke(
        event: ClientEvent.RoomEvent<C>,
        previousEvent: ClientEvent.RoomEvent<C>?,
        isRedaction: Boolean
    ): MediaTrackerResult {
        val content = event.content
        return if (isRedaction) {
            MediaTrackerResult(
                add = emptyList(),
                delete = content.extractUris().map { toMediaMetaData(it, event) },
            )
        } else {
            MediaTrackerResult(
                add = content.extractUris().map { toMediaMetaData(it, event) },
                delete = emptyList(),
            )
        }
    }
}

object AvatarMediaTracker : StateBasedMediaTracker<AvatarEventContent>(AvatarEventContent::class) {
    override fun AvatarEventContent.extractUris(): List<String> =
        listOfNotNull(url, info?.thumbnailUrl, info?.thumbnailFile?.url)
}

object MemberMediaTracker : StateBasedMediaTracker<MemberEventContent>(MemberEventContent::class) {
    override fun MemberEventContent.extractUris(): List<String> =
        listOfNotNull(avatarUrl)
}


object FileBasedMessageMediaTracker : MessageBasedMediaTracker<RoomMessageEventContent.FileBased>() {
    override fun RoomMessageEventContent.FileBased.extractUris(): List<String> =
        when (this) {
            is RoomMessageEventContent.FileBased.Audio -> listOfNotNull(url, file?.url)
            is RoomMessageEventContent.FileBased.File -> listOfNotNull(url, file?.url)
            is RoomMessageEventContent.FileBased.Image ->
                listOfNotNull(url, file?.url, info?.thumbnailUrl, info?.thumbnailFile?.url)

            is RoomMessageEventContent.FileBased.Video ->
                listOfNotNull(url, file?.url, info?.thumbnailUrl, info?.thumbnailFile?.url)
        }
}