package net.folivo.trixnity.conventions

import com.android.build.gradle.tasks.factory.AndroidUnitTest
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import org.gradle.api.internal.GradleInternal
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderConvertible
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest
import org.jetbrains.kotlin.gradle.targets.jvm.tasks.KotlinJvmTest
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeHostTest
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest
import org.jetbrains.kotlin.konan.target.Family
import org.jetbrains.kotlin.konan.target.KonanTarget

fun Project.withVersionSuffix(version: Provider<String>): Provider<String> = providers.withVersionSuffix(version)

fun Project.withVersionSuffix(version: ProviderConvertible<String>): Provider<String> =
    withVersionSuffix(version.asProvider())

fun Project.withVersionSuffix(version: String): Provider<String> = withVersionSuffix(providers.provider { version })

inline val Project.nativeTargets: Map<String, KonanTarget>
    get() {
        if (!pluginManager.hasPlugin(Plugins.ORG_JETBRAINS_KOTLIN_MULTIPLATFORM))
            error("kotlin multiplatform plugin is not applied")

        val ext = extensions.getByType<KotlinMultiplatformExtension>()

        return ext.targets.withType<KotlinNativeTarget>().associate { it.targetName to it.konanTarget }
    }

inline val Project.linuxTargets: Map<String, KonanTarget>
    get() = nativeTargets.filter { it.value.family == Family.LINUX }

inline val Project.windowsTargets: Map<String, KonanTarget>
    get() = nativeTargets.filter { it.value.family == Family.MINGW }

inline val Project.iosTargets: Map<String, KonanTarget>
    get() = nativeTargets.filter { it.value.family == Family.IOS }

inline val Project.macosTargets: Map<String, KonanTarget>
    get() = nativeTargets.filter { it.value.family == Family.OSX }

inline val Project.linuxTests
    get() = tasks.withType<KotlinNativeHostTest>().matching { it.targetName in linuxTargets}

inline val Project.windowsTests
    get() = tasks.withType<KotlinNativeHostTest>().matching { it.targetName in windowsTargets }

inline val Project.macosTests
    get() = tasks.withType<KotlinNativeHostTest>().matching { it.targetName in macosTargets }

inline val Project.iosTests
    get() = tasks.withType<KotlinNativeSimulatorTest>().matching { it.targetName in iosTargets }

inline val Project.jvmTests
    get() = tasks.withType<KotlinJvmTest>()

inline val Project.androidUnitTests
    get() = tasks.withType<AndroidUnitTest>()

inline val Project.jsTests
    get() = tasks.withType<KotlinJsTest>()

inline val Project.linuxHostTests
    get() = jvmTests + jsTests + windowsTests + linuxTests + androidUnitTests

inline val Project.macosHostTests
    get() = macosTests + iosTests

inline val Project.trixnitySubprojects: Set<Project>
    get() = rootProject.subprojects.filter(Project::isTrixnitySubproject).toSet()

inline val Project.isTrixnitySubproject: Boolean
    get() = name.startsWith("trixnity-")

internal inline val Project.taskPrefix: String
    inline get() = if (this == rootProject) "" else ":$name"

internal inline val Project.settingsConventions: ConventionsExtension
    get() = settings.extensions.getByType<ConventionsExtension>()

@PublishedApi
internal inline val Project.settings: Settings
    get() = (gradle as GradleInternal).settings