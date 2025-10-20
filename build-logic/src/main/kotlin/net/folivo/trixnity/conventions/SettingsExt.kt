package net.folivo.trixnity.conventions

import org.gradle.api.initialization.Settings
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderConvertible

fun Settings.withVersionSuffix(version: Provider<String>): Provider<String> = providers.withVersionSuffix(version)

fun Settings.withVersionSuffix(version: ProviderConvertible<String>): Provider<String> =
    withVersionSuffix(version.asProvider())

fun Settings.withVersionSuffix(version: String): Provider<String> = withVersionSuffix(providers.provider { version })

