package net.folivo.trixnity.core.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import net.folivo.trixnity.core.MSC4140
import net.folivo.trixnity.core.util.MatrixIdRegex

@MSC4140
@Serializable(with = DelayIdSerializer::class)
data class DelayId(val full: String) {
    companion object {
        fun isValid(id: String): Boolean = id.length <= 255 && id.matches(MatrixIdRegex.delayId)
    }

    val isValid by lazy { isValid(full) }

    override fun toString() = full
}

@OptIn(MSC4140::class)
object DelayIdSerializer : KSerializer<DelayId> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("DelayIdSerializer", PrimitiveKind.STRING)
    override fun deserialize(decoder: Decoder): DelayId = DelayId(decoder.decodeString())

    override fun serialize(encoder: Encoder, value: DelayId) {
        encoder.encodeString(value.full)
    }
}
