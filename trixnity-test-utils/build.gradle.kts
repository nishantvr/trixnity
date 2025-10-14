@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    multiplatform
    android
}

kotlin {
    withDefaults()

    applyDefaultHierarchyTemplate {
        common {
            group("logback") {
                withJvm()
                withAndroidTarget()
            }
            group("direct") {
                group("directNative") {
                    withLinux()
                    withMingw()
                }
                group("directWeb") {
                    withJs()
                    withWasmJs()
                }
            }
        }
    }

    sourceSets {
        val logbackMain by getting

        commonMain.dependencies {
            api(libs.kotlin.test)
            api(libs.kotlinx.coroutines.test)
            api(libs.oshai.logging)
            api(libs.kotest.assertions.core)
        }

        logbackMain.dependencies {
            implementation(libs.slf4j.api)
            implementation(libs.logback.classic)
        }

        jvmMain.dependencies {
            api(libs.kotlin.test.junit5)
        }

        androidMain.dependencies {
            api(libs.kotlin.test.junit)
        }
    }
}

android {
    namespace = "net.folivo.trixnity.test.utils"
}