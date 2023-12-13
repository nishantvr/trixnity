package net.folivo.trixnity.crypto.core

import createCipheriv
import createDecipheriv
import crypto
import io.ktor.util.*
import kotlinx.coroutines.await
import kotlin.js.json

actual suspend fun ByteArray.encryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    return if (PlatformUtils.IS_BROWSER) {
        val crypto = crypto.subtle
        val aesKey = crypto.importKey(
            "raw",
            key.toInt8Array().buffer,
            json("name" to "AES-GCM"),
            false,
            arrayOf("encrypt", "decrypt"),
        ).await()
        crypto.encrypt(
            json(
                "name" to "AES-GCM",
                "iv" to initialisationVector.toInt8Array().buffer,
                "tagLength" to 128,
            ),
            aesKey,
            this.toInt8Array().buffer,
        ).await().toByteArray()
    } else {
        val cipher =
            createCipheriv("aes-256-gcm", key.toInt8Array(), initialisationVector.toInt8Array())
        cipher.update(this.toInt8Array()).toByteArray() +
                cipher.final().toByteArray() +
                cipher.getAuthTag().toByteArray()
    }
}

actual suspend fun ByteArray.decryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    return if (PlatformUtils.IS_BROWSER) {
        try {
            val crypto = crypto.subtle
            val aesKey = crypto.importKey(
                "raw",
                key.toInt8Array().buffer,
                json("name" to "AES-GCM"),
                false,
                arrayOf("encrypt", "decrypt"),
            ).await()
            crypto.decrypt(
                json(
                    "name" to "AES-GCM",
                    "iv" to initialisationVector.toInt8Array().buffer,
                    "tagLength" to 128,
                ),
                aesKey,
                this.toInt8Array().buffer,
            ).await().toByteArray()
        } catch (exception: Throwable) {
            throw AesDecryptionException(exception)
        }
    } else {
        try {
            val data = this.dropLast(16).toByteArray()
            val authTag = this.takeLast(16).toByteArray()
            val decipher =
                createDecipheriv("aes-256-gcm", key.toInt8Array(), initialisationVector.toInt8Array())
            decipher.setAuthTag(authTag.toInt8Array())
            decipher.update(data.toInt8Array()).toByteArray() +
                    decipher.final().toByteArray()
        } catch (exception: Throwable) {
            throw AesDecryptionException(exception)
        }
    }
}