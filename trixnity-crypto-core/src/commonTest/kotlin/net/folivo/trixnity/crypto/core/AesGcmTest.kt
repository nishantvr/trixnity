package net.folivo.trixnity.crypto.core

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import korlibs.crypto.encoding.hex
import korlibs.crypto.encoding.unhex
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test

class AesGcmTest {
    private val key = ByteArray(32) { (it + 1).toByte() }
    private val initialisationVector = ByteArray(12) { (it + 1).toByte() }

    @Test
    fun shouldEncrypt() = runTest {
        "hello".encodeToByteArray()
            .encryptAes256Gcm(key, initialisationVector).hex shouldBe "c64bc0f15fdd3d884fa4ba8cff4339f2b5e3cf64c2"
    }

    @Test
    fun shouldEncryptEmptyContent() = runTest {
        ByteArray(0).encryptAes256Gcm(key, initialisationVector).hex shouldBe "7737397e14746df371992992a1791250"
    }

    @Test
    fun shouldDecrypt() = runTest {
        "c64bc0f15fdd3d884fa4ba8cff4339f2b5e3cf64c2".unhex.decryptAes256Gcm(key, initialisationVector)
            .decodeToString() shouldBe "hello"
    }

    @Test
    fun shouldEncryptAndDecrypt() = runTest {
        "hello".encodeToByteArray()
            .encryptAes256Gcm(key, initialisationVector)
            .decryptAes256Gcm(key, initialisationVector)
            .decodeToString() shouldBe "hello"
    }

    @Test
    fun shouldDecryptAndHandleManipulatedData() = runTest {
        shouldThrow<AesDecryptionException> {
            "78f0b297b71f8aa3df9479b2f723868198162aa4ca".unhex.decryptAes256Gcm(key, initialisationVector)
        }
    }

    @Test
    fun shouldDecryptAndHandleWrongInfos1() = runTest {
        shouldThrow<AesDecryptionException> {
            ByteArray(0).decryptAes256Gcm(ByteArray(0), ByteArray(12))
        }
    }

    @Test
    fun shouldDecryptAndHandleWrongInfos2() = runTest {
        shouldThrow<AesDecryptionException> {
            Random.Default.nextBytes(ByteArray(1))
                .decryptAes256Gcm(ByteArray(0), Random.Default.nextBytes(ByteArray(12)))
        }
    }

    @Test
    fun shouldDecryptAndHandleWrongInfos3() = runTest {
        shouldThrow<AesDecryptionException> {
            Random.Default.nextBytes(ByteArray(1)).decryptAes256Gcm(
                Random.Default.nextBytes(ByteArray(12)),
                ByteArray(12)
            )
        }
    }
}
