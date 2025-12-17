package net.folivo.trixnity.crypto.core

import io.ktor.util.*
import js.core.JsPrimitives.toKotlinUByte
import js.typedarrays.toUint8Array
import randomFillSync
import web.crypto.crypto

actual fun fillRandomBytes(array: ByteArray) {
    val randomArray = if (PlatformUtils.IS_BROWSER) {
        crypto.getRandomValues(array.toUint8Array())
    } else {
        randomFillSync(array.toUint8Array())
    }

    repeat(randomArray.length) { i ->
        array[i] = randomArray[i].toKotlinUByte().toByte()
    }
}
