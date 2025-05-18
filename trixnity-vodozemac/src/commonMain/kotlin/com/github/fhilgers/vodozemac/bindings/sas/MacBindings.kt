@file:Import("vodozemac")

package com.github.fhilgers.vodozemac.bindings.sas

import com.github.fhilgers.vodozemac.ExternalSymbolName
import com.github.fhilgers.vodozemac.Import
import com.github.fhilgers.vodozemac.InitHook
import com.github.fhilgers.vodozemac.ModuleImport
import com.github.fhilgers.vodozemac.utils.InteropPointer
import com.github.fhilgers.vodozemac.utils.NativePointer

internal object MacBindings {

    init {
        InitHook()
    }

    fun free(mac: NativePointer) = vodozemac_sas_mac_free(mac)

    fun asBytes(mac: NativePointer, out: InteropPointer) = vodozemac_sas_mac_as_bytes(mac, out)

    fun fromSlice(bytes: InteropPointer): NativePointer = vodozemac_sas_mac_from_slice(bytes)
}

@ModuleImport("vodozemac", "vodozemac_sas_mac_free")
@ExternalSymbolName("vodozemac_sas_mac_free")
private external fun vodozemac_sas_mac_free(mac: NativePointer)

@ModuleImport("vodozemac", "vodozemac_sas_mac_as_bytes")
@ExternalSymbolName("vodozemac_sas_mac_as_bytes")
private external fun vodozemac_sas_mac_as_bytes(
    mac: NativePointer,
    bytes_out: InteropPointer // must be 32 bytes
)

@ModuleImport("vodozemac", "vodozemac_sas_mac_from_slice")
@ExternalSymbolName("vodozemac_sas_mac_from_slice")
private external fun vodozemac_sas_mac_from_slice(
    bytes: InteropPointer // must be 32 bytes
): NativePointer
