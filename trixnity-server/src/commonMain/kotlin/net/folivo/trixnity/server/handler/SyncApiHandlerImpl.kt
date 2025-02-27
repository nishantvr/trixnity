package net.folivo.trixnity.server.handler

import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.sync.Sync
import net.folivo.trixnity.clientserverapi.server.SyncApiHandler

class SyncApiHandlerImpl : SyncApiHandler {
    override suspend fun sync(context: MatrixEndpointContext<Sync, Unit, Sync.Response>): Sync.Response {
        return Sync.Response("batch") // FIXME
    }
}