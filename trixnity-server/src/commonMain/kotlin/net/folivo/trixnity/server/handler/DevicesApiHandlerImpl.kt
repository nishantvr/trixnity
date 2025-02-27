package net.folivo.trixnity.server.handler

import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.devices.*
import net.folivo.trixnity.clientserverapi.model.uia.RequestWithUIA
import net.folivo.trixnity.clientserverapi.model.uia.ResponseWithUIA
import net.folivo.trixnity.clientserverapi.server.DevicesApiHandler

class DevicesApiHandlerImpl : DevicesApiHandler {
    override suspend fun getDevices(context: MatrixEndpointContext<GetDevices, Unit, GetDevices.Response>): GetDevices.Response {
        TODO("needed - 2")
    }

    override suspend fun getDevice(context: MatrixEndpointContext<GetDevice, Unit, Device>): Device {
        TODO("Not yet implemented")
    }

    override suspend fun updateDevice(context: MatrixEndpointContext<UpdateDevice, UpdateDevice.Request, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun deleteDevices(context: MatrixEndpointContext<DeleteDevices, RequestWithUIA<DeleteDevices.Request>, ResponseWithUIA<Unit>>): ResponseWithUIA<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun deleteDevice(context: MatrixEndpointContext<DeleteDevice, RequestWithUIA<Unit>, ResponseWithUIA<Unit>>): ResponseWithUIA<Unit> {
        TODO("needed - 3")
    }
}