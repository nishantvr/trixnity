package net.folivo.trixnity.serverserverapi.server

import net.folivo.trixnity.api.server.createMatrixRateLimitConfig
import net.folivo.trixnity.api.server.genericRateLimitConfig
import net.folivo.trixnity.serverserverapi.model.federation.DownloadMedia
import net.folivo.trixnity.serverserverapi.model.federation.DownloadThumbnail

val DefaultServerServerApiRateLimitConfig = createMatrixRateLimitConfig {
    of<DownloadMedia>(genericRateLimitConfig)
    of<DownloadThumbnail>(genericRateLimitConfig)
}