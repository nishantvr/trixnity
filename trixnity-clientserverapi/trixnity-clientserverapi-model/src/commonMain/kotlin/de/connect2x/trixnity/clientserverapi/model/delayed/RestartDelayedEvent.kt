package de.connect2x.trixnity.clientserverapi.model.delayed

import de.connect2x.trixnity.core.Auth
import de.connect2x.trixnity.core.AuthRequired
import de.connect2x.trixnity.core.HttpMethod
import de.connect2x.trixnity.core.HttpMethodType.POST
import de.connect2x.trixnity.core.MSC4140
import de.connect2x.trixnity.core.MatrixEndpoint
import io.ktor.resources.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @see <a href="https://github.com/matrix-org/matrix-spec-proposals/pull/4140">MSC4140</a>
 */
@MSC4140
@Serializable
@Resource("/_matrix/client/unstable/org.matrix.msc4140/delayed_events/{delayId}/restart")
@HttpMethod(POST)
@Auth(AuthRequired.NO)
data class RestartDelayedEvent(
    @SerialName("delayId") val delayId: String,
) : MatrixEndpoint<Unit, Unit>