package net.folivo.trixnity.server.store

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.core.model.keys.DeviceKeys
import net.folivo.trixnity.core.model.keys.Keys

interface KeysStore {

    /* FIXME
    fun setMasterKey(userId: UserId, masterKey: Key)
    fun getMasterKey(userId: UserId): Key?
    fun addCrossSigningKeys(userId: UserId, keys: Keys)
    fun getCrossSigningKeys(userId: UserId): Keys?
    fun addUserSigningKeys(userId: UserId, keys: Keys)
    fun getUserSigningKeys(userId: UserId): Keys?


     */

    suspend fun setDeviceKeys(userId: UserId, deviceId: String, keys: DeviceKeys)
    suspend fun setFallbackKeys(userId: UserId, deviceId: String, keys: Keys)
    suspend fun setOneTimeKeys(userId: UserId, deviceId: String, keys: Keys)
}

class MemoryKeysStoreImpl : KeysStore {

    private val lock = Mutex()

    private data class UserDevice(val userId: UserId, val deviceId: String)

    private val deviceKeys = mutableMapOf<UserDevice, DeviceKeys>()
    private val fallbackKeys = mutableMapOf<UserDevice, Keys>()
    private val oneTimeKeys = mutableMapOf<UserDevice, Keys>()

    override suspend fun setDeviceKeys(userId: UserId, deviceId: String, keys: DeviceKeys) = lock.withLock {
        deviceKeys[UserDevice(userId, deviceId)] = keys
    }

    override suspend fun setFallbackKeys(userId: UserId, deviceId: String, keys: Keys): Unit = lock.withLock {
        val userDevice = UserDevice(userId, deviceId)
        val oldKeys = fallbackKeys.get(userDevice) ?: Keys(setOf())
        fallbackKeys.put(userDevice, Keys(oldKeys.keys + keys.keys))
    }

    override suspend fun setOneTimeKeys(userId: UserId, deviceId: String, keys: Keys) = lock.withLock {
        oneTimeKeys[UserDevice(userId, deviceId)] = keys
    }


    /*
    private val masterKeyMap: MutableMap<UserId, Key> = mutableMapOf()
    private val crossSigningKeys: MutableMap<UserId, MutableSet<Key>> = mutableMapOf()
    private val userSigningKeys: MutableMap<UserId, MutableSet<Key>> = mutableMapOf()

    override fun setMasterKey(userId: UserId, masterKey: Key) {
        masterKeyMap[userId] = masterKey
    }

    override fun getMasterKey(userId: UserId): Key? = masterKeyMap[userId]

    override fun addCrossSigningKeys(userId: UserId, keys: Keys) {
        crossSigningKeys.getOrPut(userId) { mutableSetOf() }.addAll(keys.keys)
    }

    override fun getCrossSigningKeys(userId: UserId): Keys? =
        crossSigningKeys[userId]?.let { Keys(it) }

    override fun addUserSigningKeys(userId: UserId, keys: Keys) {
        userSigningKeys.getOrPut(userId) { mutableSetOf() }.addAll(keys.keys)
    }

    override fun getUserSigningKeys(userId: UserId): Keys? =
        crossSigningKeys[userId]?.let { Keys(it) }

     */
}
