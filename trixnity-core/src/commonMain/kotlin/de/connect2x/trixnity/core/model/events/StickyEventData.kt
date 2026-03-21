package de.connect2x.trixnity.core.model.events

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sticky event metadata as proposed by MSC4354.
 */
@Serializable
data class StickyEventData(
    @SerialName("duration_ms")
    val durationMs: Long? = null,
)
