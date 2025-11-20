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

@Serializable(with = OpaqueIdSerializer::class)
data class OpaqueId(val full: String) {
    companion object {
        fun isValid(id: String): Boolean = id.length <= 255 && id.matches(MatrixIdRegex.opaqueId)
    }

    val isValid by lazy { isValid(full) }

    override fun toString() = full
}

object OpaqueIdSerializer : KSerializer<OpaqueId> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("OpaqueIdSerializer", PrimitiveKind.STRING)
    override fun deserialize(decoder: Decoder): OpaqueId = OpaqueId(decoder.decodeString())

    override fun serialize(encoder: Encoder, value: OpaqueId) {
        encoder.encodeString(value.full)
    }
}
