package net.folivo.trixnity.client.store.repository.indexeddb

import js.objects.unsafeJso
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.repository.InboundMegolmSessionRepository
import net.folivo.trixnity.client.store.repository.InboundMegolmSessionRepositoryKey
import net.folivo.trixnity.crypto.olm.StoredInboundMegolmSession
import web.events.EventHandler
import web.idb.IDBDatabase
import web.idb.IDBValidKey
import kotlin.js.JsAny

@Serializable
data class IndexedDBInboundMegolmSession(
    val value: StoredInboundMegolmSession,
    val hasBeenBackedUp: Int,
)

fun IndexedDBInboundMegolmSession.toStoredInboundMegolmSession() = value

fun StoredInboundMegolmSession.toIndexedDBInboundMegolmSession() =
    IndexedDBInboundMegolmSession(
        value = this,
        hasBeenBackedUp = if (hasBeenBackedUp) 1 else 0,
    )

internal class IndexedDBInboundMegolmSessionRepository(
    private val json: Json,
) : InboundMegolmSessionRepository, IndexedDBRepository(objectStoreName) {

    // We need this, because hasBeenBackedUp cannot be indexed as boolean.
    private val internalRepository =
        object : IndexedDBFullRepository<InboundMegolmSessionRepositoryKey, IndexedDBInboundMegolmSession>(
            objectStoreName = objectStoreName,
            keySerializer = { arrayOf(it.roomId.full, it.sessionId) },
            valueSerializer = serializer(),
            json = json
        ) {
            override fun serializeKey(key: InboundMegolmSessionRepositoryKey): String =
                this@IndexedDBInboundMegolmSessionRepository.serializeKey(key)
        }

    companion object {
        const val objectStoreName = "inbound_megolm_session"
        fun migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 1) {
                database.createObjectStore(objectStoreName).apply {
                    createIndex("hasBeenBackedUp", "hasBeenBackedUp", unsafeJso { unique = false })
                }
            }
        }
    }

    override suspend fun getByNotBackedUp(): Set<StoredInboundMegolmSession> {
        val result = mutableListOf<JsAny?>()

        withIndexedDBRead { store ->
            store.index("hasBeenBackedUp")
                .openCursor(IDBValidKey(0))
                .onsuccess = EventHandler { event ->
                    val cursor = event.target.result ?: return@EventHandler
                    result.add(cursor.value)
                    cursor.`continue`()

                }
        }

        return result
            .asSequence()
            .mapNotNull { json.decodeFromDynamicNullable(internalRepository.valueSerializer, it) }
            .map { it.toStoredInboundMegolmSession() }
            .toSet()
    }

    override suspend fun get(key: InboundMegolmSessionRepositoryKey): StoredInboundMegolmSession? =
        internalRepository.get(key)?.toStoredInboundMegolmSession()

    override suspend fun getAll(): List<StoredInboundMegolmSession> =
        internalRepository.getAll().map { it.toStoredInboundMegolmSession() }

    override suspend fun save(key: InboundMegolmSessionRepositoryKey, value: StoredInboundMegolmSession) =
        internalRepository.save(key, value.toIndexedDBInboundMegolmSession())

    override suspend fun delete(key: InboundMegolmSessionRepositoryKey) =
        internalRepository.delete(key)

    override suspend fun deleteAll() =
        internalRepository.deleteAll()
}