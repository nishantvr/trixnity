package net.folivo.trixnity.client.room.outbox

import net.folivo.trixnity.core.model.events.MessageEventContent
import kotlin.reflect.KClass

data class OutboxMessageMediaUploaderMapping<C : MessageEventContent>(
    val kClass: KClass<C>,
    val uploader: UploadAndTransformMessageEventContent<C>
)