@file:Import("vodozemac")

package com.github.fhilgers.vodozemac.bindings.sas

import com.github.fhilgers.vodozemac.ExternalSymbolName
import com.github.fhilgers.vodozemac.Import
import com.github.fhilgers.vodozemac.InitHook
import com.github.fhilgers.vodozemac.ModuleImport
import com.github.fhilgers.vodozemac.utils.NativePointer

internal object SasBindings {

    init {
        InitHook()
    }

    fun new(): NativePointer = vodozemac_sas_sas_new()

    fun publicKey(sas: NativePointer): NativePointer = vodozemac_sas_sas_public_key(sas)

    fun diffieHellman(sas: NativePointer, theirPublicKey: NativePointer): NativePointer =
        vodozemac_sas_sas_diffie_hellman(sas, theirPublicKey)

    fun free(sas: NativePointer) = vodozemac_sas_sas_free(sas)
}

@ModuleImport("vodozemac", "vodozemac_sas_sas_new")
@ExternalSymbolName("vodozemac_sas_sas_new")
private external fun vodozemac_sas_sas_new(): NativePointer

@ModuleImport("vodozemac", "vodozemac_sas_sas_public_key")
@ExternalSymbolName("vodozemac_sas_sas_public_key")
private external fun vodozemac_sas_sas_public_key(sas: NativePointer): NativePointer

@ModuleImport("vodozemac", "vodozemac_sas_sas_diffie_hellman")
@ExternalSymbolName("vodozemac_sas_sas_diffie_hellman")
private external fun vodozemac_sas_sas_diffie_hellman(
    sas: NativePointer,
    their_public_key: NativePointer
): NativePointer

@ModuleImport("vodozemac", "vodozemac_sas_sas_free")
@ExternalSymbolName("vodozemac_sas_sas_free")
private external fun vodozemac_sas_sas_free(sas: NativePointer)
