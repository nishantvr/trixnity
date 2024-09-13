package net.folivo.trixnity.api.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.core.MatrixEndpoint
import kotlin.reflect.KClass

class MatrixRateLimitConfig {
    internal val matrixRateLimitConfigs: MutableMap<KClass<out MatrixEndpoint<*, *>>, RateLimitAndName> = mutableMapOf()

    inline fun <reified C: MatrixEndpoint<*, *>> of(noinline config: RateLimitProviderConfig.() -> Unit) = of(C::class, config)
    // non-reified variant for better java compatibility
    fun <C : MatrixEndpoint<*, *>> of(matrixEndpointClass : KClass<C>, config: RateLimitProviderConfig.() -> Unit) {
        // prefer simpleName for better readability in logs, but fall back to just a base toString() if we need (should rarely if ever happen)
        matrixRateLimitConfigs[matrixEndpointClass] = RateLimitAndName(getRateLimitName(matrixEndpointClass), config)
    }

    inline fun <reified C: MatrixEndpoint<*, *>> config() = config(C::class)
    fun <C: MatrixEndpoint<*,*>> config(matrixEndpointClass: KClass<C>) = matrixRateLimitConfigs[matrixEndpointClass]

    fun <C : MatrixEndpoint<*, *>> of(vararg classes: KClass<C>, config: RateLimitProviderConfig.() -> Unit, ) {
        classes.forEach { of(it, config) }
    }

    companion object {
        internal inline fun <reified C: MatrixEndpoint<*, *>> getRateLimitName() = Companion.getRateLimitName(C::class)
        internal fun <C: MatrixEndpoint<*,*>> getRateLimitName(matrixEndpointClass:  KClass<C>) = RateLimitName(matrixEndpointClass.simpleName ?: matrixEndpointClass.toString())
    }
}

data class RateLimitAndName(val name: RateLimitName, val configure: RateLimitProviderConfig.() -> Unit)

fun matrixRateLimitConfig(block: MatrixRateLimitConfig.() -> Unit) = MatrixRateLimitConfig().apply(block)
