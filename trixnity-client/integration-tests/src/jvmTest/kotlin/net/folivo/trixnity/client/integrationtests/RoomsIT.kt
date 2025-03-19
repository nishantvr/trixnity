package net.folivo.trixnity.client.integrationtests

import io.kotest.matchers.shouldBe
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import net.folivo.trixnity.client.store.membership
import net.folivo.trixnity.client.store.repository.exposed.createExposedRepositoriesModule
import net.folivo.trixnity.client.user
import net.folivo.trixnity.core.ClientEventEmitter.Priority
import net.folivo.trixnity.core.model.events.m.room.Membership.JOIN
import net.folivo.trixnity.core.model.events.m.room.Membership.LEAVE
import net.folivo.trixnity.core.subscribeAsFlow
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@Testcontainers
class RoomsIT {

    private lateinit var client1: StartedClient
    private lateinit var client2: StartedClient

    @Container
    val synapseDocker = synapseDocker()

    @BeforeTest
    fun beforeEach(): Unit = runBlocking {
        val baseUrl = URLBuilder(
            protocol = URLProtocol.HTTP,
            host = synapseDocker.host,
            port = synapseDocker.firstMappedPort
        ).build()

        client1 =
            registerAndStartClient("client1", "user1", baseUrl, createExposedRepositoriesModule(newDatabase()))
        client2 = startClient("client2", "user1", baseUrl, createExposedRepositoriesModule(newDatabase()))
    }

    @AfterTest
    fun afterEach() {
        client1.client.close()
        client2.client.close()
    }

    @Test
    fun shouldIncludeLeaveRooms(): Unit = runBlocking(Dispatchers.Default) {
        withTimeout(30_000) {
            val userId = client1.client.userId

            val room1 = client1.client.api.room.createRoom().getOrThrow()
            client1.client.user.getById(room1, userId).first { it?.membership == JOIN }
            client2.client.user.getById(room1, userId).first { it?.membership == JOIN }

            client1.client.api.room.leaveRoom(room1)
            client1.client.user.getById(room1, userId).first { it?.membership == LEAVE }
            client2.client.user.getById(room1, userId).first { it?.membership == LEAVE }

            val sync1 =
                async { client1.client.api.sync.subscribeAsFlow(priority = Priority.LAST).first().syncResponse }
            val sync2 =
                async { client1.client.api.sync.subscribeAsFlow(priority = Priority.LAST).first().syncResponse }
            client2.client.api.room.createRoom().getOrThrow() // trigger sync
            println(sync1.await().room?.leave)
            println(sync2.await().room?.leave)

            client1.client.user.getById(room1, userId).first()?.membership shouldBe LEAVE
            client2.client.user.getById(room1, userId).first()?.membership shouldBe LEAVE

            val sync3 =
                async { client1.client.api.sync.subscribeAsFlow(priority = Priority.LAST).first().syncResponse }
            val sync4 =
                async { client1.client.api.sync.subscribeAsFlow(priority = Priority.LAST).first().syncResponse }
            client1.client.api.room.forgetRoom(room1)
            client2.client.api.room.createRoom().getOrThrow() // trigger sync
            println("after forget")
            println(sync3.await().room?.leave) // TODO expect an empty list, but was null
            println(sync4.await().room?.leave) // TODO expect an empty list, but was null
            client1.client.user.getById(room1, userId).first { it == null }
            client2.client.user.getById(room1, userId).first { it == null }
        }
    }
}