package net.folivo.trixnity.api.server

import io.ktor.server.auth.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.ratelimit.*
import net.folivo.trixnity.api.server.MatrixRateLimitConfig.Companion.getRateLimitName
import net.folivo.trixnity.core.MatrixEndpoint
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.seconds

/**
 * Contains configuration for a matrix server-side api to provide rate limiting.
 * Most consumers should use either [MatrixRateLimitConfigBuilder], or use the default rate limit configuration provided
 * by the respective API.
 */
data class MatrixRateLimitConfig(
    /**
     * A [Map] of a [RateLimitName] to its respective [RateLimitProviderConfig] function. Most consumers should not
     * be using this map directly, but instead use a [MatrixRateLimitConfigBuilder] to set and [rateLimitNameFor] to get.
     */
    val rateLimits: Map<RateLimitName, RateLimitProviderConfig.() -> Unit>,

    /**
     * A [Map] between a [MatrixEndpoint] and the [RateLimitName] that points to its respective configuration. Most
     * consumers should not be using this map directly, but instead use a [MatrixRateLimitConfigBuilder] to set and
     * [rateLimitNameFor] to get.
     */
    val mappings: Map<KClass<out MatrixEndpoint<*, *>>, RateLimitName>,
) {
    /**
     * @see [rateLimitNameFor]
     */
    inline fun <reified C : MatrixEndpoint<*, *>> rateLimitNameFor() = rateLimitNameFor(C::class)

    /**
     * Returns the respective [RateLimitName] for the provided [MatrixEndpoint] class
     */
    fun <C : MatrixEndpoint<*, *>> rateLimitNameFor(matrixEndpointClass: KClass<C>) = mappings[matrixEndpointClass]

    companion object {
        /**
         * @see [getRateLimitName]
         */
        inline fun <reified C : MatrixEndpoint<*, *>> getRateLimitName() = getRateLimitName(C::class)
        // prefer simpleName for better readability in logs, but fall back to just a base toString() if we need (should rarely if ever happen)

        /**
         * Returns a [RateLimitName] for a given set of [MatrixEndpoint] classes provided. The resulting [RateLimitName]
         * does not depend on class order
         */
        fun <C : MatrixEndpoint<*, *>> getRateLimitName(vararg matrixEndpointClasses: KClass<out C>) =
            if (matrixEndpointClasses.size == 1) {
                RateLimitName("trixnity-${matrixEndpointClasses.first().rateLimitName}")
            } else {
                RateLimitName(
                    "trixnity-shared-[${
                        matrixEndpointClasses.map { it.rateLimitName }.sorted().joinToString()
                    }]"
                )
            }

        /**
         * A [MatrixRateLimitConfig] that provides no rate limit configurations. Note that this does not provide a config
         * that disables rate limiting.
         */
        val None = MatrixRateLimitConfig(emptyMap(), emptyMap())
    }
}

private val KClass<*>.rateLimitName: String get() = simpleName ?: toString()

/**
 * Creates a new [MatrixRateLimitConfig]. Callers can use the builder lambda to define rate limit configurations
 * using the methods in [MatrixRateLimitConfigBuilder]
 */
fun createMatrixRateLimitConfig(builder: MatrixRateLimitConfigBuilder.() -> Unit = {}): MatrixRateLimitConfig =
    MatrixRateLimitConfigBuilder().apply(builder).build()


/**
 * A Builder class responsible for generating a [MatrixRateLimitConfig]. It should be used with [createMatrixRateLimitConfig]
 */
class MatrixRateLimitConfigBuilder {
    private val matrixRateLimitConfigs: MutableMap<RateLimitName, RateLimitProviderConfig.() -> Unit> = mutableMapOf()
    private val matrixEndpointRateLimitNames: MutableMap<KClass<out MatrixEndpoint<*, *>>, RateLimitName> =
        mutableMapOf()

    /**
     * Builds a final [MatrixRateLimitConfig], ensuring that the configuration is read-only for the instance.
     */
    // final results in the config are immutable
    fun build(): MatrixRateLimitConfig = MatrixRateLimitConfig(matrixRateLimitConfigs, matrixEndpointRateLimitNames)

    /**
     * @see [of]
     */
    inline fun <reified C : MatrixEndpoint<*, *>> of(
        noinline config: RateLimitProviderConfig.() -> Unit
    ) = of(C::class, config)

    /**
     * Configures the rate limit for a single [MatrixEndpoint] class
     */
    fun <C : MatrixEndpoint<*, *>> of(
        matrixEndpointClass: KClass<C>,
        config: RateLimitProviderConfig.() -> Unit
    ) = of(matrixEndpointClass, getRateLimitName(matrixEndpointClass), config)

    // don't allow consumers to define names for rate limits, just in case things get strange
    private fun <C : MatrixEndpoint<*, *>> of(
        matrixEndpointClass: KClass<C>,
        rateLimitName: RateLimitName,
        config: RateLimitProviderConfig.() -> Unit
    ) {
        matrixRateLimitConfigs[rateLimitName] = config
        matrixEndpointRateLimitNames[matrixEndpointClass] = rateLimitName
    }

    /**
     * Provide a _shared_ rate limit config for the provided [MatrixEndpoint] classes. All provided endpoints contribute
     * to the provided rate limit configuration, as opposed to the configuration being applied individually to the endpoints.
     */
    fun <C : MatrixEndpoint<*, *>> of(vararg classes: KClass<out C>, config: RateLimitProviderConfig.() -> Unit) {
        val name = getRateLimitName(*classes)
            classes.forEach { of(it, name, config) }
    }
}

// this matches the rate limiting that dendrite uses for all of its endpoints
// https://github.com/element-hq/dendrite/blob/add73ec8661b2a156f6d217594fe3471951cfb08/dendrite-sample.yaml#L215
// trixnity currently uses it for most rate limits
val genericRateLimitConfig: RateLimitProviderConfig.() -> Unit = {
    rateLimiter(limit = 20, refillPeriod = 10.seconds)
    // if we can, match on principal, otherwise by ip
    // TODO principal here may be a single device instead of a user's account
    // it might be good to create a principal that is for account and device!
    requestKey {
        // try principal first, then ip
        it.principal<UserIdPrincipal>()?.name ?: it.request.origin.remoteAddress
    }
}
