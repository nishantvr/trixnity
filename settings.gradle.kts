@file:Suppress("UnstableApiUsage")

import net.folivo.trixnity.conventions.Versions
import net.folivo.trixnity.conventions.withVersionSuffix

rootProject.name = "trixnity"

apply(from = "build-logic/cache.gradle.kts")

include("trixnity-versions")
include("trixnity-utils")
include("trixnity-core")
include("trixnity-crypto-core")
include("trixnity-crypto")
include("trixnity-olm")
include("trixnity-api-client")
include("trixnity-api-server")
include(
    "trixnity-clientserverapi:trixnity-clientserverapi-model",
    "trixnity-clientserverapi:trixnity-clientserverapi-client",
    "trixnity-clientserverapi:trixnity-clientserverapi-server"
)
include(
    "trixnity-serverserverapi:trixnity-serverserverapi-model",
    "trixnity-serverserverapi:trixnity-serverserverapi-client",
    "trixnity-serverserverapi:trixnity-serverserverapi-server"
)
include(
    "trixnity-applicationserviceapi:trixnity-applicationserviceapi-model",
    "trixnity-applicationserviceapi:trixnity-applicationserviceapi-server"
)
include(
    "trixnity-client",
    "trixnity-client:integration-tests",
    "trixnity-client:trixnity-client-media-indexeddb",
    "trixnity-client:trixnity-client-media-okio",
    "trixnity-client:trixnity-client-media-opfs",
    "trixnity-client:client-repository-test",
    "trixnity-client:trixnity-client-repository-exposed",
    "trixnity-client:trixnity-client-repository-indexeddb",
    "trixnity-client:trixnity-client-repository-room",
)
include("trixnity-applicationservice")
include("trixnity-test-utils")
include("ktor-test-utils")


pluginManagement {
    includeBuild("build-logic")

    // TODO: why does apply(from = ...) not work?
    repositories {
        mavenCentral()
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("net.folivo.trixnity.conventions")
}

conventions {
    group = "net.folivo"
    version = withVersionSuffix(Versions.TRIXNITY)

    jvmToolchain = Versions.JVM_TOOLCHAIN.toInt()

    android {
        compileSdk = Versions.ANDROID_COMPILESDK.toInt()
        minSdk = Versions.ANDROID_MINSDK.toInt()
    }

    signing {
        keyId = providers.environmentVariable("OSSRH_PGP_KEY_ID")
        secretKey = providers.environmentVariable("OSSRH_PGP_KEY")
        password = providers.environmentVariable("OSSRH_PGP_PASSWORD")
    }

    publishing {
        description = "Multiplatform Kotlin SDK for matrix-protocol"
        scm = "https://gitlab.com/trixnity/trixnity"
        url = scm
        inceptionYear = "2021"

        licenses.register("Apache License 2.0") {
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        }

        developers.register("benkuly") {
            id = "benkuly"
        }
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")