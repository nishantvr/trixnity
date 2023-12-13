package net.folivo.trixnity.crypto.core

import kotlinx.cinterop.*
import platform.CoreCrypto.*
import platform.posix.*

actual suspend fun ByteArray.encryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    return withCCCryptor(kCCEncrypt, key, initialisationVector)
}

actual suspend fun ByteArray.decryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    return try {
        require(key.isNotEmpty()) { "key must not be empty" }
        require(initialisationVector.isNotEmpty()) { "initialisationVector must not be empty" }
        withCCCryptor(kCCDecrypt, key, initialisationVector)
    } catch (error: Throwable) {
        throw AesDecryptionException(error)
    }
}

@OptIn(ExperimentalUnsignedTypes::class)
private fun ByteArray.withCCCryptor(
    operation: CCOperation,
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray =
    memScoped {
        val context = alloc<CCCryptorRefVar>()
        try {
            key.asUByteArray().usePinned { pinnedKey ->
                initialisationVector.asUByteArray().usePinned { pinnedInitialisationVector ->
                    checkError(
                        CCCryptorCreateWithMode(
                            op = operation,
                            mode = kCCModeGCM,
                            alg = kCCAlgorithmAES,
                            options = 0.convert(),
                            key = pinnedKey.addressOf(0),
                            keyLength = key.size.convert(),
                            iv = pinnedInitialisationVector.addressOf(0),
                            tweak = null,
                            tweakLength = 0.convert(),
                            numRounds = 0,
                            padding = 0u,
                            cryptorRef = context.ptr,
                        )
                    )
                }
            }
            val input = this@withCCCryptor
            return input.asUByteArray().usePinned { pinnedInput ->
                memScoped {
                    val predictedOutputLength: Int =
                        CCCryptorGetOutputLength(
                            cryptorRef = context.value,
                            inputLength = input.size.convert(),
                            final = false
                        ).convert()
                    val output = ByteArray(predictedOutputLength)
                    val outputLength = alloc<size_tVar>()
                    output.asUByteArray().usePinned { pinnedOutput ->
                        checkError(
                            CCCryptorUpdate(
                                cryptorRef = context.value,
                                dataIn = pinnedInput.addressOf(0),
                                dataInLength = input.size.convert(),
                                dataOut = pinnedOutput.addressOf(0),
                                dataOutAvailable = output.size.convert(),
                                dataOutMoved = outputLength.ptr,
                            )
                        )
                    }
                    output.wrapSizeTo(outputLength.value.convert())
                }
            } + memScoped {
                val predictedOutputLength: Int =
                    CCCryptorGetOutputLength(
                        cryptorRef = context.value,
                        inputLength = 0.convert(),
                        final = true
                    ).convert()
                val output = ByteArray(predictedOutputLength.coerceAtLeast(1))
                val outputLength = alloc<size_tVar>()
                output.asUByteArray().usePinned { pinnedOutput ->
                    checkError(
                        CCCryptorFinal(
                            cryptorRef = context.value,
                            dataOut = pinnedOutput.addressOf(0),
                            dataOutAvailable = output.size.convert(),
                            dataOutMoved = outputLength.ptr,
                        )
                    )
                }
                output.wrapSizeTo(outputLength.value.convert())
            }
        } finally {
            CCCryptorRelease(context.value)
        }
    }