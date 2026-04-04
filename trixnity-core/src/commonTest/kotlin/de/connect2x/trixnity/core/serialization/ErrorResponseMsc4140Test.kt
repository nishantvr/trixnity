package de.connect2x.trixnity.core.serialization

import de.connect2x.trixnity.core.ErrorResponse
import de.connect2x.trixnity.test.utils.TrixnityBaseTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ErrorResponseMsc4140Test : TrixnityBaseTest() {

    private val json = createMatrixEventJson()

    @Test
    fun shouldDeserializeStableAndUnstableMaxDelayExceededErrors() {
        val stable = json.decodeFromString(
            ErrorResponse.Serializer,
            """{"errcode":"M_MAX_DELAY_EXCEEDED","error":"too much","max_delay":86400000}""",
        )
        assertIs<ErrorResponse.MaxDelayExceeded>(stable)
        assertEquals(86400000, stable.maxDelay)

        val unstable = json.decodeFromString(
            ErrorResponse.Serializer,
            """{"errcode":"ORG.MATRIX.MSC4140_MAX_DELAY_EXCEEDED","error":"too much","org.matrix.msc4140.max_delay":86400000}""",
        )
        assertIs<ErrorResponse.Msc4140MaxDelayExceeded>(unstable)
        assertEquals(86400000, unstable.maxDelay)
    }
}