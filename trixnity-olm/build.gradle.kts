@file:OptIn(ExperimentalKotlinGradlePluginApi::class) @file:Suppress("UnstableApiUsage")

import de.undercouch.gradle.tasks.download.Download
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget
import org.jetbrains.kotlin.konan.target.KonanTarget

plugins {
    multiplatform
    serialization
    android
    download
}

val repo = "https://gitlab.com/api/v4/projects/trixnity%2Ftrixnity-olm-binaries/packages/generic/build"
val repoVersion = libs.versions.trixnityOlmBinaries.get()

val source = "$repo/v$repoVersion/build.zip"
val archive = layout.buildDirectory.file("tmp/trixnity-olm-binaries-$repoVersion.zip")
val extracted = layout.buildDirectory.dir("trixnity-olm-binaries/$repoVersion")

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

val olmDir = layout.dir(extractBinaries.map { it.destinationDir }.map { it.resolve("olm") })
val olmIncludes = olmDir.map { it.dir("headers") }
val olmShared = olmDir.map { it.dir("bin/shared") }
val olmAndroid = olmDir.map { it.dir("bin/shared-android") }

val desktopJar by tasks.registering(Jar::class) {
    from(olmShared)
}

kotlin {
    withDefaults()
    olmNativeInterop()

    sourceSets.named { it == "jvmMain" }.configureEach {
        resources.srcDir(olmShared)
    }

    applyDefaultHierarchyTemplate {
        common {
            group("olmLibrary") {
                withJvm()
                withAndroidTarget()

                group("native") {
                    withNative()
                }
            }
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        configureEach {
            languageSettings.optIn("kotlinx.cinterop.ExperimentalForeignApi")
        }

        commonMain.dependencies {
            implementation(projects.trixnityCryptoCore)

            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.utils)
        }

        jvmMain.dependencies {
            implementation(libs.jna)
        }

        androidMain.dependencies {
            implementation(libs.jna)
        }

        androidMain {
            // TODO: create a new hierarchy SourceSet
            kotlin.srcDirs("src/jvmMain/kotlin")
        }

        jsMain.dependencies {
            implementation(npm("@matrix-org/olm", libs.versions.olm.get()))
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
        }

        androidUnitTest.dependencies {
            implementation(files(desktopJar))
        }
    }
}

android {
    namespace = "net.folivo.trixnity.olm"
}

androidComponents {
    val jniLibs = tasks.register<OutputDirTask>("olmJniLibs") { inputDir = olmAndroid }

    onVariants { variant ->
        variant.sources.jniLibs!!.addGeneratedSourceDirectory(
            jniLibs,
            OutputDirTask::outputDir,
        )
    }
}

fun olmStaticLibrary(target: KonanTarget) =
    olmDir.map { it.file("bin/static/${target.name}/libolm.a").asFile.canonicalPath }

fun olmNativeInterop() {
    kotlin.targets.withType<KotlinNativeTarget> {
        val target = konanTarget

        compilations.named("main") {
            cinterops.register("libolm") {
                packageName("org.matrix.olm")
                includeDirs(olmIncludes)

                tasks.named(interopProcessingTaskName) {
                    dependsOn(extractBinaries)
                }
            }

            compileTaskProvider.configure {
                compilerOptions.freeCompilerArgs.add(olmStaticLibrary(target).map { "-include-binary=$it" })
            }
        }
    }
}

@CacheableTask
abstract class OutputDirTask @Inject constructor(
    private val fileSystemOperations: FileSystemOperations
) : DefaultTask() {

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val inputDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    open fun run() {
        fileSystemOperations.copy {
            from(inputDir)
            into(outputDir)
        }
    }
}