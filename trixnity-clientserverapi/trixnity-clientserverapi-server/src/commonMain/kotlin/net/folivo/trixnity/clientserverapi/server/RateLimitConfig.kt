package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.matrixRateLimitConfig
import net.folivo.trixnity.clientserverapi.model.authentication.IsUsernameAvailable
import net.folivo.trixnity.clientserverapi.model.authentication.Register
import kotlin.time.Duration.Companion.minutes

// TODO can we make these inline?
val registrationRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
        rateLimiter(limit = 10, refillPeriod = 1.minutes)
}

val usernameRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 2, refillPeriod = 1.minutes)
}


val defaultClientServerApiRateLimitConfig = matrixRateLimitConfig {
    of<Register>(registrationRateLimitConfig)
    of<IsUsernameAvailable>(usernameRateLimitConfig)
}