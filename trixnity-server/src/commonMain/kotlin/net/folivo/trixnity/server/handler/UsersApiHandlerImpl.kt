package net.folivo.trixnity.server.handler

import io.ktor.http.*
import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.users.*
import net.folivo.trixnity.clientserverapi.server.UsersApiHandler
import net.folivo.trixnity.core.ErrorResponse
import net.folivo.trixnity.core.MatrixServerException
import net.folivo.trixnity.core.model.events.GlobalAccountDataEventContent
import net.folivo.trixnity.core.model.events.m.PresenceEventContent
import net.folivo.trixnity.server.store.UserStore
import net.folivo.trixnity.utils.nextString
import kotlin.random.Random

class UsersApiHandlerImpl(
    private val userStore: UserStore,
) : UsersApiHandler {
    override suspend fun getDisplayName(context: MatrixEndpointContext<GetDisplayName, Unit, GetDisplayName.Response>): GetDisplayName.Response {
        TODO("Not yet implemented")
    }

    override suspend fun setDisplayName(context: MatrixEndpointContext<SetDisplayName, SetDisplayName.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getAvatarUrl(context: MatrixEndpointContext<GetAvatarUrl, Unit, GetAvatarUrl.Response>): GetAvatarUrl.Response {
        TODO("Not yet implemented")
    }

    override suspend fun setAvatarUrl(context: MatrixEndpointContext<SetAvatarUrl, SetAvatarUrl.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun getProfile(context: MatrixEndpointContext<GetProfile, Unit, GetProfile.Response>): GetProfile.Response =
        when (val userResult = userStore.getUserByUserId(context.endpoint.userId)) {
            is UserStore.GetUserResult.Success -> {
                val user = userResult.value
                GetProfile.Response(
                    displayName = user.displayName,
                    avatarUrl = user.avatarUrl,
                )
            }

            UserStore.GetUserResult.NotFound -> throw MatrixServerException(
                HttpStatusCode.NotFound,
                ErrorResponse.NotFound("user not found")
            )
        }

    override suspend fun getPresence(context: MatrixEndpointContext<GetPresence, Unit, PresenceEventContent>): PresenceEventContent {
        TODO("Not yet implemented")
    }

    override suspend fun setPresence(context: MatrixEndpointContext<SetPresence, SetPresence.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun sendToDevice(context: MatrixEndpointContext<SendToDevice, SendToDevice.Request, Unit>) {
        TODO("needed - 2")
    }

    override suspend fun getFilter(context: MatrixEndpointContext<GetFilter, Unit, Filters>): Filters {
        TODO("Not yet implemented")
    }

    override suspend fun setFilter(context: MatrixEndpointContext<SetFilter, Filters, SetFilter.Response>): SetFilter.Response {
        // FIXME
        return SetFilter.Response(Random.nextString(12))
    }

    override suspend fun getAccountData(context: MatrixEndpointContext<GetGlobalAccountData, Unit, GlobalAccountDataEventContent>): GlobalAccountDataEventContent {
        TODO("Not yet implemented")
    }

    override suspend fun setAccountData(context: MatrixEndpointContext<SetGlobalAccountData, GlobalAccountDataEventContent, Unit>) {
        TODO("needed - 2")
    }

    override suspend fun searchUsers(context: MatrixEndpointContext<SearchUsers, SearchUsers.Request, SearchUsers.Response>): SearchUsers.Response {
        TODO("Not yet implemented")
    }
}