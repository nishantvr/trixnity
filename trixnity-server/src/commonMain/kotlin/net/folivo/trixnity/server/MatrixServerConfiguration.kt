package net.folivo.trixnity.server

import io.ktor.http.*
import io.ktor.server.request.*
import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.core.ErrorResponse
import net.folivo.trixnity.core.MatrixServerException

data class MatrixServerConfiguration(
    var url: String,
    var maxUploadSize: Long? = null,
)

fun MatrixEndpointContext<*, *, *>.findMatrixServerConfiguration(configs: List<MatrixServerConfiguration>): MatrixServerConfiguration {
    val serverName = call.request.host()
    val foundConfig = configs.find { it.url == serverName }
    if (foundConfig == null) {
        throw MatrixServerException(
            statusCode = HttpStatusCode.BadRequest,
            errorResponse = ErrorResponse.Unknown("Host $serverName not supported")
        )
    }
    return foundConfig
}