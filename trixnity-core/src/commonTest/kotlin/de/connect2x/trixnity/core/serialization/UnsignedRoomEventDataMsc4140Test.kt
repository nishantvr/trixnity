package de.connect2x.trixnity.core.serialization

import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.model.events.UnsignedRoomEventData
import de.connect2x.trixnity.test.utils.TrixnityBaseTest
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(MSC4140::class, ExperimentalSerializationApi::class)
class UnsignedRoomEventDataMsc4140Test : TrixnityBaseTest() {

    private val json = createMatrixEventJson()

    @Test
    fun shouldDeserializeStableAndUnstableDelayIdAliases() {
        val stable = json.decodeFromString(
            UnsignedRoomEventData.UnsignedMessageEventData.serializer(),
            """{"delay_id":"stable-delay-id"}""",
        )
        assertEquals("stable-delay-id", stable.delayId)

        val unstable = json.decodeFromString(
            UnsignedRoomEventData.UnsignedMessageEventData.serializer(),
            """{"org.matrix.msc4140.delay_id":"unstable-delay-id"}""",
        )
        assertEquals("unstable-delay-id", unstable.delayId)
    }
}