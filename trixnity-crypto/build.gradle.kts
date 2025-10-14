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
            api(projects.trixnityCore)
            api(projects.trixnityCryptoCore)
            api(projects.trixnityOlm)
            api(projects.trixnityClientserverapi.trixnityClientserverapiModel)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
        }
    }
}