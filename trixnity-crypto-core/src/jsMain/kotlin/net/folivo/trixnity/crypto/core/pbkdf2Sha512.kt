@file:OptIn(ExperimentalWasmJsInterop::class)

package net.folivo.trixnity.crypto.core

import io.ktor.util.PlatformUtils
import js.array.jsArrayOf
import js.buffer.toByteArray
import js.objects.unsafeJso
import js.typedarrays.toByteArray
import js.typedarrays.toUint8Array
import pbkdf2
import web.crypto.Algorithm
import web.crypto.KeyFormat
import web.crypto.KeyUsage
import web.crypto.Pbkdf2Params
import web.crypto.crypto
import web.crypto.deriveBits
import web.crypto.importKey
import web.crypto.raw
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.toJsNumber
import kotlin.js.toJsString

actual suspend fun generatePbkdf2Sha512(
    password: String,
    salt: ByteArray,
    iterationCount: Int,
    keyBitLength: Int
): ByteArray {
    return if (PlatformUtils.IS_BROWSER) {
        crypto.subtle.deriveBits(
            unsafeJso<Pbkdf2Params> {
                this.name = "PBKDF2"
                this.salt = salt.toUint8Array()
                this.iterations = iterationCount
                this.hash = "SHA-512".toJsString()
            },
            crypto.subtle.importKey(
                KeyFormat.raw,
                password.encodeToByteArray().toUint8Array(),
                unsafeJso<Algorithm> {
                    this.name = "PBKDF2"
                },
                false,
                jsArrayOf(KeyUsage.deriveBits)
            ),
            keyBitLength,
        ).toByteArray()
    } else {
        suspendCoroutine { continuation ->
            pbkdf2(
                password = password,
                salt = salt.toUint8Array(),
                iterations = iterationCount.toJsNumber(),
                keylen = (keyBitLength / 8).toJsNumber(),
                digest = "sha512"
            ) { err, key ->
                if (err != null) continuation.resumeWithException(Exception(err.message))
                continuation.resume(key.toByteArray())
            }
        }
    }
}