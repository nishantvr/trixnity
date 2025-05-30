package net.folivo.trixnity.crypto.core

import io.kotest.matchers.shouldBe
import io.ktor.utils.io.core.*
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.test.runTest
import net.folivo.trixnity.test.utils.TrixnityBaseTest
import net.folivo.trixnity.utils.toByteArrayFlow
import kotlin.test.Test

class Sha256Test : TrixnityBaseTest() {

    @Test
    fun sha256ByteArrayFlow() = runTest {
        val hashByteFlow = "foo".toByteArray().toByteArrayFlow().sha256()
        hashByteFlow.collect()
        hashByteFlow.hash.value shouldBe "LCa0a2j/xo/5m0U8HTBBNBNCLXBkg7+g+YpeiGJm564"
    }

    @Test
    fun sha256ByteArray() = runTest {
        val digest = "foo".toByteArray().sha256()
        digest.toHexString() shouldBe "2c26b46b68ffc68ff99b453c1d30413413422d706483bfa0f98a5e886266e7ae"
    }
}