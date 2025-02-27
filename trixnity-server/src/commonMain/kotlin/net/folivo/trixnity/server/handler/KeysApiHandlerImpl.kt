package net.folivo.trixnity.server.handler

import kotlinx.serialization.json.JsonElement
import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.keys.*
import net.folivo.trixnity.clientserverapi.model.uia.RequestWithUIA
import net.folivo.trixnity.clientserverapi.model.uia.ResponseWithUIA
import net.folivo.trixnity.clientserverapi.server.KeysApiHandler
import net.folivo.trixnity.clientserverapi.server.matrixClientPrincipal
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.core.model.keys.Keys
import net.folivo.trixnity.core.model.keys.RoomKeyBackup
import net.folivo.trixnity.core.model.keys.RoomKeyBackupData
import net.folivo.trixnity.core.model.keys.RoomsKeyBackup
import net.folivo.trixnity.server.store.KeysStore

class KeysApiHandlerImpl(private val keysStore: KeysStore) : KeysApiHandler {
    override suspend fun setKeys(context: MatrixEndpointContext<SetKeys, SetKeys.Request, SetKeys.Response>): SetKeys.Response {
        val (userId, deviceId) = context.call.matrixClientPrincipal()

        // TODO: check signatures?
        val deviceKeys = context.requestBody.deviceKeys?.signed
        val fallbackKeys = context.requestBody.fallbackKeys?.keys ?: setOf()
        val onetimeKeys = context.requestBody.oneTimeKeys?.keys ?: setOf()

        deviceKeys?.also { keysStore.setDeviceKeys(userId, deviceId, it) }
        keysStore.setOneTimeKeys(userId, deviceId, Keys(fallbackKeys + onetimeKeys))

        return SetKeys.Response(
            mapOf() // TODO count
        )
    }

    override suspend fun getKeys(context: MatrixEndpointContext<GetKeys, GetKeys.Request, GetKeys.Response>): GetKeys.Response {
        TODO("needed - 1")
    }

    override suspend fun claimKeys(context: MatrixEndpointContext<ClaimKeys, ClaimKeys.Request, ClaimKeys.Response>): ClaimKeys.Response {
        TODO("needed - 2")
    }

    override suspend fun getKeyChanges(context: MatrixEndpointContext<GetKeyChanges, Unit, GetKeyChanges.Response>): GetKeyChanges.Response {
        TODO("Not yet implemented")
    }

    override suspend fun setCrossSigningKeys(context: MatrixEndpointContext<SetCrossSigningKeys, RequestWithUIA<SetCrossSigningKeys.Request>, ResponseWithUIA<Unit>>): ResponseWithUIA<Unit> {
//        val userId = requireNotNull(context.call.principal<UserIdPrincipal>()?.name?.let(::UserId))
//        val masterKey = context.requestBody.request.masterKey?.signed?.keys?.firstOrNull()
//        if (masterKey != null) {
//            keysStore.setMasterKey(userId, masterKey)
//        }
//
//        val userSigningKeys = context.requestBody.request.userSigningKey?.signed?.keys
//        if (userSigningKeys != null) {
//            keysStore.addUserSigningKeys(userId, userSigningKeys)
//        }
//
//        val selfSigningKeys = context.requestBody.request.selfSigningKey?.signed?.keys
//        if (selfSigningKeys != null) {
//            keysStore.addCrossSigningKeys(userId, selfSigningKeys)
//        }
        TODO("needed - 1")
    }

    override suspend fun addSignatures(context: MatrixEndpointContext<AddSignatures, Map<UserId, Map<String, JsonElement>>, AddSignatures.Response>): AddSignatures.Response {
        TODO("needed - 1")
    }

    override suspend fun getRoomsKeyBackup(context: MatrixEndpointContext<GetRoomsKeyBackup, Unit, RoomsKeyBackup>): RoomsKeyBackup {
        TODO("Not yet implemented")
    }

    override suspend fun getRoomKeyBackup(context: MatrixEndpointContext<GetRoomKeyBackup, Unit, RoomKeyBackup>): RoomKeyBackup {
        TODO("Not yet implemented")
    }

    override suspend fun getRoomKeyBackupData(context: MatrixEndpointContext<GetRoomKeyBackupData, Unit, RoomKeyBackupData>): RoomKeyBackupData {
        TODO("needed - 2")
    }

    override suspend fun setRoomsKeyBackup(context: MatrixEndpointContext<SetRoomsKeyBackup, RoomsKeyBackup, SetRoomKeysResponse>): SetRoomKeysResponse {
        TODO("Not yet implemented")
    }

    override suspend fun setRoomKeyBackup(context: MatrixEndpointContext<SetRoomKeyBackup, RoomKeyBackup, SetRoomKeysResponse>): SetRoomKeysResponse {
        TODO("Not yet implemented")
    }

    override suspend fun setRoomKeyBackupData(context: MatrixEndpointContext<SetRoomKeyBackupData, RoomKeyBackupData, SetRoomKeysResponse>): SetRoomKeysResponse {
        TODO("needed - 2")
    }

    override suspend fun deleteRoomsKeyBackup(context: MatrixEndpointContext<DeleteRoomsKeyBackup, Unit, DeleteRoomKeysResponse>): DeleteRoomKeysResponse {
        TODO("Not yet implemented")
    }

    override suspend fun deleteRoomKeyBackup(context: MatrixEndpointContext<DeleteRoomKeyBackup, Unit, DeleteRoomKeysResponse>): DeleteRoomKeysResponse {
        TODO("Not yet implemented")
    }

    override suspend fun deleteRoomKeyBackupData(context: MatrixEndpointContext<DeleteRoomKeyBackupData, Unit, DeleteRoomKeysResponse>): DeleteRoomKeysResponse {
        TODO("Not yet implemented")
    }

    override suspend fun getRoomKeyBackupVersion(context: MatrixEndpointContext<GetRoomKeyBackupVersion, Unit, GetRoomKeysBackupVersionResponse>): GetRoomKeysBackupVersionResponse {
        TODO("needed - 2")
    }

    override suspend fun getRoomKeyBackupVersionByVersion(context: MatrixEndpointContext<GetRoomKeyBackupVersionByVersion, Unit, GetRoomKeysBackupVersionResponse>): GetRoomKeysBackupVersionResponse {
        TODO("Not yet implemented")
    }

    override suspend fun setRoomKeyBackupVersion(context: MatrixEndpointContext<SetRoomKeyBackupVersion, SetRoomKeyBackupVersionRequest, SetRoomKeyBackupVersion.Response>): SetRoomKeyBackupVersion.Response {
        TODO("needed - 2")
    }

    override suspend fun setRoomKeyBackupVersionByVersion(context: MatrixEndpointContext<SetRoomKeyBackupVersionByVersion, SetRoomKeyBackupVersionRequest, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteRoomKeyBackupVersion(context: MatrixEndpointContext<DeleteRoomKeyBackupVersion, Unit, Unit>) {
        TODO("Not yet implemented")
    }
}