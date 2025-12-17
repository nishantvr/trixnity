plugins {
    kotlin("multiplatform")
    kotlin("plugin.serialization")

    trixnity.publish
}

kotlin {
    jvmToolchain()
    addWebTarget(rootDir, nodeJsEnabled = false)

    sourceSets {
        all {
            languageSettings.optIn("kotlin.RequiresOptIn")
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }
        webMain {
            dependencies {
                implementation(projects.trixnityClient)

                api(project.dependencies.platform(libs.kotlin.wrappers.bom))
                api(libs.kotlin.wrappers.browser)
                implementation(libs.oshai.logging)
            }
        }
        webTest {
            dependencies {
                implementation(projects.trixnityTestUtils)
            }
        }
    }
}
