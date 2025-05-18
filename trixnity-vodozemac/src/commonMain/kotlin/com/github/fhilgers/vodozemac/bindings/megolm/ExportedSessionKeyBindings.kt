@file:Import("vodozemac")

package com.github.fhilgers.vodozemac.bindings.megolm

import com.github.fhilgers.vodozemac.ExternalSymbolName
import com.github.fhilgers.vodozemac.Import
import com.github.fhilgers.vodozemac.InitHook
import com.github.fhilgers.vodozemac.ModuleImport
import com.github.fhilgers.vodozemac.utils.InteropPointer
import com.github.fhilgers.vodozemac.utils.NativePointer

internal object ExportedSessionKeyBindings {
    init {
        InitHook()
    }

    fun free(sessionKey: NativePointer) = vodozemac_megolm_exported_session_key_free(sessionKey)

    fun toBytes(result: InteropPointer, sessionKey: NativePointer) =
        vodozemac_megolm_exported_session_key_to_bytes(result, sessionKey)

    fun fromBytes(result: InteropPointer, bytes: InteropPointer, bytesSize: Int) =
        vodozemac_megolm_exported_session_key_from_bytes(result, bytes, bytesSize)
}

@ModuleImport("vodozemac", "vodozemac_megolm_exported_session_key_free")
@ExternalSymbolName("vodozemac_megolm_exported_session_key_free")
private external fun vodozemac_megolm_exported_session_key_free(session_key: NativePointer)

@ModuleImport("vodozemac", "vodozemac_megolm_exported_session_key_to_bytes")
@ExternalSymbolName("vodozemac_megolm_exported_session_key_to_bytes")
private external fun vodozemac_megolm_exported_session_key_to_bytes(
    result: InteropPointer,
    session_key: NativePointer
)

@ModuleImport("vodozemac", "vodozemac_megolm_exported_session_key_from_bytes")
@ExternalSymbolName("vodozemac_megolm_exported_session_key_from_bytes")
private external fun vodozemac_megolm_exported_session_key_from_bytes(
    result: InteropPointer,
    bytes: InteropPointer,
    bytes_size: Int
)
