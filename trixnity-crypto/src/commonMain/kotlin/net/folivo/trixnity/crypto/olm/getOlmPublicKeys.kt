package net.folivo.trixnity.crypto.olm

import net.folivo.trixnity.vodozemac.olm.Account
import net.folivo.trixnity.core.model.keys.Key
import net.folivo.trixnity.utils.decodeUnpaddedBase64Bytes
import net.folivo.trixnity.vodozemac.PickleKey as PickleKey

data class OlmPublicKeys(
    val signingKey: Key.Ed25519Key,
    val identityKey: Key.Curve25519Key,
)

fun getOlmPublicKeys(olmPickleKey: String, pickledOlmAccount: String, deviceId: String): OlmPublicKeys {
    val account =
        Account.fromPickle(pickledOlmAccount, PickleKey(olmPickleKey))
    return OlmPublicKeys(
        signingKey = Key.Ed25519Key(deviceId, account.ed25519Key.base64),
        identityKey = Key.Curve25519Key(deviceId, account.curve25519Key.base64)
    )
}