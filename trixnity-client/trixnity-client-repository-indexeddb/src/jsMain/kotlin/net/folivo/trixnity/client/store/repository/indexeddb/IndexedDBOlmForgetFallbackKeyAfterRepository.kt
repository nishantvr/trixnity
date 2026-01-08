package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.repository.OlmForgetFallbackKeyAfterRepository
import net.folivo.trixnity.idb.utils.WrappedTransaction
import web.idb.IDBDatabase
import kotlin.time.Instant

internal class IndexedDBOlmForgetFallbackKeyAfterRepository(
    json: Json,
) : OlmForgetFallbackKeyAfterRepository,
    IndexedDBFullRepository<Long, Instant>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it.toString()) },
        valueSerializer = serializer(),
        json = json
    ) {
    companion object {
        const val objectStoreName = "olm_forget_fallback_key_after"
        fun WrappedTransaction.migrate(database: IDBDatabase, oldVersion: Int) {
            if (oldVersion < 1) createIndexedDBMinimalStoreRepository(database, objectStoreName)
        }
    }
}