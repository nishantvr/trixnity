package net.folivo.trixnity.api.server

import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.MatrixRateLimitConfig.Companion.getRateLimitName
import net.folivo.trixnity.core.MatrixEndpoint
import kotlin.reflect.KClass

data class MatrixRateLimitConfig(
    val rateLimits: Map<RateLimitName, RateLimitProviderConfig.() -> Unit>,
    val mappings: Map<KClass<out MatrixEndpoint<*, *>>, RateLimitName>,
) {
    inline fun <reified C: MatrixEndpoint<*, *>> rateLimitNameFor() = rateLimitNameFor(C::class)
    fun <C : MatrixEndpoint<*, *>> rateLimitNameFor(matrixEndpointClass : KClass<C>) = mappings[matrixEndpointClass]

    companion object {
        inline fun <reified C: MatrixEndpoint<*, *>> getRateLimitName() = getRateLimitName(C::class)
        // prefer simpleName for better readability in logs, but fall back to just a base toString() if we need (should rarely if ever happen)
        fun <C: MatrixEndpoint<*,*>> getRateLimitName(matrixEndpointClass:  KClass<C>) = RateLimitName("trixnity-${matrixEndpointClass.simpleName ?: matrixEndpointClass.toString()}")
        val None = MatrixRateLimitConfig(emptyMap(), emptyMap())
    }
}

fun createMatrixRateLimitConfig(builder: MatrixRateLimitConfigBuilder.() -> Unit = {}): MatrixRateLimitConfig = MatrixRateLimitConfigBuilder().apply(builder).build()


class MatrixRateLimitConfigBuilder {
    // this serves as a one-up counter for "shared" rate limits
    private var sharedConfigNameId = 0
    private val matrixRateLimitConfigs: MutableMap<RateLimitName, RateLimitProviderConfig.() -> Unit> = mutableMapOf()
    private val matrixEndpointRateLimitNames: MutableMap<KClass<out MatrixEndpoint<*, *>>, RateLimitName> = mutableMapOf()

    // final results in the config are immutable
    fun build(): MatrixRateLimitConfig = MatrixRateLimitConfig(matrixRateLimitConfigs, matrixEndpointRateLimitNames)

    inline fun <reified C: MatrixEndpoint<*, *>> of(name: RateLimitName? = null, noinline config: RateLimitProviderConfig.() -> Unit) = of(C::class, name, config)
    fun <C : MatrixEndpoint<*, *>> of(matrixEndpointClass : KClass<C>, name: RateLimitName? = null, config: RateLimitProviderConfig.() -> Unit) {
        val rateLimitName = name ?: getRateLimitName(matrixEndpointClass)
        matrixRateLimitConfigs[rateLimitName] = config
        matrixEndpointRateLimitNames[matrixEndpointClass] = rateLimitName
    }

    fun <C : MatrixEndpoint<*, *>> of(vararg classes: KClass<out C>, config: RateLimitProviderConfig.() -> Unit) {
        val name = RateLimitName("trixnity-shared-${sharedConfigNameId}")
        sharedConfigNameId++
        classes.forEach { of(it, name, config) }
    }
}