package net.folivo.trixnity.server.handler

import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.appservice.Ping
import net.folivo.trixnity.clientserverapi.server.AppserviceApiHandler

class AppServiceApiHandlerImpl : AppserviceApiHandler {
    override suspend fun ping(context: MatrixEndpointContext<Ping, Ping.Request, Ping.Response>): Ping.Response =
        TODO("not implemented")
}