package de.connect2x.trixnity.core.model.events

interface StickyEventContent {
    /**
     * Key used to index sticky events (MSC4354).
     *
     * The MSC is not fully clear on whether this field is always present.
     * We therefore model it as nullable to allow lenient decoding; if it is missing
     * (i.e. null), the event cannot be indexed as sticky.
     */
    val stickyKey: String?
}
