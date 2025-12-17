package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import net.folivo.trixnity.client.store.repository.RepositoryTransactionManager
import web.events.EventHandler
import web.idb.IDBDatabase
import web.idb.IDBObjectStore
import web.idb.IDBTransactionMode
import web.idb.readwrite
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.resume

class IndexedDBReadTransaction(
    val database: IDBDatabase,
) : CoroutineContext.Element {
    override val key: CoroutineContext.Key<*> = Key

    companion object Key : CoroutineContext.Key<IndexedDBReadTransaction>
}

class IndexedDbWriteOperation(
    val objectStoreName: String,
    val operation: (IDBObjectStore) -> Unit,
)

class IndexedDBWriteTransaction(
    val database: IDBDatabase,
    val testMode: Boolean,
) : CoroutineContext.Element {
    override val key: CoroutineContext.Key<*> = Key

    companion object Key : CoroutineContext.Key<IndexedDBWriteTransaction>

    private val operations = mutableListOf<IndexedDbWriteOperation>()
    private val mutex = Mutex()

    suspend fun addOperation(objectStoreName: String, operation: (IDBObjectStore) -> Unit): Unit =
        mutex.withLock {
            operations.add(IndexedDbWriteOperation(objectStoreName, operation))
        }

    fun getOperations(): List<IndexedDbWriteOperation> = operations
}

suspend fun IndexedDBRepository.withIndexedDBRead(block: (IDBObjectStore) -> Unit) {
    val readTransaction =
        checkNotNull(currentCoroutineContext()[IndexedDBReadTransaction]) { "read transaction is missing" }

    suspendCancellableCoroutine { continuation ->
        val transaction = readTransaction.database.transaction(objectStoreName)

        transaction.oncomplete = EventHandler {
            continuation.resume(Unit)
        }

        block(transaction.objectStore(objectStoreName))
    }
}


suspend fun IndexedDBRepository.withIndexedDBWrite(block: (IDBObjectStore) -> Unit) {
    val writeTransaction =
        checkNotNull(currentCoroutineContext()[IndexedDBWriteTransaction]) { "write transaction is missing" }
    if (writeTransaction.testMode) {
        suspendCancellableCoroutine { continuation ->
            val transaction =  writeTransaction.database.transaction(objectStoreName, IDBTransactionMode.readwrite)

            transaction.oncomplete = EventHandler {
                continuation.resume(Unit)
            }

            block(transaction.objectStore(objectStoreName))
        }
    }
    else writeTransaction.addOperation(objectStoreName, block)
}

class IndexedDBRepositoryTransactionManager(
    private val database: IDBDatabase,
    private val allObjectStores: Array<String>,
    private val testMode: Boolean = false,
) : RepositoryTransactionManager {
    // we only allow one write transaction at a time to prevent inconsistency
    private val mutex = Mutex()

    override suspend fun writeTransaction(block: suspend () -> Unit) {
        coroutineScope {
            val existingWriteTransaction = coroutineContext[IndexedDBWriteTransaction]
            if (existingWriteTransaction != null) block() // just reuse existing transaction (nested)
            else mutex.withLock {
                val writeTransaction = IndexedDBWriteTransaction(database, testMode)
                withContext(IndexedDBReadTransaction(database) + writeTransaction) { block() }
                if (testMode.not()) {
                    // we collect all operations, because IndeedDB don't allow doing async work within a transaction
                    val operations = writeTransaction.getOperations()
                    val transaction = database.transaction(jsStringArrayOf(*allObjectStores), IDBTransactionMode.readwrite)
                    operations.forEach { operation ->
                        operation.operation.invoke(transaction.objectStore(operation.objectStoreName))
                    }
                }
            }
        }
    }

    override suspend fun <T> readTransaction(block: suspend () -> T): T = coroutineScope {
        val existingReadTransaction = coroutineContext[IndexedDBReadTransaction]
        if (existingReadTransaction != null) block()
        else {
            // we do not actually create a read transaction, because each operation creates its own
            withContext(IndexedDBReadTransaction(database)) {
                block()
            }
        }
    }
}