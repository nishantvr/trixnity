package net.folivo.trixnity.crypto.core

import java.security.Key
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

actual suspend fun ByteArray.encryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    val keySpec: Key = SecretKeySpec(key, "AES")
    val gcmSpec = GCMParameterSpec(128, initialisationVector)

    cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec)
    return cipher.doFinal(this)
}

actual suspend fun ByteArray.decryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    val cipher: Cipher = Cipher.getInstance("AES/GCM/NoPadding")
    try {
        val keySpec: Key = SecretKeySpec(key, "AES")
        val gcmSpec = GCMParameterSpec(128, initialisationVector)

        cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec)
        return cipher.doFinal(this)
    } catch (exception: Exception) {
        throw AesDecryptionException(exception)
    }
}