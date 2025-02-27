package net.folivo.trixnity.server.handler

import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.server.GetCapabilities
import net.folivo.trixnity.clientserverapi.model.server.GetVersions
import net.folivo.trixnity.clientserverapi.model.server.Search
import net.folivo.trixnity.clientserverapi.model.server.WhoIs
import net.folivo.trixnity.clientserverapi.server.ServerApiHandler

class ServerApiHandlerImpl : ServerApiHandler {
    override suspend fun getVersions(content: MatrixEndpointContext<GetVersions, Unit, GetVersions.Response>): GetVersions.Response =
        GetVersions.Response(
            versions = listOf("v1.11")
        )

    override suspend fun getCapabilities(context: MatrixEndpointContext<GetCapabilities, Unit, GetCapabilities.Response>): GetCapabilities.Response {
        TODO("needed - 1")
    }

    override suspend fun search(context: MatrixEndpointContext<Search, Search.Request, Search.Response>): Search.Response {
        TODO("Not yet implemented")
    }

    override suspend fun whoIs(context: MatrixEndpointContext<WhoIs, Unit, WhoIs.Response>): WhoIs.Response {
        TODO("Not yet implemented")
    }
}