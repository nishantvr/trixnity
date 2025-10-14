package net.folivo.trixnity.conventions

import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.apply
import org.gradle.toolchains.foojay.FoojayToolchainsConventionPlugin


class SettingsConventionsPlugin : Plugin<Settings> {
    override fun apply(target: Settings) {
        target.apply<FoojayToolchainsConventionPlugin>()

        target.extensions.create("conventions", ConventionsExtension::class.java)

        @Suppress("UnstableApiUsage")
        target.gradle.lifecycle.beforeProject {
            apply<ProjectConventionsPlugin>()
        }
    }
}