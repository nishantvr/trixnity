package net.folivo.trixnity.server

import io.ktor.server.auth.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import net.folivo.trixnity.clientserverapi.server.AccessTokenAuthenticationFunctionResult
import net.folivo.trixnity.clientserverapi.server.MatrixClientPrincipal
import net.folivo.trixnity.clientserverapi.server.matrixClientServerApiServer
import net.folivo.trixnity.clientserverapi.server.matrixClientServerApiServerRoutes
import net.folivo.trixnity.server.handler.*
import net.folivo.trixnity.server.store.InMemoryUserStoreImpl
import net.folivo.trixnity.server.store.MemoryKeysStoreImpl
import net.folivo.trixnity.server.store.UserStore

suspend fun main(args: Array<String>) {
    val configs = listOf(
        MatrixServerConfiguration(url = "localhost:8080")
    )
    embeddedServer(
        CIO,
        port = 8080, // This is the port on which Ktor is listening
        host = "0.0.0.0",
    ) {
        val userStore = InMemoryUserStoreImpl()
        // FIXME plugin, that checks host via context.findMatrixServerConfiguration(configs)
        matrixClientServerApiServer(
            accessTokenAuthenticationFunction = {
                when (val userResult = userStore.getUserByAccessToken(it.accessToken)) { // TODO cache
                    is UserStore.GetUserResult.Success -> {
                        val user = userResult.value
                        AccessTokenAuthenticationFunctionResult(
                            principal = MatrixClientPrincipal(user.userId, user.accessToken),
                            cause = null,
                            softLogout = false
                        )
                    }

                    UserStore.GetUserResult.NotFound -> {
                        AccessTokenAuthenticationFunctionResult(
                            principal = null,
                            cause = AuthenticationFailedCause.InvalidCredentials,
                            softLogout = false
                        )
                    }
                }
            }
        ) {
            matrixClientServerApiServerRoutes(
                appserviceApiHandler = AppServiceApiHandlerImpl(),
                authenticationApiHandler = AuthenticationApiHandlerImpl(configs, userStore),
                devicesApiHandler = DevicesApiHandlerImpl(),
                discoveryApiHandler = DiscoveryApiHandlerImpl(),
                keysApiHandler = KeysApiHandlerImpl(MemoryKeysStoreImpl()),
                mediaApiHandler = MediaApiHandlerImpl(configs),
                pushApiHandler = PushApiHandlerImpl(),
                roomsApiHandler = RoomsApiHandlerImpl(),
                serverApiHandler = ServerApiHandlerImpl(),
                syncApiHandler = SyncApiHandlerImpl(),
                usersApiHandler = UsersApiHandlerImpl(userStore),
            )
        }
    }.start(wait = true)
}