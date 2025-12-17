package net.folivo.trixnity.client.store.repository.indexeddb


import js.objects.unsafeJso
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.store.KeyChainLink
import net.folivo.trixnity.client.store.repository.KeyChainLinkRepository
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.core.model.keys.Key
import web.events.EventHandler
import web.idb.IDBDatabase
import kotlin.js.JsAny

@Serializable
data class IndexedDBKeyChainLink(
    val signingUserId: String,
    val signingKeyId: String,
    val signingKeyValue: String,
    val signedUserId: String,
    val signedKeyId: String,
    val signedKeyValue: String,
)

@OptIn(ExperimentalSerializationApi::class)
internal class IndexedDBKeyChainLinkRepository(
    val json: Json,
) : KeyChainLinkRepository, IndexedDBRepository(objectStoreName) {
    companion object {
        const val objectStoreName = "key_chain_link"
        fun migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 1) {
                database.createObjectStore(
                    objectStoreName,
                    unsafeJso {
                        keyPath = jsStringArrayOf(
                            "signingUserId",
                            "signingKeyId",
                            "signingKeyValue",
                            "signedUserId",
                            "signedKeyId",
                            "signedKeyValue"
                        )
                    }
                ).apply {
                    createIndex("signing", jsStringArrayOf("signingUserId", "signingKeyId", "signingKeyValue"), unsafeJso { unique = false })
                    createIndex("signed", jsStringArrayOf("signedUserId", "signedKeyId", "signedKeyValue"), unsafeJso { unique = false })
                }
            }
        }
    }

    override suspend fun save(keyChainLink: KeyChainLink) {
        val value = json.encodeToDynamic(
            IndexedDBKeyChainLink.serializer(),
            IndexedDBKeyChainLink(
                signingUserId = keyChainLink.signingUserId.full,
                signingKeyId = keyChainLink.signingKey.id ?: "",
                signingKeyValue = keyChainLink.signingKey.value.value,
                signedUserId = keyChainLink.signedUserId.full,
                signedKeyId = keyChainLink.signedKey.id ?: "",
                signedKeyValue = keyChainLink.signedKey.value.value,
            )
        )
        withIndexedDBWrite { store ->
            store.put(value)
        }
    }

    override suspend fun getBySigningKey(signingUserId: UserId, signingKey: Key.Ed25519Key): Set<KeyChainLink> {
        val result = mutableListOf<JsAny?>()

        withIndexedDBRead { store ->
            store.index("signing")
                .openCursor(
                    IDBValidKey(
                        signingUserId.full,
                        signingKey.id,
                        signingKey.value.value
                    ),
                )
                .onsuccess = EventHandler { event ->
                val cursor = event.target.result ?: return@EventHandler
                result.add(cursor.value)
                cursor.`continue`()
            }
        }

        return result.asSequence()
            .mapNotNull { json.decodeFromDynamicNullable(IndexedDBKeyChainLink.serializer(),it) }
            .map {
                KeyChainLink(
                        signingUserId = UserId(it.signingUserId),
                        signingKey = Key.Ed25519Key(it.signingKeyId, it.signingKeyValue),
                        signedUserId = UserId(it.signedUserId),
                        signedKey = Key.Ed25519Key(it.signedKeyId, it.signedKeyValue),
                    )
            }
            .toSet()
    }

    override suspend fun deleteBySignedKey(signedUserId: UserId, signedKey: Key.Ed25519Key) {
        withIndexedDBWrite { store ->
            store.index("signed").openKeyCursor(IDBValidKey())
        }

        withIndexedDBWrite { store ->
            store.index("signed")
                .openKeyCursor(
                    IDBValidKey(signedUserId.full, signedKey.id, signedKey.value.value),
                )
                .onsuccess = EventHandler { event ->
                    val cursor = event.target.result ?: return@EventHandler
                    store.delete(cursor.primaryKey)
                cursor.`continue`()
            }
        }
    }

    override suspend fun deleteAll(): Unit = withIndexedDBWrite { store ->
        store.clear()
    }
}