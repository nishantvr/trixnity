package net.folivo.trixnity.client.media

import net.folivo.trixnity.core.EventHandler
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.named
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

fun createMediaModule() = module {
    singleOf(::MediaServiceImpl) { bind<MediaService>() }
    singleOf(::MediaTrackerEventHandler) {
        bind<EventHandler>()
        named<MediaTrackerEventHandler>()
    }
    single<MediaTrackerMappings> { DefaultMediaTrackerMappings }
}