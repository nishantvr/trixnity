package net.folivo.trixnity.client.store.repository.indexeddb

import com.juul.indexeddb.Database
import com.juul.indexeddb.VersionChangeTransaction
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import net.folivo.trixnity.client.store.Account
import net.folivo.trixnity.client.store.repository.AccountRepository
import kotlin.reflect.typeOf

internal class IndexedDBAccountRepository(json: Json) : AccountRepository,
    IndexedDBFullRepository<Long, Account>(
        objectStoreName = objectStoreName,
        keySerializer = { arrayOf(it.toString()) },
        valueSerializer = try {
            json.serializersModule.serializer(typeOf<Account>()) as KSerializer<Account>
        } catch (t: Throwable) {
            println(t.stackTraceToString())
            throw t
        },
        json = json
    ) {
    companion object {
        const val objectStoreName = "account"
        fun VersionChangeTransaction.migrate(database: Database, oldVersion: Int) {
            if (oldVersion < 1) createIndexedDBMinimalStoreRepository(database, objectStoreName)
        }
    }
}