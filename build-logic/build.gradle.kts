import com.github.gmazzo.buildconfig.generators.BuildConfigKotlinGenerator
import com.squareup.kotlinpoet.TypeSpec


plugins {
    `kotlin-dsl`
    alias(libs.plugins.buildconfig)
}

fun Provider<PluginDependency>.asLibrary(): Provider<String> {
    return map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }
}

gradlePlugin {
    plugins {
        register("conventions") {
            id = "net.folivo.trixnity.conventions"
            version = libs.versions.trixnity.get()
            implementationClass = "net.folivo.trixnity.conventions.SettingsConventionsPlugin"
        }
    }
}

dependencies {
    implementation(libs.plugins.kotlin.multiplatform.asLibrary())
    implementation(libs.plugins.android.library.asLibrary())
    implementation(libs.plugins.kotlin.serialization.asLibrary())
    implementation(libs.plugins.download.asLibrary())
    implementation(libs.plugins.mokkery.asLibrary())
    implementation(libs.plugins.room.asLibrary())
    implementation(libs.plugins.ksp.asLibrary())
    implementation(libs.plugins.kotlinxKover.asLibrary())
    implementation(libs.plugins.dokka.asLibrary())
    implementation(libs.plugins.foojay.asLibrary())
}

buildConfig {


    forClass("net.folivo.trixnity.conventions", "Plugins") {
        useKotlinOutput { internalVisibility = true }

        generator = PublishedApiBuildConfigGenerator

        configurations.implementation.configure {
            allDependencies.matching { it.name.endsWith(".gradle.plugin") }.configureEach {
                val pluginId = name.removeSuffix(".gradle.plugin")
                buildConfigField<String>(pluginId.replace(".", "_").replace("-", "_").uppercase(), pluginId)
            }
        }

        buildConfigField<String>("MAVEN_PUBLISH", "maven-publish")
        buildConfigField<String>("SIGNING", "signing")
    }

    forClass("net.folivo.trixnity.conventions", "Versions") {
        useKotlinOutput { internalVisibility = false }

        val catalog = versionCatalogs.named("libs")

        for (alias in catalog.versionAliases) {
            buildConfigField<String>(alias.replace(".", "_").uppercase(), catalog.findVersion(alias).get().toString())
        }
    }
}

object PublishedApiBuildConfigGenerator : BuildConfigKotlinGenerator() {
    override fun adaptSpec(spec: TypeSpec): TypeSpec {
        val builder = spec.toBuilder()
            .addAnnotation(PublishedApi::class)

        builder.propertySpecs.forEachIndexed { i, spec ->
            builder.propertySpecs[i] = spec.toBuilder().addAnnotation(PublishedApi::class).build()
        }

        return builder.build()
    }
}