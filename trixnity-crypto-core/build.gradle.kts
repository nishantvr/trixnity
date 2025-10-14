@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import de.undercouch.gradle.tasks.download.Download
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.target.KonanTarget

plugins {
    multiplatform
    serialization
}

val repo = "https://gitlab.com/api/v4/projects/trixnity%2Ftrixnity-openssl-binaries/packages/generic/build"
val repoVersion = libs.versions.trixnityOpensslBinaries.get()

val source = "$repo/v$repoVersion/build.zip"
val archive = layout.buildDirectory.file("tmp/trixnity-openssl-binaries-$repoVersion.zip")
val extracted = layout.buildDirectory.dir("trixnity-openssl-binaries/$repoVersion")

val downloadBinaries by tasks.registering(Download::class) {
    src(source)
    dest(archive)
    overwrite(false)

    outputs.cacheIf { true }
}

val extractBinaries by tasks.registering(Copy::class) {
    from(zipTree(downloadBinaries.map { it.dest })) {
        eachFile {
            relativePath = RelativePath(true, *relativePath.segments.drop(1).toTypedArray())
        }
        includeEmptyDirs = true
    }
    into(extracted)
}

val opensslDir = extractBinaries.map { it.destinationDir }.map { it.resolve("openssl") }

kotlin {
    withDefaults()

    applyDefaultHierarchyTemplate {
        common {
            group("openssl") {
                withLinux()
                withMingw()
            }
        }
    }

    opensslInterop(KonanTarget.LINUX_X64)
    opensslInterop(KonanTarget.MINGW_X64)

    librandomInterop(KonanTarget.LINUX_X64)

    sourceSets {
        configureEach {
            languageSettings.optIn("kotlinx.cinterop.ExperimentalForeignApi")
        }

        commonMain.dependencies {
            api(projects.trixnityUtils)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
        }
    }
}


fun opensslIncludes(target: KonanTarget) = opensslDir.map { it.resolve("${target.name}/include") }

fun opensslLibrary(target: KonanTarget) = opensslDir.map { it.resolve("${target.name}/lib/libcrypto.a").canonicalPath }

fun configureNativeTarget(target: KonanTarget, configure: KotlinNativeTarget.() -> Unit) =
    kotlin.targets.withType<KotlinNativeTarget>().matching { it.konanTarget == target }.configureEach { configure() }


fun opensslInterop(target: KonanTarget) {
    configureNativeTarget(target) {
        compilations.named("main") {
            cinterops.register("libopenssl") {
                defFile("src/opensslMain/cinterop/libopenssl.def")
                includeDirs(opensslIncludes(target))
                packageName("org.openssl")

                tasks.named(interopProcessingTaskName) {
                    dependsOn(extractBinaries)
                }
            }

            compileTaskProvider.configure {
                compilerOptions.freeCompilerArgs.add(opensslLibrary(target).map { "-include-binary=$it" })
            }
        }
    }
}

fun librandomInterop(target: KonanTarget) {
    configureNativeTarget(target) {
        compilations.named("main") {
            cinterops.register("librandom") {
                defFile("src/linuxMain/cinterop/librandom.def")
                packageName("org.linux.random")
            }
        }
    }
}