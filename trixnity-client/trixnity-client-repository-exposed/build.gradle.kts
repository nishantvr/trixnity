plugins {
    multiplatform
    serialization
}

kotlin {
    withJavaBased()

    sourceSets {
        configureEach {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }

        commonMain.dependencies {
            implementation(projects.trixnityClient)

            api(libs.exposed.core)

            implementation(libs.exposed.dao)
            implementation(libs.exposed.jdbc)
        }
        commonTest.dependencies {
            implementation(projects.trixnityClient.clientRepositoryTest)

            implementation(libs.h2)
        }
    }
}
