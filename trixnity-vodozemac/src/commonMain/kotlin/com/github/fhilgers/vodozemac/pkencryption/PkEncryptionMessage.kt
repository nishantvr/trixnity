package com.github.fhilgers.vodozemac.pkencryption

import com.github.fhilgers.vodozemac.Curve25519PublicKey

sealed interface PkEncryptionMessage {
    val ciphertext: ByteArray
    val mac: ByteArray
    val ephemeralKey: Curve25519PublicKey

    class Text(
        override val ciphertext: ByteArray,
        override val mac: ByteArray,
        override val ephemeralKey: Curve25519PublicKey,
    ) : PkEncryptionMessage {
        companion object
    }

    class Bytes(
        override val ciphertext: ByteArray,
        override val mac: ByteArray,
        override val ephemeralKey: Curve25519PublicKey,
    ) : PkEncryptionMessage {
        companion object
    }
}
