package net.folivo.trixnity.clientserverapi.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.matrixRateLimitConfig
import net.folivo.trixnity.clientserverapi.model.authentication.IsUsernameAvailable
import net.folivo.trixnity.clientserverapi.model.authentication.Register
import kotlin.time.Duration.Companion.minutes

// TODO can we make these inline?
val registrationRateLimitConfig: RateLimitConfig.() -> Unit = {
    register(RateLimitName("registration")) {
        // TODO these should probably be per-user
        rateLimiter(limit = 10, refillPeriod = 1.minutes)
    }
}

val usernameRateLimitConfig: RateLimitConfig.() -> Unit = {
    register(RateLimitName("username")) {
        rateLimiter(limit = 2, refillPeriod = 1.minutes)
    }
}


val defaultClientServerApiRateLimitConfig = matrixRateLimitConfig {
    of<Register>(registrationRateLimitConfig)
    of<IsUsernameAvailable>(usernameRateLimitConfig)
}