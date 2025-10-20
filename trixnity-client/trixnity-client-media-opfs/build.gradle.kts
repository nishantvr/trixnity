plugins {
    multiplatform
    serialization
}

kotlin {
    withJsBrowser()

    sourceSets {
        configureEach {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }

        commonMain.dependencies {
            implementation(projects.trixnityClient)

            // TODO: migrate to catalog
            api(project.dependencies.platform(libs.kotlin.wrappers.bom))
            api(libs.kotlin.wrappers.browser)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
        }
    }
}
