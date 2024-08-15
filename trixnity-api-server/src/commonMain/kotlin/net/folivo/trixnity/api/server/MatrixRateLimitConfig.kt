package net.folivo.trixnity.api.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.core.MatrixEndpoint
import kotlin.reflect.KClass

class MatrixRateLimitConfig {
    val matrixRateLimitConfigs: MutableMap<KClass<out MatrixEndpoint<*, *>>, RateLimitAndName> = mutableMapOf()
    inline fun <reified C: MatrixEndpoint<*, *>> of(config: RateLimitAndName) {
        this.matrixRateLimitConfigs[C::class] = config
    }

    // TODO do we just make the rate limit config based on the class name?
    // Maybe we allow for consumers to configure what rate limits are used for what?
    inline fun <reified C: MatrixEndpoint<*, *>> of(noinline config: RateLimitConfig.() -> Unit) {
        // TODO null check!
        this.matrixRateLimitConfigs[C::class] = RateLimitAndName(RateLimitName(C::class.simpleName!!), config)
    }

    inline fun <reified C: MatrixEndpoint<*, *>> config() = matrixRateLimitConfigs[C::class]
}

data class RateLimitAndName(val name: RateLimitName, val configure: RateLimitConfig.() -> Unit)

fun matrixRateLimitConfig(block: MatrixRateLimitConfig.() -> Unit) = MatrixRateLimitConfig().apply(block)
