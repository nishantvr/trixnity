package net.folivo.trixnity.crypto.core

import checkError
import kotlinx.cinterop.*
import org.openssl.*

actual suspend fun ByteArray.encryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    val context = EVP_CIPHER_CTX_new()
    val cipher = EVP_aes_256_gcm()
    try {
        key.asUByteArray().usePinned { pinnedKey ->
            initialisationVector.asUByteArray().usePinned { pinnedInitialisationVector ->
                checkError(
                    EVP_EncryptInit_ex2(
                        ctx = context,
                        cipher = cipher,
                        key = pinnedKey.addressOf(0),
                        iv = pinnedInitialisationVector.addressOf(0),
                        params = null
                    )
                )
            }
        }
        val input = this
        val blockSize = checkError(EVP_CIPHER_CTX_get_block_size(context))
        return (if (input.isNotEmpty()) input.asUByteArray().usePinned { pinnedInput ->
            memScoped {
                val output = ByteArray(input.size + blockSize)
                val outputLength = alloc<IntVar>()
                output.asUByteArray().usePinned { pinnedOutput ->
                    checkError(
                        EVP_EncryptUpdate(
                            ctx = context,
                            out = pinnedOutput.addressOf(0),
                            outl = outputLength.ptr,
                            `in` = pinnedInput.addressOf(0),
                            inl = input.size
                        )
                    )
                }
                output.wrapSizeTo(outputLength.value)
            }
        } else ByteArray(0)) + memScoped {
            val output = ByteArray(blockSize)
            val outputLength = alloc<IntVar>()
            output.asUByteArray().usePinned { pinnedOutput ->
                checkError(
                    EVP_EncryptFinal_ex(
                        ctx = context,
                        out = pinnedOutput.addressOf(0),
                        outl = outputLength.ptr,
                    )
                )
            }
            output.wrapSizeTo(outputLength.value)
        } + memScoped {
            val output = ByteArray(16)
            output.asUByteArray().usePinned { pinnedOutput ->
                checkError(
                    EVP_CIPHER_CTX_ctrl(
                        ctx = context,
                        type = EVP_CTRL_GCM_GET_TAG,
                        arg = 16,
                        ptr = pinnedOutput.addressOf(0),
                    )
                )
            }
            output
        }
    } finally {
        EVP_CIPHER_CTX_free(context)
        EVP_CIPHER_free(cipher)
    }
}

actual suspend fun ByteArray.decryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray {
    require(initialisationVector.size == 12) { "initialization vector must have size 12" }
    val context = EVP_CIPHER_CTX_new()
    val cipher = EVP_aes_256_gcm()
    try {
        require(key.isNotEmpty()) { "key must not be empty" }
        require(initialisationVector.isNotEmpty()) { "initialisationVector must not be empty" }
        key.asUByteArray().usePinned { pinnedKey ->
            initialisationVector.asUByteArray().usePinned { pinnedInitialisationVector ->
                checkError(
                    EVP_DecryptInit_ex2(
                        ctx = context,
                        cipher = cipher,
                        key = pinnedKey.addressOf(0),
                        iv = pinnedInitialisationVector.addressOf(0),
                        params = null
                    )
                )
            }
        }
        val input = this.dropLast(16).toByteArray()
        val authTag = this.takeLast(16).toByteArray()
        authTag.asUByteArray().usePinned { pinnedAuthTag ->
            checkError(
                EVP_CIPHER_CTX_ctrl(
                    ctx = context,
                    type = EVP_CTRL_GCM_SET_TAG,
                    arg = 16,
                    ptr = pinnedAuthTag.addressOf(0),
                )
            )
        }
        val blockSize = checkError(EVP_CIPHER_CTX_get_block_size(context))
        return input.asUByteArray().usePinned { pinnedInput ->
            memScoped {
                val output = ByteArray(input.size + blockSize)
                val outputLength = alloc<IntVar>()
                output.asUByteArray().usePinned { pinnedOutput ->
                    checkError(
                        EVP_DecryptUpdate(
                            ctx = context,
                            out = pinnedOutput.addressOf(0),
                            outl = outputLength.ptr,
                            `in` = pinnedInput.addressOf(0),
                            inl = input.size
                        )
                    )
                }
                output.wrapSizeTo(outputLength.value)
            }
        } + memScoped {
            val output = ByteArray(blockSize)
            val outputLength = alloc<IntVar>()
            output.asUByteArray().usePinned { pinnedOutput ->
                checkError(
                    EVP_DecryptFinal_ex(
                        ctx = context,
                        outm = pinnedOutput.addressOf(0),
                        outl = outputLength.ptr
                    )
                )
            }
            output.wrapSizeTo(outputLength.value)
        }
    } catch (exception: Exception) {
        throw AesDecryptionException(exception)
    } finally {
        EVP_CIPHER_CTX_free(context)
        EVP_CIPHER_free(cipher)
    }
}