package com.github.fhilgers.vodozemac.sas

import com.github.fhilgers.vodozemac.UnpaddedBase64
import com.github.fhilgers.vodozemac.bindings.sas.MacBindings
import com.github.fhilgers.vodozemac.utils.*
import com.github.fhilgers.vodozemac.utils.interopScope
import com.github.fhilgers.vodozemac.utils.managedReachableScope
import com.github.fhilgers.vodozemac.utils.withResult

class Mac internal constructor(ptr: NativePointer) : Managed(ptr, MacBindings::free) {

    val bytes: ByteArray
        get() = managedReachableScope { withResult(ByteArray(32)) { MacBindings.asBytes(ptr, it) } }

    val base64: String
        get() = UnpaddedBase64.encode(bytes)

    companion object {
        operator fun invoke(bytes: ByteArray): Mac = interopScope {
            require(bytes.size == 32)
            Mac(MacBindings.fromSlice(bytes.toInterop()))
        }

        operator fun invoke(base64: String): Mac = this(UnpaddedBase64.decode(base64))
    }
}
