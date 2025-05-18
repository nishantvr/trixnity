import java.util.Properties
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.properties.hasProperty

plugins {
    kotlin("multiplatform")
    id("com.android.library")
    trixnity.publish
}

registerLibvodozemac(
    VodozemacBinaries.Remote(
        baseUrl =
            "https://gitlab.com/api/v4/projects/trixnity%2Ftrixnity-vodozemac-binaries/packages/generic/libvodozemac",
        version = "testabc",
        hashes =
            Hashes(
                jvmJni = "0e38b4d248b5f5bea030f51163417cf26e1ffc862afcd34a3b0ce31f047c794c",
                androidJni = "dd0933d0a5e4448643fe815262efb0970da560f7dd573d3b9434c5cf1400afa5",
                native = "66ec05f96354085b909f16adb6c12dc36ac088de0dc1134453ef98d75263a925",
                webNpm = "eecf8dc1de7eb028ccdce6c5b4d399fcd37d5801")))

kotlin {
    addJvmTarget()
    addAndroidTarget()
    addNativeTargets()
    addNativeAppleTargets()
    addJsTarget(rootDir)

    applyDefaultHierarchyTemplate()
}

android {
    compileSdk = 35
    namespace = "net.folivo.trixnity.libvodozemac"
}

androidComponents {
    beforeVariants {
        if (it.buildType == "debug") {
            it.enable = false
        }
    }
}

data class Hashes(
    val jvmJni: String,
    val androidJni: String,
    val native: String,
    val webNpm: String,
)

sealed interface VodozemacBinaries {
    data class Remote(
        val baseUrl: String,
        val version: String,
        val hashes: Hashes,
    ) : VodozemacBinaries

    data class Local(
        val directory: String,
    ) : VodozemacBinaries
}

data class Directories<T : OutputDirProvider>(
    val jvmJni: Provider<Directory>,
    val androidJni: TaskProvider<T>,
    val native: Provider<Directory>,
    val webNpm: String,
)

fun registerLibvodozemacLocal(binaries: VodozemacBinaries.Local): Directories<*> {
    val downloadLibvodozemacJvmJniArchive by
        tasks.registering(CopyTar::class) {
            file = file("${binaries.directory}/libvodozemac-jvm-jni.tar.gz")
            outputDir = layout.buildDirectory.dir("binaries/local/jvm")
        }

    val downloadLibvodozemacAndroidJniArchive by
        tasks.registering(CopyTar::class) {
            file = file("${binaries.directory}/libvodozemac-android-jni.tar.gz")
            outputDir = layout.buildDirectory.dir("binaries/local/android")
        }

    val downloadLibvodozemacNativeArchive by
        tasks.registering(CopyTar::class) {
            file = file("${binaries.directory}/libvodozemac-native.tar.gz")
            outputDir = layout.buildDirectory.dir("binaries/local/native")
        }

    val downloadLibvodozemacWebArchive by
        tasks.registering(CopyTar::class) {
            file = file("${binaries.directory}/libvodozemac-web-npm.tar.gz")
            outputDir = layout.buildDirectory.dir("binaries/local/web")
        }

    tasks
        .named { it == "jsPackageJson" }
        .configureEach { dependsOn(downloadLibvodozemacWebArchive) }

    return Directories(
        jvmJni = downloadLibvodozemacJvmJniArchive.flatMap { it.outputDir },
        androidJni = downloadLibvodozemacAndroidJniArchive,
        native = downloadLibvodozemacNativeArchive.flatMap { it.outputDir },
        webNpm = layout.buildDirectory.dir("binaries/local/web").get().asFile.path,
    )
}

fun registerLibvodozemacRemote(binaries: VodozemacBinaries.Remote): Directories<*> {
    val fullUrl = "${binaries.baseUrl}/${binaries.version}"

    val downloadLibvodozemacJvmJniArchive by
        tasks.registering(DownloadAndUnpack::class) {
            url = "$fullUrl/libvodozemac-jvm-jni.tar.gz"
            sha256 = binaries.hashes.jvmJni
            outputDir = layout.buildDirectory.dir("binaries/remote/jvm/${binaries.hashes.jvmJni}")
        }

    val downloadLibvodozemacAndroidJniArchive by
        tasks.registering(DownloadAndUnpack::class) {
            url = "$fullUrl/libvodozemac-android-jni.tar.gz"
            sha256 = binaries.hashes.androidJni
            outputDir =
                layout.buildDirectory.dir("binaries/remote/android/${binaries.hashes.androidJni}")
        }

    val downloadLibvodozemacNativeArchive by
        tasks.registering(DownloadAndUnpack::class) {
            url = "$fullUrl/libvodozemac-native.tar.gz"
            sha256 = binaries.hashes.native
            outputDir =
                layout.buildDirectory.dir("binaries/remote/native/${binaries.hashes.native}")
        }

    return Directories(
        jvmJni = downloadLibvodozemacJvmJniArchive.flatMap { it.outputDir },
        androidJni = downloadLibvodozemacAndroidJniArchive,
        native = downloadLibvodozemacNativeArchive.flatMap { it.outputDir },
        webNpm =
            "${binaries.baseUrl}/${binaries.version}/libvodozemac-web-npm.tar.gz#${binaries.hashes.webNpm}",
    )
}

private fun registerLibvodozemac(remoteBinaries: VodozemacBinaries.Remote) {
    val localProperties =
        Properties().apply {
            val propertyFile = rootProject.file("local.properties")

            if (propertyFile.exists()) {
                load(propertyFile.inputStream())
            }
        }

    val binaries =
        if (localProperties.hasProperty("libvodozemac")) {
            VodozemacBinaries.Local(directory = localProperties.getProperty("libvodozemac"))
        } else remoteBinaries

    val directories: Directories<*> =
        when (binaries) {
            is VodozemacBinaries.Remote -> registerLibvodozemacRemote(binaries)
            is VodozemacBinaries.Local -> registerLibvodozemacLocal(binaries)
        }

    // TODO rename to libvodozemac
    kotlin.sourceSets
        .named { it == "jsMain" }
        .configureEach { dependencies { implementation(npm("vodozemac", directories.webNpm)) } }

    val cinteropDefFile by
        tasks.registering(WriteDefFile::class) {
            nativeLibDir = directories.native
            defFile = layout.buildDirectory.file("binaries/libvodozemac.def")
            targets =
                project.provider {
                    kotlin.targets.withType<KotlinNativeTarget>().map { it.konanTarget }
                }
        }

    kotlin.sourceSets
        .named { it == "jvmMain" }
        .configureEach { resources.srcDir(directories.jvmJni) }

    androidComponents.onVariants { variant ->
        val jniLibs = checkNotNull(variant.sources.jniLibs) { "jniLibs missing" }
        jniLibs.addGeneratedSourceDirectory(directories.androidJni, OutputDirProvider::outputDir)
    }

    kotlin.targets.withType<KotlinNativeTarget> {
        val main by
            compilations.getting {
                val libvodozemac by
                    cinterops.creating { definitionFile = cinteropDefFile.flatMap { it.defFile } }
            }
    }

    if (binaries is VodozemacBinaries.Local) {
        tasks
            .named { it.startsWith("publishJsPublication") }
            .configureEach {
                doFirst {
                    throw GradleException(
                        """
                    Cannot publish JS when using local libvodozemac (-Plibvodozemac=<DIRECTORY>).
                    This is a limitation of Kotlin/Js which would require downstream users to also have a local version of libvodozemac.
                    Currently Kotlin/JS resources are not properly bundled to be retrievable via @JsModule and alike...
                    """
                            .trimIndent())
                }
            }
    }
}
