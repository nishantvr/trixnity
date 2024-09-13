package net.folivo.trixnity.crypto.core

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.ktor.utils.io.core.*
import kotlinx.coroutines.flow.collect
import net.folivo.trixnity.utils.toByteArrayFlow

@OptIn(ExperimentalStdlibApi::class)
class Sha256Test : ShouldSpec({
    timeout = 2_000

    should("ByteArrayFlow.sha256") {
        val hashByteFlow = "foo".toByteArray().toByteArrayFlow().sha256()
        hashByteFlow.collect()
        hashByteFlow.hash.value shouldBe "LCa0a2j/xo/5m0U8HTBBNBNCLXBkg7+g+YpeiGJm564"
    }
    should("ByteArray.sha256") {
        val digest = "foo".toByteArray().sha256()
        digest.toHexString() shouldBe "2c26b46b68ffc68ff99b453c1d30413413422d706483bfa0f98a5e886266e7ae"
    }
})