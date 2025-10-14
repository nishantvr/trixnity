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
            api(projects.trixnityClientserverapi.trixnityClientserverapiClient)
            api(projects.trixnityCrypto)

            api(libs.koin.core)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
            implementation(projects.ktorTestUtils)

            // TODO: this should be removed
            implementation(libs.kotest.common)

            implementation(libs.ktor.client.mock)
        }
    }
}
