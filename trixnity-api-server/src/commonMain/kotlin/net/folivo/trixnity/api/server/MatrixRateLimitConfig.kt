package net.folivo.trixnity.api.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.core.MatrixEndpoint
import kotlin.reflect.KClass

class MatrixRateLimitConfig {
    private val matrixRateLimitConfigs: MutableMap<RateLimitName, RateLimitProviderConfig.() -> Unit> = mutableMapOf()
    val configs: Map<RateLimitName, RateLimitProviderConfig.() -> Unit> get() = matrixRateLimitConfigs

    inline fun <reified C: MatrixEndpoint<*, *>> of(noinline config: RateLimitProviderConfig.() -> Unit) = of(C::class, config)
    // non-reified variant for better java compatibility
    fun <C : MatrixEndpoint<*, *>> of(matrixEndpointClass : KClass<C>, config: RateLimitProviderConfig.() -> Unit) {
        // prefer simpleName for better readability in logs, but fall back to just a base toString() if we need (should rarely if ever happen)
        matrixRateLimitConfigs[getRateLimitName(matrixEndpointClass)] = config
    }

    fun <C : MatrixEndpoint<*, *>> of(vararg classes: KClass<C>, config: RateLimitProviderConfig.() -> Unit, ) {
        classes.forEach { of(it, config) }
    }

    companion object {
        internal inline fun <reified C: MatrixEndpoint<*, *>> getRateLimitName() = getRateLimitName(C::class)
        internal fun <C: MatrixEndpoint<*,*>> getRateLimitName(matrixEndpointClass:  KClass<C>) = RateLimitName(matrixEndpointClass.simpleName ?: matrixEndpointClass.toString())
    }
}

fun matrixRateLimitConfig(block: MatrixRateLimitConfig.() -> Unit) = MatrixRateLimitConfig().apply(block)
