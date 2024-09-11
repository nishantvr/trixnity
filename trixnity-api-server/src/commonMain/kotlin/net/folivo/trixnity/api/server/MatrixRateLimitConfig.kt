package net.folivo.trixnity.api.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.core.MatrixEndpoint
import kotlin.reflect.KClass

class MatrixRateLimitConfig {
    val matrixRateLimitConfigs: MutableMap<KClass<out MatrixEndpoint<*, *>>, RateLimitAndName> = mutableMapOf()

    inline fun <reified C: MatrixEndpoint<*, *>> of(noinline config: RateLimitConfig.() -> Unit) = of(C::class, config)
    // non-reified variant for better java compatibility
    fun <C : MatrixEndpoint<*, *>> of(matrixEndpointClass : KClass<C>, config: RateLimitConfig.() -> Unit) {
        // prefer simpleName for better readability in logs, but fall back to just a base toString() if we need (should rarely if ever happen)
        matrixRateLimitConfigs[matrixEndpointClass] = RateLimitAndName(getRateLimitName(matrixEndpointClass), config)
    }

    inline fun <reified C: MatrixEndpoint<*, *>> config() = config(C::class)
    fun <C: MatrixEndpoint<*,*>> config(matrixEndpointClass: KClass<C>) = matrixRateLimitConfigs[matrixEndpointClass]

    // could be a vararg, but a set feels better because we don't want duplicates in the list
    fun <C : MatrixEndpoint<*, *>> of(config: RateLimitConfig.() -> Unit, classes: Set<KClass<C>>) {
        classes.forEach { of(it, config) }
    }

    companion object {
        inline fun <reified C: MatrixEndpoint<*, *>> getRateLimitName() = Companion.getRateLimitName(C::class)
        fun <C: MatrixEndpoint<*,*>> getRateLimitName(matrixEndpointClass:  KClass<C>) = RateLimitName(matrixEndpointClass.simpleName ?: matrixEndpointClass.toString())
    }
}

data class RateLimitAndName(val name: RateLimitName, val configure: RateLimitConfig.() -> Unit)

fun matrixRateLimitConfig(block: MatrixRateLimitConfig.() -> Unit) = MatrixRateLimitConfig().apply(block)
