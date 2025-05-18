package com.github.fhilgers.vodozemac.megolm

import com.github.fhilgers.vodozemac.UnpaddedBase64
import com.github.fhilgers.vodozemac.VodozemacException
import com.github.fhilgers.vodozemac.bindings.megolm.ExportedSessionKeyBindings
import com.github.fhilgers.vodozemac.toByteArray
import com.github.fhilgers.vodozemac.utils.*
import com.github.fhilgers.vodozemac.utils.interopScope
import com.github.fhilgers.vodozemac.utils.withResult

class ExportedSessionKey internal constructor(ptr: NativePointer) :
    Managed(ptr, ExportedSessionKeyBindings::free) {

    val bytes: ByteArray
        get() = managedReachableScope {
            val (ptr, size) =
                withResult(NativePointerArray(2)) { ExportedSessionKeyBindings.toBytes(it, ptr) }

            ptr.toByteArray(size.intValue)
        }

    val base64: String
        get() = UnpaddedBase64.encode(bytes)

    companion object {
        operator fun invoke(bytes: ByteArray): ExportedSessionKey = interopScope {
            val (tag, ptrOrErr, errSize) =
                withResult(NativePointerArray(3)) {
                    ExportedSessionKeyBindings.fromBytes(it, bytes.toInterop(), bytes.size)
                }

            if (tag.intValue != 0)
                throw VodozemacException(ptrOrErr.toByteArray(errSize.intValue).decodeToString())

            ExportedSessionKey(ptrOrErr)
        }

        operator fun invoke(base64: String): ExportedSessionKey =
            ExportedSessionKey(UnpaddedBase64.decode(base64))
    }
}
