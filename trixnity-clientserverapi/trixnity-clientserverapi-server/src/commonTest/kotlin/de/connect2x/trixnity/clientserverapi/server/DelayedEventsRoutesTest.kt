package de.connect2x.trixnity.clientserverapi.server

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.resetAnswers
import dev.mokkery.resetCalls
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import de.connect2x.trixnity.api.server.matrixApiServer
import de.connect2x.trixnity.clientserverapi.model.delayed.GetDelayedEvents
import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.model.UserId
import de.connect2x.trixnity.core.serialization.createMatrixEventJson
import de.connect2x.trixnity.core.serialization.events.EventContentSerializerMappings
import de.connect2x.trixnity.core.serialization.events.default
import de.connect2x.trixnity.test.utils.TrixnityBaseTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(MSC4140::class)
class DelayedEventsRoutesTest : TrixnityBaseTest() {
    private val json = createMatrixEventJson()
    private val mapping = EventContentSerializerMappings.default
    private val handlerMock = mock<DelayedEventsApiHandler>()

    private fun ApplicationTestBuilder.initCut() {
        application {
            installMatrixAccessTokenAuth {
                authenticationFunction = AccessTokenAuthenticationFunction {
                    AccessTokenAuthenticationFunctionResult(
                        MatrixClientPrincipal(
                            UserId("user", "server"),
                            "deviceId"
                        ),
                        null
                    )
                }
            }
            matrixApiServer(json) {
                delayedEventsApiRoutes(handlerMock, json, mapping)
            }
        }
    }

    @BeforeTest
    fun beforeTest() {
        resetAnswers(handlerMock)
        resetCalls(handlerMock)
    }

    @Test
    fun shouldGetDelayedEventsWithoutAuth() = testApplication {
        initCut()
        everySuspend { handlerMock.getDelayedEvents(any()) }
            .returns(GetDelayedEvents.Response())

        val response = client.get("/_matrix/client/unstable/org.matrix.msc4140/delayed_events")

        response.status shouldBe HttpStatusCode.OK

        verifySuspend {
            handlerMock.getDelayedEvents(any())
        }
    }
}