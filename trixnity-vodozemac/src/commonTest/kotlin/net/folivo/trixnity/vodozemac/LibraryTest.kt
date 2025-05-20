package net.folivo.trixnity.vodozemac

import kotlin.test.*
import kotlinx.coroutines.test.runTest
import net.folivo.trixnity.vodozemac.megolm.GroupSession
import net.folivo.trixnity.vodozemac.megolm.InboundGroupSession
import net.folivo.trixnity.vodozemac.megolm.MegolmSessionConfig as MegolmSessionConfig
import net.folivo.trixnity.vodozemac.olm.Account
import net.folivo.trixnity.vodozemac.olm.OlmMessage
import net.folivo.trixnity.vodozemac.olm.OlmSessionConfig
import net.folivo.trixnity.vodozemac.olm.OlmSessionConfig.Version.VERSION_1
import net.folivo.trixnity.vodozemac.olm.OlmSessionConfig.Version.VERSION_2
import net.folivo.trixnity.vodozemac.olm.Session
import net.folivo.trixnity.vodozemac.sas.Sas

inline fun <T> assertNotFails(block: () -> T): T = checkResultIsSuccess(null, runCatching(block))

@PublishedApi
internal fun <T> checkResultIsSuccess(message: String?, blockResult: Result<T>): T {
    blockResult.fold(
        onSuccess = {
            return it
        },
        onFailure = { e ->
            asserter.fail(
                messagePrefix(message) +
                    "Expected no exception to be thrown, but it was: ${e.message}")
        })
}

internal fun messagePrefix(message: String?) = if (message == null) "" else "$message. "

class Abc {

    @Test
    fun noKeyPickles() {
        val alice = Account()
        val bob = Account()

        bob.generateOneTimeKeys(1)
        val bobOtk = bob.oneTimeKeys.values.first()

        val aliceSession =
            alice.createOutboundSession(
                identityKey = bob.curve25519Key,
                oneTimeKey = bobOtk,
            )

        val firstMessage = aliceSession.encrypt("Hello Bob") as OlmMessage.PreKey.Text

        val (_, bobSession) = bob.createInboundSession(preKeyMessage = firstMessage)

        assertNotFails { alice.use(Account::pickle).let(Account::fromPickle) }
        assertNotFails { bob.use(Account::pickle).let(Account::fromPickle) }
        assertNotFails { aliceSession.use(Session::pickle).let(Session::fromPickle) }
        assertNotFails { bobSession.use(Session::pickle).let(Session::fromPickle) }

        val group = GroupSession()
        val participant = InboundGroupSession(sessionKey = group.sessionKey)

        assertNotFails { group.use(GroupSession::pickle).let(GroupSession::fromPickle) }
        assertNotFails {
            participant.use(InboundGroupSession::pickle).let(InboundGroupSession::fromPickle)
        }
    }

    @Test
    fun scenario() {
        val configV1 = MegolmSessionConfig.v1()
        val configV2 = MegolmSessionConfig.v2()

        assertEquals(MegolmSessionConfig.Version.VERSION_1, configV1.version)
        assertEquals(MegolmSessionConfig.Version.VERSION_2, configV2.version)

        val mySession = GroupSession()

        assertNotFails { mySession.sessionId }
        assertEquals(0, mySession.messageIndex)
        assertEquals(MegolmSessionConfig.Version.VERSION_1, mySession.sessionConfig.version)
        assertNotFails { mySession.sessionConfig }
        val sessionKey = mySession.sessionKey

        assertNotFails {
            val pickleKey = PickleKey(ByteArray(32) { 0 })
            GroupSession.fromPickle(mySession.pickle(pickleKey), pickleKey)
        }

        val message = "MY MESSAGE"
        val encryptedMessage = mySession.encrypt(message)
        assertEquals(1, mySession.messageIndex)

        val inboundSession = InboundGroupSession(sessionKey)
        val (plaintext, index) = inboundSession.decrypt(encryptedMessage)

        assertEquals(message, plaintext)
        assertEquals(0, index)

        val inboundSession2 = InboundGroupSession(mySession.sessionKey)
        assertFails { inboundSession2.decrypt(encryptedMessage) }

        inboundSession.merge(inboundSession)
    }
}

class SasTest {
    @Test
    fun scenario() {
        val alice = Sas()
        val bob = Sas()

        val bobEstablished = bob.diffieHellman(alice.publicKey)
        val aliceEstablished = alice.diffieHellman(bob.publicKey)

        val shared = "AGREED_INFO"
        val aliceBytes = aliceEstablished.generateBytes(shared)
        val bobBytes = bobEstablished.generateBytes(shared)

        val aliceEmojis = aliceBytes.emojiIndices
        val bobEmojis = bobBytes.emojiIndices

        assertEquals(aliceEmojis, bobEmojis)

        val macInfo = "MAC"
        val mac =
            aliceEstablished.calculateMac(
                macInfo,
                shared,
            )
        aliceEstablished.verifyMac(macInfo, shared, mac)
        assertFails { aliceEstablished.verifyMac("other info", shared, mac) }
        assertFails { aliceEstablished.verifyMac(macInfo, "other shared", mac) }
    }
}

class MegolmOlmSessionConfigTest {
    @Test
    fun `version 1 should match`() {
        assertEquals(VERSION_1, OlmSessionConfig.v1().version)
    }

    @Test
    fun `version 2 should match`() {
        assertEquals(VERSION_2, OlmSessionConfig.v2().version)
    }
}

class LibraryTest {

    @Test
    fun account() = runTest {
        fun inner() {
            val alice = Account()
            val bob = Account()

            val aliceKey = alice.ed25519Key
            val bobKey = bob.ed25519Key

            val message = "hello world"

            val aliceSignature = alice.sign(message)
            val bobSignature = bob.sign(message)

            aliceKey.verify(message, aliceSignature)
            bobKey.verify(message, bobSignature)

            assertFails { aliceKey.verify(message, bobSignature) }

            assertFails { bobKey.verify(message, aliceSignature) }
        }

        inner()
    }

    @Test
    fun `maxNumberOfOneTimeKeys » should be 50`() {
        assertEquals(50, Account().maxNumberOfOneTimeKeys)
    }

    @Test
    fun `signature from same account » with same message » should be verifiable`() {
        val account = Account()
        val message = "abc"
        val signature = account.sign(message)
        account.ed25519Key.verify(message, signature)
    }

    @Test
    fun `signature from same account » with other message » should not be verifiable`() {
        val account = Account()
        val message1 = "abc"
        val message2 = "bcd"
        val signature = account.sign(message1)
        assertFails { account.ed25519Key.verify(message2, signature) }
    }

    @Test
    fun `signature from other account » should not be verifiable`() {
        val account1 = Account()
        val account2 = Account()
        val message = "abc"
        val signature = account1.sign(message)
        assertFails { account2.ed25519Key.verify(message, signature) }
    }

    @Test
    fun scenario() {
        val alice = Account()
        val bob = Account()

        bob.generateOneTimeKeys(1)
        val bobOtk = bob.oneTimeKeys.values.first()

        val aliceSession =
            alice.createOutboundSession(identityKey = bob.curve25519Key, oneTimeKey = bobOtk)
        assertEquals(aliceSession.sessionConfig.version, VERSION_1)

        bob.markKeysAsPublished()

        val message = "Keep it between us, OK?"
        val aliceMsg = aliceSession.encrypt(message) as OlmMessage.PreKey.Text

        val (decryptedMessage, bobSession) = bob.createInboundSession(preKeyMessage = aliceMsg)

        assertEquals(message, decryptedMessage)
        assertEquals(aliceSession.sessionId, bobSession.sessionId)

        val reply = "Yes. Take this, it's dangerous out there!"
        val bobReply = bobSession.encrypt(reply)

        val decryptedReply = aliceSession.decrypt(bobReply)

        assertEquals(reply, decryptedReply)
    }

    @Test
    fun abc() {
        val session = GroupSession()

        val a = session.sessionKey.base64
        val b = session.sessionKey.base64
        session.encrypt("hello")
        val c = session.sessionKey.base64

        assertEquals(a, b)
        assertNotEquals(b, c)
    }
}
