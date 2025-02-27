package net.folivo.trixnity.server.store

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.folivo.trixnity.core.model.UserId

data class UserDevice(
    val userId: UserId,
    val deviceId: String,
    val deviceName: String?,
)

data class User(
    val userId: UserId,
    val username: String,
    val password: String,
    val passwordSalt: String,
    val accessToken: String,
    val devices: Set<UserDevice>,
    val displayName: String?,
    val avatarUrl: String?,
)


interface UserStore {
    suspend fun getUserByUserId(userId: UserId): GetUserResult
    suspend fun getUserByAccessToken(accessToken: String): GetUserResult
    suspend fun createUser(user: User): SaveUserResult
    suspend fun updateUserDevice(userDevice: UserDevice): SaveUserDeviceResult


    sealed interface GetUserResult {
        data class Success(val value: User) : GetUserResult
        object NotFound : GetUserResult, Exception("User does not exist.")
    }

    sealed interface SaveUserResult {
        data object Success : SaveUserResult
        object AlreadyExists : SaveUserResult, Exception("User already exists.")
    }

    sealed interface SaveUserDeviceResult {
        data object Success : SaveUserDeviceResult
        object NotFound : SaveUserDeviceResult, Exception("User does not exist.")
    }
}


class InMemoryUserStoreImpl : UserStore {

    private val lock = Mutex()
    private val users = mutableMapOf<UserId, User>()

    override suspend fun getUserByUserId(userId: UserId): UserStore.GetUserResult {
        val user = users[userId] ?: return UserStore.GetUserResult.NotFound

        return UserStore.GetUserResult.Success(user)
    }

    override suspend fun getUserByAccessToken(accessToken: String): UserStore.GetUserResult {
        val user = users.values.find { it.accessToken == accessToken } ?: return UserStore.GetUserResult.NotFound

        return UserStore.GetUserResult.Success(user)
    }

    override suspend fun createUser(user: User): UserStore.SaveUserResult = lock.withLock {
        if (users.containsKey(user.userId)) return UserStore.SaveUserResult.AlreadyExists

        users[user.userId] = user
        return UserStore.SaveUserResult.Success
    }

    override suspend fun updateUserDevice(userDevice: UserDevice): UserStore.SaveUserDeviceResult = lock.withLock {
        val user = users[userDevice.userId] ?: return UserStore.SaveUserDeviceResult.NotFound

        users[userDevice.userId] = user.copy(devices = user.devices + userDevice)

        return UserStore.SaveUserDeviceResult.Success
    }
}