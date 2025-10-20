plugins {
    multiplatform
    serialization
}

kotlin {
    withDefaults()

    sourceSets {
        configureEach {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }

        commonMain.dependencies {
            implementation(projects.trixnityClient)

            api(projects.trixnityTestUtils)
        }
    }
}