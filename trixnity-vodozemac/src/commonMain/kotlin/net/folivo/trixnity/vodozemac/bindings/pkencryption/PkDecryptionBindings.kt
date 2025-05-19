@file:Import("vodozemac")

package net.folivo.trixnity.vodozemac.bindings.pkencryption

import net.folivo.trixnity.vodozemac.ExternalSymbolName
import net.folivo.trixnity.vodozemac.Import
import net.folivo.trixnity.vodozemac.InitHook
import net.folivo.trixnity.vodozemac.ModuleImport
import net.folivo.trixnity.vodozemac.utils.InteropPointer
import net.folivo.trixnity.vodozemac.utils.NativePointer

internal object PkDecryptionBindings {
    init {
        InitHook()
    }

    fun new(): NativePointer = vodozemac_pk_decryption_new()

    fun fromKey(key: NativePointer): NativePointer = vodozemac_pk_decryption_from_key(key)

    fun secretKey(pk: NativePointer): NativePointer = vodozemac_pk_decryption_secret_key(pk)

    fun publicKey(pk: NativePointer): NativePointer = vodozemac_pk_decryption_public_key(pk)

    fun decrypt(
        result: InteropPointer,
        pk: NativePointer,
        ciphertext: InteropPointer,
        ciphertext_size: Int,
        mac: InteropPointer,
        mac_size: Int,
        ephemeral_key: NativePointer
    ) =
        vodozemac_pk_decryption_decrypt(
            result, pk, ciphertext, ciphertext_size, mac, mac_size, ephemeral_key)

    fun free(pk: NativePointer) = vodozemac_pk_decryption_free(pk)
}

@ModuleImport("vodozemac", "vodozemac_pk_decryption_new")
@ExternalSymbolName("vodozemac_pk_decryption_new")
private external fun vodozemac_pk_decryption_new(): NativePointer

@ModuleImport("vodozemac", "vodozemac_pk_decryption_from_key")
@ExternalSymbolName("vodozemac_pk_decryption_from_key")
private external fun vodozemac_pk_decryption_from_key(key: NativePointer): NativePointer

@ModuleImport("vodozemac", "vodozemac_pk_decryption_secret_key")
@ExternalSymbolName("vodozemac_pk_decryption_secret_key")
private external fun vodozemac_pk_decryption_secret_key(pk: NativePointer): NativePointer

@ModuleImport("vodozemac", "vodozemac_pk_decryption_public_key")
@ExternalSymbolName("vodozemac_pk_decryption_public_key")
private external fun vodozemac_pk_decryption_public_key(pk: NativePointer): NativePointer

@ModuleImport("vodozemac", "vodozemac_pk_decryption_decrypt")
@ExternalSymbolName("vodozemac_pk_decryption_decrypt")
private external fun vodozemac_pk_decryption_decrypt(
    result: InteropPointer,
    pk: NativePointer,
    ciphertext: InteropPointer,
    ciphertext_size: Int,
    mac: InteropPointer,
    mac_size: Int,
    ephemeral_key: NativePointer
)

@ModuleImport("vodozemac", "vodozemac_pk_decryption_free")
@ExternalSymbolName("vodozemac_pk_decryption_free")
private external fun vodozemac_pk_decryption_free(pk: NativePointer)
