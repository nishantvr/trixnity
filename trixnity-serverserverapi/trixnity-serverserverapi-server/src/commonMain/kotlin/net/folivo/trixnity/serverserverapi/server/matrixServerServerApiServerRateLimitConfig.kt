package net.folivo.trixnity.serverserverapi.server

import io.ktor.server.plugins.*
import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.createMatrixRateLimitConfig
import net.folivo.trixnity.serverserverapi.model.federation.DownloadMedia
import net.folivo.trixnity.serverserverapi.model.federation.DownloadThumbnail
import kotlin.time.Duration.Companion.seconds

// this matches the rate limiting that dendrite uses for all of its endpoints
// https://github.com/element-hq/dendrite/blob/add73ec8661b2a156f6d217594fe3471951cfb08/dendrite-sample.yaml#L215
// trixnity currently uses it for rate limits when
val genericRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 20, refillPeriod = 10.seconds)
    // TODO we should probably key by user instead!
    requestKey { it.request.origin.remoteAddress }
}

val DefaultServerServerApiRateLimitConfig = createMatrixRateLimitConfig {
    of<DownloadMedia>(config = genericRateLimitConfig)
    of<DownloadThumbnail>(config = genericRateLimitConfig)
}