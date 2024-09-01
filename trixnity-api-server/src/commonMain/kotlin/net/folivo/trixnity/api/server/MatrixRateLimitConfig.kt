package net.folivo.trixnity.api.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.core.MatrixEndpoint
import kotlin.reflect.KClass

class MatrixRateLimitConfig {
    val matrixRateLimitConfigs: MutableMap<KClass<out MatrixEndpoint<*, *>>, RateLimitAndName> = mutableMapOf()
    // TODO do we just make the rate limit config based on the class name?
    // Maybe we allow for consumers to configure what rate limits are used for what?
    inline fun <reified C: MatrixEndpoint<*, *>> of(noinline config: RateLimitConfig.() -> Unit) = of(C::class, config)
    // non-reified variant for better java compatibility
    fun <C : MatrixEndpoint<*, *>> of(matrixEndpointClass : KClass<C>, config: RateLimitConfig.() -> Unit) {
        // prefer simpleName for better readability in logs, but fall back to just a base toString() if we need (should rarely if ever happen)
        matrixRateLimitConfigs[matrixEndpointClass] = RateLimitAndName(RateLimitName(matrixEndpointClass.simpleName ?: matrixEndpointClass.toString()), config)
    }

    // TODO still needed?
    inline fun <reified C: MatrixEndpoint<*, *>> config() = config(C::class)
    fun <C: MatrixEndpoint<*,*>> config(matrixEndpointClass: KClass<C>) = matrixRateLimitConfigs[matrixEndpointClass]
}

data class RateLimitAndName(val name: RateLimitName, val configure: RateLimitConfig.() -> Unit)

fun matrixRateLimitConfig(block: MatrixRateLimitConfig.() -> Unit) = MatrixRateLimitConfig().apply(block)
