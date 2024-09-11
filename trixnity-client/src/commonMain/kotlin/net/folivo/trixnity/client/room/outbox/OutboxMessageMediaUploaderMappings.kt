package net.folivo.trixnity.client.room.outbox

import io.ktor.util.reflect.*
import net.folivo.trixnity.core.model.events.MessageEventContent

data class OutboxMessageMediaUploaderMappings(val mappings: List<OutboxMessageMediaUploaderMapping<*>>)

suspend fun OutboxMessageMediaUploaderMappings.uploadAndTransform(
    content: MessageEventContent,
    upload: suspend (cacheUri: String) -> String
): MessageEventContent {
    val foundMapping = mappings.find { content.instanceOf(it.kClass) }
    val uploader = if (foundMapping != null) {
        @Suppress("UNCHECKED_CAST")
        (foundMapping as OutboxMessageMediaUploaderMapping<MessageEventContent>).uploader
    } else FallbackOutboxMessageMediaUploaderMapping.uploader
    return uploader(content, upload)
}

operator fun OutboxMessageMediaUploaderMappings.plus(other: OutboxMessageMediaUploaderMappings) =
    OutboxMessageMediaUploaderMappings(this.mappings + other.mappings)

operator fun OutboxMessageMediaUploaderMappings.plus(other: OutboxMessageMediaUploaderMapping<*>) =
    OutboxMessageMediaUploaderMappings(this.mappings + other)

class OutboxMessageMediaUploaderMappingsBuilder {
    val mappings = mutableListOf<OutboxMessageMediaUploaderMapping<*>>()
    inline fun <reified C : MessageEventContent> of(
        uploader: UploadAndTransformMessageEventContent<C>
    ) {
        mappings.add(OutboxMessageMediaUploaderMapping(C::class, uploader))
    }
}

fun createOutboxMessageMediaUploaderMappings(builder: OutboxMessageMediaUploaderMappingsBuilder.() -> Unit): OutboxMessageMediaUploaderMappings =
    OutboxMessageMediaUploaderMappings(
        OutboxMessageMediaUploaderMappingsBuilder().apply(builder).mappings.toList()
    )
