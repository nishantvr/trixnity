package net.folivo.trixnity.client.media

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import net.folivo.trixnity.utils.ByteArrayFlow
import net.folivo.trixnity.utils.toByteArray
import net.folivo.trixnity.utils.toByteArrayFlow

class InMemoryMediaStore : MediaStore {
    val media = MutableStateFlow<Map<String, ByteArray>>(mapOf())
    override suspend fun addMedia(id: String, content: ByteArrayFlow) {
        media.update { it + (id to content.toByteArray()) }
    }

    override suspend fun getMedia(id: String): PlatformMedia? =
        media.value[id]?.toByteArrayFlow()?.let(::InMemoryPlatformMedia)

    override suspend fun deleteMedia(id: String) {
        media.update { it - id }
    }

    override suspend fun changeMediaId(oldId: String, newId: String) {
        media.update {
            val value = it[oldId]
            if (value != null)
                it + (newId to value) - oldId
            else it
        }
    }

    override suspend fun clearCache() {
        media.value = mapOf()
    }

    override suspend fun deleteAll() {
        clearCache()
    }
}

class InMemoryPlatformMedia(private val delegate: ByteArrayFlow) : PlatformMedia,
    ByteArrayFlow by delegate {
    override fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): PlatformMedia =
        InMemoryPlatformMedia(delegate.let(transformer))
}