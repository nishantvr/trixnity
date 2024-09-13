package net.folivo.trixnity.client.media.indexeddb

import com.juul.indexeddb.Database
import com.juul.indexeddb.Key
import com.juul.indexeddb.openDatabase
import js.typedarrays.toUint8Array
import net.folivo.trixnity.client.media.MediaStore
import net.folivo.trixnity.utils.ByteArrayFlow
import net.folivo.trixnity.utils.toByteArray
import net.folivo.trixnity.utils.toByteArrayFlow

class IndexedDBMediaStore(val databaseName: String = "trixnity_media") : MediaStore {
    companion object {
        const val MEDIA_OBJECT_STORE_NAME = "media"
    }

    private lateinit var database: Database
    override suspend fun init() {
        database = openDatabase(databaseName, 1) { database, oldVersion, _ ->
            when {
                oldVersion < 1 -> {
                    database.createObjectStore(MEDIA_OBJECT_STORE_NAME)
                }
            }
        }
    }

    override suspend fun addMedia(id: String, content: ByteArrayFlow) {
        val value = content.toByteArray().toUint8Array()
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.put(value, Key(id))
        }
    }

    override suspend fun getMedia(id: String): ByteArrayFlow? =
        database.transaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.get(Key(id))
        }.unsafeCast<ByteArray?>()?.toByteArrayFlow()

    override suspend fun deleteMedia(id: String): Unit =
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.delete(Key(id))
        }

    override suspend fun changeMediaId(oldId: String, newId: String) {
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            val value = store.get(Key(oldId))
            if ((value == null).not()) { // because value != null is true for undefined
                store.put(value, Key(newId))
                store.delete(Key(oldId))
            }
        }
    }

    override suspend fun clearCache(): Unit =
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.clear()
        }

    override suspend fun deleteAll(): Unit =
        database.writeTransaction(MEDIA_OBJECT_STORE_NAME) {
            val store = objectStore(MEDIA_OBJECT_STORE_NAME)
            store.clear()
        }
}