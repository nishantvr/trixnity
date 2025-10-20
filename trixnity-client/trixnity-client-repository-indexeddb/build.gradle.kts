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

            api(libs.juulLabs.indexeddb)
        }

        commonTest.dependencies {
            implementation(projects.trixnityClient.clientRepositoryTest)
        }
    }
}
