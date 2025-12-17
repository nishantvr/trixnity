/*
 * Copyright (C) 2021 Square, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package okio

import js.buffer.ArrayBuffer
import js.core.JsPrimitives.toKotlinUByte
import js.typedarrays.Uint8Array
import js.typedarrays.toUint8Array
import kotlin.js.JsNumber
import kotlin.js.toDouble
import kotlin.js.toInt
import kotlin.js.toJsNumber

internal class NodeJsFileHandle(
    private val fd: JsNumber,
    readWrite: Boolean,
) : FileHandle(readWrite) {
    override fun protectedSize(): Long {
        val stats = fstatSync(fd)
        return stats.size.toDouble().toLong()
    }

    override fun protectedRead(
        fileOffset: Long,
        array: ByteArray,
        arrayOffset: Int,
        byteCount: Int,
    ): Int {
        val buffer = Uint8Array(ArrayBuffer(byteCount))
        val readByteCount = readSync(
            fd = fd,
            buffer = buffer,
            length = byteCount.toDouble().toJsNumber(),
            offset = 0.toJsNumber(),
            position = fileOffset.toDouble().toJsNumber(),
        ).toInt()

        repeat(byteCount) {
            array[it + arrayOffset] = buffer[it].toKotlinUByte().toByte()
        }

        if (readByteCount == 0) return -1

        return readByteCount
    }

    override fun protectedWrite(
        fileOffset: Long,
        array: ByteArray,
        arrayOffset: Int,
        byteCount: Int,
    ) {
        val writtenByteCount = writeSync(
            fd = fd,
            buffer = array,
            offset = arrayOffset.toDouble().toJsNumber(),
            length = byteCount.toDouble().toJsNumber(),
            position = fileOffset.toDouble().toJsNumber(),
        )

        if (writtenByteCount.toInt() != byteCount) {
            throw IOException("expected $byteCount but was $writtenByteCount")
        }
    }

    override fun protectedFlush() {
    }

    override fun protectedResize(size: Long) {
        ftruncateSync(fd, size.toDouble().toJsNumber())
    }

    override fun protectedClose() {
        closeSync(fd)
    }
}
