package net.folivo.trixnity.conventions

import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

fun ProviderFactory.withVersionSuffix(version: Provider<String>): Provider<String> =
    isRelease.zip(isCI) { isRelease, isCI ->
        when {
            isRelease -> releaseVersion(version)
            isCI      -> ciVersion(version)
            else      -> localVersion(version)
        }
    }.flatMap { it }

fun ProviderFactory.releaseVersion(version: Provider<String>): Provider<String> =
    version.zip(commitTagVersion) { version, commitTagVersion ->
        check(version == commitTagVersion.substringBefore("-")) {
            "version from code ($version) does not match commit tag version ($commitTagVersion)"
        }
        commitTagVersion
    }

fun ProviderFactory.ciVersion(version: Provider<String>): Provider<String> =
    version.zip(commitEpoch) { version, commitEpoch -> "$version-DEV-$commitEpoch" }

fun ProviderFactory.localVersion(version: Provider<String>): Provider<String> =
    version.map { version -> "$version-LOCAL" }

inline val ProviderFactory.isCI: Provider<Boolean>
    get() = environmentVariable("CI").map(String::toBoolean).orElse(false)

inline val ProviderFactory.commitTag: Provider<String>
    get() = environmentVariable("CI_COMMIT_TAG")

inline val ProviderFactory.commitTagVersion: Provider<String>
    get() = commitTag.map { it.removePrefix("v") }

inline val ProviderFactory.isRelease: Provider<Boolean>
    get() = commitTag.map { it.matches(tagRegex) }.orElse(false)

inline val ProviderFactory.withLock: Provider<Boolean>
    get() = environmentVariable("WITH_LOCK").map(String::toBoolean).orElse(false)

@OptIn(ExperimentalTime::class)
inline val ProviderFactory.commitEpoch: Provider<Long>
    get() = environmentVariable("CI_COMMIT_TIMESTAMP").map(Instant::parse).map(Instant::epochSeconds)
        .map { it - 1704067200 } // 01.01.2024

@PublishedApi
internal val tagRegex = Regex("^v\\d+.\\d+.\\d+.*")