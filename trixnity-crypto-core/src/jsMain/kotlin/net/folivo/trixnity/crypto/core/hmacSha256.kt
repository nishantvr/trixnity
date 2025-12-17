@file:OptIn(ExperimentalWasmJsInterop::class)

package net.folivo.trixnity.crypto.core

import createHmac
import io.ktor.util.*
import js.array.jsArrayOf
import js.buffer.toByteArray
import js.objects.unsafeJso
import js.typedarrays.Uint8Array
import js.typedarrays.toByteArray
import js.typedarrays.toUint8Array
import web.crypto.Algorithm
import web.crypto.HmacImportParams
import web.crypto.KeyFormat
import web.crypto.KeyUsage
import web.crypto.crypto
import web.crypto.importKey
import web.crypto.raw
import web.crypto.sign
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.toJsString

actual suspend fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray {
    return if (PlatformUtils.IS_BROWSER) {
        crypto.subtle.sign(
            unsafeJso<Algorithm> {
                this.name = "HMAC"
            },
            crypto.subtle.importKey(
                KeyFormat.raw,
                key.toUint8Array(),
                unsafeJso<HmacImportParams> {
                    name = "HMAC"
                    hash = "SHA-256".toJsString()
                },
                false,
                jsArrayOf(KeyUsage.sign)
            ),
            data.toUint8Array(),
        ).toByteArray()
    } else {
        val hmac = createHmac(algorithm = "sha256", key = key.toUint8Array())
        hmac.update(data.toUint8Array())
        Uint8Array(hmac.digest()).toByteArray()
    }
}