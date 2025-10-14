package net.folivo.trixnity.conventions

import com.android.build.api.variant.LibraryAndroidComponentsExtension
import kotlinx.kover.gradle.plugin.KoverGradlePlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.credentials.HttpHeaderCredentials
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.maven.plugins.MavenPublishPlugin
import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven
import org.gradle.api.publish.maven.tasks.PublishToMavenRepository
import org.gradle.api.tasks.diagnostics.DependencyReportTask
import org.gradle.authentication.http.HttpHeaderAuthentication
import org.gradle.jvm.tasks.Jar
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.credentials
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.plugins.signing.Sign
import org.gradle.plugins.signing.SigningExtension
import org.gradle.plugins.signing.SigningPlugin
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.DokkaPlugin
import org.jetbrains.dokka.gradle.tasks.DokkaGeneratePublicationTask
import org.jetbrains.dokka.gradle.tasks.LogHtmlPublicationLinkTask
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinAndroidTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinBrowserJsIr
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinJsIrTarget
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinNodeJsIr
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget
import org.jetbrains.kotlin.konan.target.Family
import org.jetbrains.kotlin.konan.target.KonanTarget


class ProjectConventionsPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureConventions()
}

private fun Project.configureConventions() {
    val ext = extensions.create("conventions", ConventionsExtension::class.java)
    ext.applyConventions(settingsConventions)

    afterEvaluate {
        group = ext.group.get()
        version = ext.version.get()
    }

    configureWeb()
    configureApple()
    configureJvm(ext)
    configureAndroid(ext)

    configureLocking()

    configurePom(ext)
    configureSigning(ext)
    configureDokka()
    configureCentralRepository()
    configureGitLabRepository()

    configureTests()

    apply<KoverGradlePlugin>()

    if (this == rootProject || isTrixnitySubproject) {
        apply<MavenPublishPlugin>()
        apply<DokkaPlugin>()
        apply<SigningPlugin>()
    }
}

private fun Project.configureTests() {
    pluginManager.withPlugin(Plugins.ORG_JETBRAINS_KOTLIN_MULTIPLATFORM) {
        tasks.register("linuxHostTests") { dependsOn(linuxHostTests) }
        tasks.register("macosHostTests") { dependsOn(macosHostTests) }
        tasks.register("linuxHostBuild") { dependsOn(linuxHostTests.map { it.taskDependencies }) }
        tasks.register("macosHostBuild") { dependsOn(macosHostTests.map { it.taskDependencies }) }
    }
}

private fun Project.configureLocking() {
    tasks.register<DependencyReportTask>("dependenciesForAll")

    if (providers.withLock.get()) dependencyLocking.lockAllConfigurations()
}

private fun Project.configureAndroid(ext: ConventionsExtension) {
    pluginManager.withPlugins(Plugins.ORG_JETBRAINS_KOTLIN_MULTIPLATFORM) {
        extensions.configure<KotlinMultiplatformExtension> {
            targets.withType<KotlinAndroidTarget>().configureEach {
                publishLibraryVariants("release")
            }
        }
    }

    pluginManager.withPlugin(Plugins.COM_ANDROID_LIBRARY) {
        extensions.configure<LibraryAndroidComponentsExtension> {
            finalizeDsl {
                it.compileSdk = ext.android.compileSdk.get()
                it.defaultConfig.minSdk = ext.android.minSdk.get()
            }
        }
    }
}

private fun Project.configureApple() {

    fun KonanTarget.isApple() = when (family) {
        Family.OSX, Family.IOS, Family.TVOS, Family.WATCHOS -> true
        else                                                -> false
    }

    pluginManager.withPlugin(Plugins.ORG_JETBRAINS_KOTLIN_MULTIPLATFORM) {
        extensions.configure<KotlinMultiplatformExtension> {
            targets.withType<KotlinNativeTarget>().matching { it.konanTarget.isApple() }.configureEach {
                compilerOptions.freeCompilerArgs.add("-Xbinary=coreSymbolicationImageListType=ALL_LOADED")
            }
        }
    }
}

private fun Project.configureJvm(ext: ConventionsExtension) {
    pluginManager.withPlugin(Plugins.ORG_JETBRAINS_KOTLIN_MULTIPLATFORM) {
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain {
                languageVersion.set(ext.jvmToolchain.map(JavaLanguageVersion::of))
            }

            targets.withType<KotlinJvmTarget>().configureEach {
                testRuns.configureEach {
                    executionTask.configure {
                        useJUnitPlatform()
                    }
                }
            }
        }
    }
}

@Suppress("UnstableApiUsage")
private fun Project.configureWeb() {
    val webpackDirectory = rootProject.isolated.projectDirectory.dir("webpack.config.d")
    val karmaDirectory = rootProject.isolated.projectDirectory.dir("karma.config.d")

    pluginManager.withPlugins(Plugins.ORG_JETBRAINS_KOTLIN_MULTIPLATFORM) {
        extensions.configure<KotlinMultiplatformExtension> {
            targets.withType<KotlinJsIrTarget>().configureEach {
                subTargets.withType<KotlinBrowserJsIr>().configureEach {
                    commonWebpackConfig {
                        configDirectory = webpackDirectory.asFile
                    }
                    testTask {
                        useKarma {
                            useFirefoxHeadless()
                            useConfigDirectory(karmaDirectory.asFile)
                        }
                    }
                }

                subTargets.withType<KotlinNodeJsIr>().configureEach {
                    testTask {
                        useMocha {
                            timeout = "30000"
                        }
                    }
                }
            }
        }
    }
}

private fun Project.configurePom(ext: ConventionsExtension) {
    pluginManager.withPlugin(Plugins.MAVEN_PUBLISH) {
        extensions.getByType<PublishingExtension>().publications.withType<MavenPublication>().configureEach {

            pom {
                name = project.name
                description = ext.publishing.description
                url = ext.publishing.url
                inceptionYear = ext.publishing.inceptionYear

                licenses {
                    afterEvaluate {
                        ext.publishing.licenses.current {
                            license {
                                name = it.name
                                url = it.url
                            }
                        }
                    }
                }

                developers {
                    afterEvaluate {
                        ext.publishing.developers.current {
                            developer {
                                name = it.name
                                id = it.id
                            }
                        }
                    }
                }

                scm {
                    url = ext.publishing.scm
                }
            }
        }
    }
}

private fun Project.configureDokka() {
    pluginManager.withPlugins(Plugins.ORG_JETBRAINS_DOKKA) {
        extensions.configure<DokkaExtension> {
            dokkaGeneratorIsolation = ClassLoaderIsolation()
        }

        tasks.withType<LogHtmlPublicationLinkTask>().configureEach {
            enabled = false
        }

        pluginManager.withPlugin(Plugins.MAVEN_PUBLISH) {
            val dokkaGenerate = tasks.named<DokkaGeneratePublicationTask>("dokkaGeneratePublicationHtml")
                .flatMap(DokkaGeneratePublicationTask::outputDirectory)

            val dokkaJar = tasks.register<Jar>("dokkaJar") {
                from(dokkaGenerate)
                archiveClassifier = "javadoc"
            }

            extensions.getByType<PublishingExtension>().publications.withType<MavenPublication>().configureEach {
                if (providers.isCI.get()) artifact(dokkaJar)
            }
        }

    }
}

private fun Project.configureSigning(ext: ConventionsExtension) {
    pluginManager.withPlugins(Plugins.MAVEN_PUBLISH, Plugins.SIGNING) {
        val publications = extensions.getByType<PublishingExtension>().publications

        extensions.configure<SigningExtension> {
            setRequired(providers.isRelease)

            sign(publications)

            tasks.withType<Sign>().configureEach {
                signatory = ext.signing.takeIf { isRequired }
            }
        }

        // Workaround for gradle issue:
        // https://github.com/gradle/gradle/issues/26132
        // https://youtrack.jetbrains.com/issue/KT-61313/Kotlin-MPP-Gradle-Signing-plugin-Task-linkDebugTestLinuxX64-uses-this-output-of-task-signLinuxX64Publication
        // https://github.com/gradle/gradle/issues/26091
        // https://youtrack.jetbrains.com/issue/KT-46466/Kotlin-MPP-publishing-Gradle-7-disables-optimizations-because-of-task-dependencies
        tasks.withType<AbstractPublishToMaven>().configureEach {
            mustRunAfter(tasks.withType<Sign>())
        }
    }
}

@Suppress("UnstableApiUsage")
private fun Project.configureCentralRepository() {
    // TODO: use gradle-maven-publish-plugin or nexus for proper publishing
    // TODO: in isolated projects there is no way to get to the real build directory of the root project as that can be configured to something different than `build`
    val output = rootProject.isolated.projectDirectory.dir("build/maven-central-bundle")

    pluginManager.withPlugins(Plugins.MAVEN_PUBLISH) {
        extensions.getByType<PublishingExtension>().repositories {
            val repo = maven { name = "Central" }

            gradle.taskGraph.whenReady {
                val needsConfiguring = tasks.withType<PublishToMavenRepository>()
                    .matching { it.repository == repo }.names.any { hasTask("$taskPrefix:$it") }

                if (needsConfiguring) repo.setUrl(output)
            }
        }
    }
}

private fun Project.configureGitLabRepository() {
    pluginManager.withPlugin(Plugins.MAVEN_PUBLISH) {
        extensions.configure<PublishingExtension> {
            val repo = repositories.maven { name = "GitLab" }

            gradle.taskGraph.whenReady {
                val needsConfiguring = tasks.withType<PublishToMavenRepository>()
                    .matching { it.repository == repo }.names.any { hasTask("$taskPrefix:$it") }

                if (needsConfiguring) {
                    val ciApiUrl = providers.environmentVariable("CI_API_V4_URL")
                    val ciProjectId = providers.environmentVariable("CI_PROJECT_ID")
                    val ciJobToken = providers.environmentVariable("CI_JOB_TOKEN")

                    val url = ciApiUrl.zip(ciProjectId) { url, id ->
                        uri("$url/projects/$id/packages/maven")
                    }

                    repo.setUrl(url)
                    repo.authentication.register<HttpHeaderAuthentication>("header")

                    repo.credentials(HttpHeaderCredentials::class) {
                        name = "Job-Token"
                        value = ciJobToken.get()
                    }
                }
            }
        }
    }
}

