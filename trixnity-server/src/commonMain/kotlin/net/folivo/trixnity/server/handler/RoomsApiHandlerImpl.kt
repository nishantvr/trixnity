package net.folivo.trixnity.server.handler

import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.rooms.*
import net.folivo.trixnity.clientserverapi.server.RoomsApiHandler
import net.folivo.trixnity.core.model.events.ClientEvent
import net.folivo.trixnity.core.model.events.MessageEventContent
import net.folivo.trixnity.core.model.events.RoomAccountDataEventContent
import net.folivo.trixnity.core.model.events.StateEventContent
import net.folivo.trixnity.core.model.events.m.TagEventContent

class RoomsApiHandlerImpl : RoomsApiHandler {
    override suspend fun getEvent(context: MatrixEndpointContext<GetEvent, Unit, ClientEvent.RoomEvent<*>>): ClientEvent.RoomEvent<*> {
        TODO("Not yet implemented")
    }

    override suspend fun getStateEvent(context: MatrixEndpointContext<GetStateEvent, Unit, StateEventContent>): StateEventContent {
        TODO("Not yet implemented")
    }

    override suspend fun getState(context: MatrixEndpointContext<GetState, Unit, List<ClientEvent.RoomEvent.StateEvent<*>>>): List<ClientEvent.RoomEvent.StateEvent<*>> {
        TODO("Not yet implemented")
    }

    override suspend fun getMembers(context: MatrixEndpointContext<GetMembers, Unit, GetMembers.Response>): GetMembers.Response {
        TODO("needed - 1")
    }

    override suspend fun getJoinedMembers(context: MatrixEndpointContext<GetJoinedMembers, Unit, GetJoinedMembers.Response>): GetJoinedMembers.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getEvents(context: MatrixEndpointContext<GetEvents, Unit, GetEvents.Response>): GetEvents.Response {
        TODO("needed - 1")
    }

    override suspend fun getRelations(context: MatrixEndpointContext<GetRelations, Unit, GetRelationsResponse>): GetRelationsResponse {
        TODO("Not yet implemented")
    }

    override suspend fun getRelationsByRelationType(context: MatrixEndpointContext<GetRelationsByRelationType, Unit, GetRelationsResponse>): GetRelationsResponse {
        TODO("Not yet implemented")
    }

    override suspend fun getRelationsByRelationTypeAndEventType(context: MatrixEndpointContext<GetRelationsByRelationTypeAndEventType, Unit, GetRelationsResponse>): GetRelationsResponse {
        TODO("Not yet implemented")
    }

    override suspend fun getThreads(context: MatrixEndpointContext<GetThreads, Unit, GetThreads.Response>): GetThreads.Response {
        TODO("Not yet implemented")
    }

    override suspend fun sendStateEvent(context: MatrixEndpointContext<SendStateEvent, StateEventContent, SendEventResponse>): SendEventResponse {
        TODO("needed - 2")
    }

    override suspend fun sendMessageEvent(context: MatrixEndpointContext<SendMessageEvent, MessageEventContent, SendEventResponse>): SendEventResponse {
        TODO("needed - 2")
    }

    override suspend fun redactEvent(context: MatrixEndpointContext<RedactEvent, RedactEvent.Request, SendEventResponse>): SendEventResponse {
        TODO("needed - 2")
    }

    override suspend fun createRoom(context: MatrixEndpointContext<CreateRoom, CreateRoom.Request, CreateRoom.Response>): CreateRoom.Response {
        TODO("needed - 2")
    }

    override suspend fun setRoomAlias(context: MatrixEndpointContext<SetRoomAlias, SetRoomAlias.Request, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun getRoomAlias(context: MatrixEndpointContext<GetRoomAlias, Unit, GetRoomAlias.Response>): GetRoomAlias.Response {
        TODO("needed - 3")
    }

    override suspend fun getRoomAliases(context: MatrixEndpointContext<GetRoomAliases, Unit, GetRoomAliases.Response>): GetRoomAliases.Response {
        TODO("needed - 3")
    }

    override suspend fun deleteRoomAlias(context: MatrixEndpointContext<DeleteRoomAlias, Unit, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun getJoinedRooms(context: MatrixEndpointContext<GetJoinedRooms, Unit, GetJoinedRooms.Response>): GetJoinedRooms.Response {
        TODO("Not yet implemented")
    }

    override suspend fun inviteUser(context: MatrixEndpointContext<InviteUser, InviteUser.Request, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun kickUser(context: MatrixEndpointContext<KickUser, KickUser.Request, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun banUser(context: MatrixEndpointContext<BanUser, BanUser.Request, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun unbanUser(context: MatrixEndpointContext<UnbanUser, UnbanUser.Request, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun joinRoom(context: MatrixEndpointContext<JoinRoom, JoinRoom.Request, JoinRoom.Response>): JoinRoom.Response {
        TODO("needed - 3")
    }

    override suspend fun knockRoom(context: MatrixEndpointContext<KnockRoom, KnockRoom.Request, KnockRoom.Response>): KnockRoom.Response {
        TODO("Not yet implemented")
    }

    override suspend fun forgetRoom(context: MatrixEndpointContext<ForgetRoom, Unit, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun leaveRoom(context: MatrixEndpointContext<LeaveRoom, LeaveRoom.Request, Unit>) {
        TODO("needed - 3")
    }

    override suspend fun setReceipt(context: MatrixEndpointContext<SetReceipt, SetReceipt.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun setReadMarkers(context: MatrixEndpointContext<SetReadMarkers, SetReadMarkers.Request, Unit>) {
        TODO("needed - 2")
    }

    override suspend fun setTyping(context: MatrixEndpointContext<SetTyping, SetTyping.Request, Unit>) {
        TODO("needed - 2")
    }

    override suspend fun getAccountData(context: MatrixEndpointContext<GetRoomAccountData, Unit, RoomAccountDataEventContent>): RoomAccountDataEventContent {
        TODO("Not yet implemented")
    }

    override suspend fun setAccountData(context: MatrixEndpointContext<SetRoomAccountData, RoomAccountDataEventContent, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getDirectoryVisibility(context: MatrixEndpointContext<GetDirectoryVisibility, Unit, GetDirectoryVisibility.Response>): GetDirectoryVisibility.Response {
        TODO("Not yet implemented")
    }

    override suspend fun setDirectoryVisibility(context: MatrixEndpointContext<SetDirectoryVisibility, SetDirectoryVisibility.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getPublicRooms(context: MatrixEndpointContext<GetPublicRooms, Unit, GetPublicRoomsResponse>): GetPublicRoomsResponse {
        TODO("needed - 3")
    }

    override suspend fun getPublicRoomsWithFilter(context: MatrixEndpointContext<GetPublicRoomsWithFilter, GetPublicRoomsWithFilter.Request, GetPublicRoomsResponse>): GetPublicRoomsResponse {
        TODO("Not yet implemented")
    }

    override suspend fun getTags(context: MatrixEndpointContext<GetRoomTags, Unit, TagEventContent>): TagEventContent {
        TODO("Not yet implemented")
    }

    override suspend fun setTag(context: MatrixEndpointContext<SetRoomTag, TagEventContent.Tag, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteTag(context: MatrixEndpointContext<DeleteRoomTag, Unit, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getEventContext(context: MatrixEndpointContext<GetEventContext, Unit, GetEventContext.Response>): GetEventContext.Response {
        TODO("Not yet implemented")
    }

    override suspend fun reportEvent(context: MatrixEndpointContext<ReportEvent, ReportEvent.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun upgradeRoom(context: MatrixEndpointContext<UpgradeRoom, UpgradeRoom.Request, UpgradeRoom.Response>): UpgradeRoom.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getHierarchy(context: MatrixEndpointContext<GetHierarchy, Unit, GetHierarchy.Response>): GetHierarchy.Response {
        TODO("Not yet implemented")
    }

    override suspend fun timestampToEvent(context: MatrixEndpointContext<TimestampToEvent, Unit, TimestampToEvent.Response>): TimestampToEvent.Response {
        TODO("Not yet implemented")
    }
}