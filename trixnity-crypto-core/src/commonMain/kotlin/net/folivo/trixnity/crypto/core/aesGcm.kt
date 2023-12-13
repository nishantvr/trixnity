package net.folivo.trixnity.crypto.core


expect suspend fun ByteArray.encryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray

expect suspend fun ByteArray.decryptAes256Gcm(
    key: ByteArray,
    initialisationVector: ByteArray
): ByteArray