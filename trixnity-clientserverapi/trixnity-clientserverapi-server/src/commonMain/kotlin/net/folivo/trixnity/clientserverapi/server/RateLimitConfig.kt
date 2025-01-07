package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.createMatrixRateLimitConfig
import net.folivo.trixnity.clientserverapi.model.authentication.IsUsernameAvailable
import net.folivo.trixnity.clientserverapi.model.authentication.Register
import kotlin.time.Duration.Companion.minutes

val registrationRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
        rateLimiter(limit = 10, refillPeriod = 1.minutes)
}

val usernameRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 2, refillPeriod = 1.minutes)
}


val defaultClientServerApiRateLimitConfig = createMatrixRateLimitConfig {
    of<Register>(config=registrationRateLimitConfig)
    of<IsUsernameAvailable>(config=usernameRateLimitConfig)
}
