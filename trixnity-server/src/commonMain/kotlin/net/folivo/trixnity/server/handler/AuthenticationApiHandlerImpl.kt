package net.folivo.trixnity.server.handler

import io.ktor.http.*
import io.ktor.server.request.*
import net.folivo.trixnity.api.server.MatrixEndpointContext
import net.folivo.trixnity.clientserverapi.model.authentication.*
import net.folivo.trixnity.clientserverapi.model.uia.AuthenticationType
import net.folivo.trixnity.clientserverapi.model.uia.RequestWithUIA
import net.folivo.trixnity.clientserverapi.model.uia.ResponseWithUIA
import net.folivo.trixnity.clientserverapi.model.uia.UIAState
import net.folivo.trixnity.clientserverapi.server.AuthenticationApiHandler
import net.folivo.trixnity.core.ErrorResponse
import net.folivo.trixnity.core.MatrixRegex
import net.folivo.trixnity.core.MatrixServerException
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.crypto.core.SecureRandom
import net.folivo.trixnity.crypto.core.generatePbkdf2Sha512
import net.folivo.trixnity.server.MatrixServerConfiguration
import net.folivo.trixnity.server.store.User
import net.folivo.trixnity.server.store.UserDevice
import net.folivo.trixnity.server.store.UserStore
import net.folivo.trixnity.utils.nextString
import okio.ByteString.Companion.toByteString
import kotlin.random.Random


class AuthenticationApiHandlerImpl(
    private val configs: List<MatrixServerConfiguration>,
    private val userStore: UserStore
) : AuthenticationApiHandler {

    override suspend fun whoAmI(context: MatrixEndpointContext<WhoAmI, Unit, WhoAmI.Response>): WhoAmI.Response {
        TODO("Not implemented yet")
    }

    override suspend fun isRegistrationTokenValid(context: MatrixEndpointContext<IsRegistrationTokenValid, Unit, IsRegistrationTokenValid.Response>): IsRegistrationTokenValid.Response {
        TODO("Not yet implemented")
    }

    override suspend fun isUsernameAvailable(context: MatrixEndpointContext<IsUsernameAvailable, Unit, IsUsernameAvailable.Response>): IsUsernameAvailable.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getEmailRequestTokenForPassword(context: MatrixEndpointContext<GetEmailRequestTokenForPassword, GetEmailRequestTokenForPassword.Request, GetEmailRequestTokenForPassword.Response>): GetEmailRequestTokenForPassword.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getEmailRequestTokenForRegistration(context: MatrixEndpointContext<GetEmailRequestTokenForRegistration, GetEmailRequestTokenForRegistration.Request, GetEmailRequestTokenForRegistration.Response>): GetEmailRequestTokenForRegistration.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getMsisdnRequestTokenForPassword(context: MatrixEndpointContext<GetMsisdnRequestTokenForPassword, GetMsisdnRequestTokenForPassword.Request, GetMsisdnRequestTokenForPassword.Response>): GetMsisdnRequestTokenForPassword.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getMsisdnRequestTokenForRegistration(context: MatrixEndpointContext<GetMsisdnRequestTokenForRegistration, GetMsisdnRequestTokenForRegistration.Request, GetMsisdnRequestTokenForRegistration.Response>): GetMsisdnRequestTokenForRegistration.Response {
        TODO("Not yet implemented")
    }

    override suspend fun register(context: MatrixEndpointContext<Register, RequestWithUIA<Register.Request>, ResponseWithUIA<Register.Response>>): ResponseWithUIA<Register.Response> {
        val kind = context.endpoint.kind
        if (kind != null && kind != AccountType.USER) {
            throw MatrixServerException(
                statusCode = HttpStatusCode.BadRequest,
                errorResponse = ErrorResponse.Unknown("Account type not supported")
            )
        }

        val request = context.requestBody.request
        val inhibitLogin = request.inhibitLogin ?: false
        val refreshToken = request.refreshToken ?: false // TODO
        if (inhibitLogin) {
            throw MatrixServerException(
                statusCode = HttpStatusCode.BadRequest,
                errorResponse = ErrorResponse.Unknown("Inhibit login not supported")
            )
        }
        val username = (request.username ?: Random.nextString(12)).lowercase()
        if (MatrixRegex.userIdLocalpart.matches(username).not()) {
            throw MatrixServerException(
                statusCode = HttpStatusCode.BadRequest,
                errorResponse = ErrorResponse.Unknown("Username not allowed")
            )
        }
        val passwordSalt = SecureRandom.nextBytes(64)
        val givenPassword = request.password
            ?: return ResponseWithUIA.Step(
                UIAState(flows = setOf(UIAState.FlowInformation(listOf(AuthenticationType.Dummy))))
            )
        val password = generatePbkdf2Sha512(givenPassword, passwordSalt, 200_000, 32 * 8)
        val deviceId = request.deviceId ?: Random.nextString(6)
        val initialDeviceDisplayName = request.initialDeviceDisplayName
        val serverName = context.call.request.host()
        val userId = UserId(username, serverName)
        val accessToken = SecureRandom.nextString(32)
        userStore.createUser(
            User(
                userId = userId,
                username = username,
                password = password.toByteString().base64(),
                passwordSalt = passwordSalt.toByteString().base64(),
                accessToken = accessToken,
                devices = setOf(
                    UserDevice(
                        userId = userId,
                        deviceId = deviceId,
                        deviceName = initialDeviceDisplayName,
                    )
                ),
                displayName = null,
                avatarUrl = null,
            )
        )
        return ResponseWithUIA.Success(
            Register.Response(
                userId = userId,
                deviceId = deviceId,
                accessToken = accessToken,
            )
        )
    }

    override suspend fun getLoginTypes(context: MatrixEndpointContext<GetLoginTypes, Unit, GetLoginTypes.Response>): GetLoginTypes.Response =
        GetLoginTypes.Response(setOf(LoginType.Password))

    override suspend fun login(context: MatrixEndpointContext<Login, Login.Request, Login.Response>): Login.Response {
        when (context.requestBody.type) {
            is LoginType.Password -> {
                val password = context.requestBody.password
                    ?: throw MatrixServerException(
                        statusCode = HttpStatusCode.BadRequest,
                        errorResponse = ErrorResponse.Unknown("No password given.")
                    )

                val identifier = context.requestBody.identifier
                    ?: throw MatrixServerException(
                        statusCode = HttpStatusCode.BadRequest,
                        errorResponse = ErrorResponse.Unknown("No identifier given.")
                    )

                when (identifier) {
                    is IdentifierType.User -> {

                    }

                    else -> throw MatrixServerException(
                        statusCode = HttpStatusCode.BadRequest,
                        errorResponse = ErrorResponse.Unknown("Bad identifier type.")
                    )
                }

            }

            else -> throw MatrixServerException(
                statusCode = HttpStatusCode.BadRequest,
                errorResponse = ErrorResponse.Unknown("Bad login type.")
            )
        }

        TODO("needed - 1")
    }


    override suspend fun logout(context: MatrixEndpointContext<Logout, Unit, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun logoutAll(context: MatrixEndpointContext<LogoutAll, Unit, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun deactivateAccount(context: MatrixEndpointContext<DeactivateAccount, RequestWithUIA<DeactivateAccount.Request>, ResponseWithUIA<DeactivateAccount.Response>>): ResponseWithUIA<DeactivateAccount.Response> {
        TODO("Not yet implemented")
    }

    override suspend fun changePassword(context: MatrixEndpointContext<ChangePassword, RequestWithUIA<ChangePassword.Request>, ResponseWithUIA<Unit>>): ResponseWithUIA<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getThirdPartyIdentifiers(context: MatrixEndpointContext<GetThirdPartyIdentifiers, Unit, GetThirdPartyIdentifiers.Response>): GetThirdPartyIdentifiers.Response {
        TODO("Not yet implemented")
    }

    override suspend fun addThirdPartyIdentifiers(context: MatrixEndpointContext<AddThirdPartyIdentifiers, RequestWithUIA<AddThirdPartyIdentifiers.Request>, ResponseWithUIA<Unit>>): ResponseWithUIA<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun bindThirdPartyIdentifiers(context: MatrixEndpointContext<BindThirdPartyIdentifiers, BindThirdPartyIdentifiers.Request, Unit>) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteThirdPartyIdentifiers(context: MatrixEndpointContext<DeleteThirdPartyIdentifiers, DeleteThirdPartyIdentifiers.Request, DeleteThirdPartyIdentifiers.Response>): DeleteThirdPartyIdentifiers.Response {
        TODO("Not yet implemented")
    }

    override suspend fun unbindThirdPartyIdentifiers(context: MatrixEndpointContext<UnbindThirdPartyIdentifiers, UnbindThirdPartyIdentifiers.Request, UnbindThirdPartyIdentifiers.Response>): UnbindThirdPartyIdentifiers.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getOIDCRequestToken(context: MatrixEndpointContext<GetOIDCRequestToken, Unit, GetOIDCRequestToken.Response>): GetOIDCRequestToken.Response {
        TODO("Not yet implemented")
    }

    override suspend fun refresh(context: MatrixEndpointContext<Refresh, Refresh.Request, Refresh.Response>): Refresh.Response {
        TODO("Not yet implemented")
    }

    override suspend fun getToken(context: MatrixEndpointContext<GetToken, RequestWithUIA<Unit>, ResponseWithUIA<GetToken.Response>>): ResponseWithUIA<GetToken.Response> {
        TODO("Not yet implemented")
    }

}