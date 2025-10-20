plugins {
    multiplatform
    serialization
}

kotlin {
    withDefaults()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityApiClient)
            api(projects.trixnityServerserverapi.trixnityServerserverapiModel)

            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.client.resources)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
            implementation(projects.ktorTestUtils)

            implementation(libs.ktor.client.mock)
        }

    }
}