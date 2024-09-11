package net.folivo.trixnity.client.room.outbox

import net.folivo.trixnity.core.model.events.MessageEventContent

fun interface UploadAndTransformMessageEventContent<C : MessageEventContent> {
    suspend operator fun invoke(
        content: C,
        upload: suspend (cacheUri: String) -> String
    ): C
}