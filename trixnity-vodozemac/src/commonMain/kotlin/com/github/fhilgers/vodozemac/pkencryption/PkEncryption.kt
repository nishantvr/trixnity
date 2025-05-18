package com.github.fhilgers.vodozemac.pkencryption

import com.github.fhilgers.vodozemac.Curve25519PublicKey
import com.github.fhilgers.vodozemac.bindings.pkencryption.PkEncryptionBindings
import com.github.fhilgers.vodozemac.toByteArray
import com.github.fhilgers.vodozemac.utils.*

class PkEncryption internal constructor(ptr: NativePointer) :
    Managed(ptr, PkEncryptionBindings::free) {

    private fun <T : PkEncryptionMessage> encryptRaw(
        bytes: ByteArray,
        construct: (ByteArray, ByteArray, Curve25519PublicKey) -> T
    ): T = managedReachableScope {
        val result =
            withResult(NativePointerArray(5)) {
                PkEncryptionBindings.encrypt(it, ptr, bytes.toInterop(), bytes.size)
            }
        val ciphertext = result[0].toByteArray(result[1].intValue)
        val mac = result[2].toByteArray(result[3].intValue)
        val ephemeralKey = Curve25519PublicKey(result[4])

        construct(ciphertext, mac, ephemeralKey)
    }

    fun encrypt(plaintext: ByteArray): PkEncryptionMessage.Bytes =
        encryptRaw(plaintext, PkEncryptionMessage::Bytes)

    fun encrypt(plaintext: String): PkEncryptionMessage.Text =
        encryptRaw(plaintext.encodeToByteArray(), PkEncryptionMessage::Text)

    companion object {
        operator fun invoke(publicKey: Curve25519PublicKey): PkEncryption =
            PkEncryption(PkEncryptionBindings.fromKey(publicKey.ptr))
    }
}
