package net.folivo.trixnity.api.server

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.ratelimit.*
import io.ktor.server.request.*
import io.ktor.server.resources.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.util.*
import io.ktor.util.pipeline.*
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.core.HttpMethod
import net.folivo.trixnity.core.MatrixEndpoint
import net.folivo.trixnity.core.RateLimited
import net.folivo.trixnity.core.WithoutAuth
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings
import kotlin.jvm.JvmName

class MatrixEndpointContext<ENDPOINT : MatrixEndpoint<REQUEST, RESPONSE>, REQUEST, RESPONSE>(
    val endpoint: ENDPOINT,
    val requestBody: REQUEST,
    val call: ApplicationCall,
)

enum class AuthRequired {
    YES, OPTIONAL, NO
}

val withoutAuthAttributeKey = AttributeKey<AuthRequired>("matrixEndpointAuthRequired")

// TODO improve how these functions are all defined!
inline fun <reified ENDPOINT : MatrixEndpoint<REQUEST, RESPONSE>, reified REQUEST, reified RESPONSE> Route.rateLimitedMatrixEndpoint(
    json: Json,
    mappings: EventContentSerializerMappings,
    rateLimits: MatrixRateLimitConfig? = null,
    crossinline handler: suspend MatrixEndpointContext<ENDPOINT, REQUEST, RESPONSE>.() -> RESPONSE,
) = matrixEndpointRateLimitMiddleware<ENDPOINT>(rateLimits) { endpoint ->
    val requestSerializer: KSerializer<REQUEST>? = endpoint.requestSerializerBuilder(mappings, json, null)
    val requestBody: REQUEST =
        when {
            REQUEST::class == Unit::class -> Unit as REQUEST
            requestSerializer != null -> json.decodeFromJsonElement(requestSerializer, call.receive())
            else -> call.receive()
        }
    call.response.status(HttpStatusCode.OK)
    // TODO this really should be able to update the response to be an error instead!
    val responseBody: RESPONSE = handler(MatrixEndpointContext(endpoint, requestBody, call))
    val responseSerializer = endpoint.responseSerializerBuilder(mappings, json, responseBody)
    when {
        responseSerializer != null -> call.respond(
            json.encodeToJsonElement(responseSerializer, responseBody)
        )

        responseBody == null -> {}
        else -> call.respond(responseBody)
    }
}


// TODO inject json and mappings with context receivers in a future kotlin version
inline fun <reified ENDPOINT : MatrixEndpoint<REQUEST, RESPONSE>, reified REQUEST, reified RESPONSE> Route.matrixEndpoint(
    json: Json,
    mappings: EventContentSerializerMappings,
    crossinline handler: suspend MatrixEndpointContext<ENDPOINT, REQUEST, RESPONSE>.() -> RESPONSE,
    ) = matrixEndpointRateLimitMiddleware<ENDPOINT> { endpoint ->
    val requestSerializer: KSerializer<REQUEST>? = endpoint.requestSerializerBuilder(mappings, json, null)
    val requestBody: REQUEST =
        when {
            REQUEST::class == Unit::class -> Unit as REQUEST
            requestSerializer != null -> json.decodeFromJsonElement(requestSerializer, call.receive())
            else -> call.receive()
        }
    call.response.status(HttpStatusCode.OK)
    val responseBody: RESPONSE = handler(MatrixEndpointContext(endpoint, requestBody, call))
    val responseSerializer = endpoint.responseSerializerBuilder(mappings, json, responseBody)
    when {
        responseSerializer != null -> call.respond(
            json.encodeToJsonElement(responseSerializer, responseBody)
        )

        responseBody == null -> {}
        else -> call.respond(responseBody)
    }
}

@JvmName("matrixEndpointWithUnit")
inline fun <reified ENDPOINT : MatrixEndpoint<Unit, Unit>> Route.matrixEndpoint(
    json: Json,
    mappings: EventContentSerializerMappings,
    crossinline handler: suspend MatrixEndpointContext<ENDPOINT, Unit, Unit>.() -> Unit
) = matrixEndpoint<ENDPOINT, Unit, Unit>(json, mappings, handler = handler)

@JvmName("matrixEndpointWithUnitResponse")
inline fun <reified ENDPOINT : MatrixEndpoint<REQUEST, Unit>, reified REQUEST> Route.matrixEndpoint(
    json: Json,
    mappings: EventContentSerializerMappings,
    crossinline handler: suspend MatrixEndpointContext<ENDPOINT, REQUEST, Unit>.() -> Unit
) = matrixEndpoint<ENDPOINT, REQUEST, Unit>(
    json,
    mappings,
    handler = handler
)

@JvmName("matrixEndpointWithUnitRequest")
inline fun <reified ENDPOINT : MatrixEndpoint<Unit, RESPONSE>, reified RESPONSE> Route.matrixEndpoint(
    json: Json,
    mappings: EventContentSerializerMappings,
    crossinline handler: suspend MatrixEndpointContext<ENDPOINT, Unit, RESPONSE>.() -> RESPONSE
) = matrixEndpoint<ENDPOINT, Unit, RESPONSE>(
    json,
    mappings,
    handler = handler
)

@OptIn(ExperimentalSerializationApi::class)
inline fun <reified ENDPOINT : MatrixEndpoint<*, *>> Route.matrixEndpointRateLimitMiddleware(
    rateLimits: MatrixRateLimitConfig? = null,
    crossinline block: suspend PipelineContext<Unit, ApplicationCall>.(ENDPOINT) -> Unit
) = serializer<ENDPOINT>().descriptor.annotations.filterIsInstance<RateLimited>().firstOrNull()?.let {
    // if we are rate limiting, wrap the resource with the rate limit configuration, else just use the configuration

    rateLimits?.let {
        it[ENDPOINT::class]?.name?.let { rateLimitName ->
            // TODO maybe wrap in try-catch in case rate limit registration goes wrong?
            rateLimit(rateLimitName) {
                matrixEndpointResource<ENDPOINT>(block)
            }

        }
    }
} ?: matrixEndpointResource<ENDPOINT>(block)



@OptIn(ExperimentalSerializationApi::class)
inline fun <reified ENDPOINT : MatrixEndpoint<*, *>> Route.matrixEndpointResource(
    crossinline block: suspend PipelineContext<Unit, ApplicationCall>.(ENDPOINT) -> Unit
) = resource<ENDPOINT> {
    val annotations = serializer<ENDPOINT>().descriptor.annotations
    val endpointHttpMethod = annotations.filterIsInstance<HttpMethod>().firstOrNull()
        ?: throw IllegalArgumentException("matrix endpoint needs @Method annotation")
    val withoutAuthOptional = annotations.filterIsInstance<WithoutAuth>().firstOrNull()?.optional
    method(io.ktor.http.HttpMethod(endpointHttpMethod.type.name)) {
        intercept(ApplicationCallPipeline.Plugins) {
            call.attributes.put(
                withoutAuthAttributeKey, when (withoutAuthOptional) {
                    true -> AuthRequired.OPTIONAL
                    false -> AuthRequired.NO
                    null -> AuthRequired.YES
                }
            )
        }
        handle<ENDPOINT> { endpoint ->
            block(endpoint)
        }
    }
}
