plugins {
    multiplatform
    serialization
}

kotlin {
    withDefaults()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityCore)

            api(libs.ktor.client.core)

            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.client.resources)
            implementation(libs.ktor.serialization.kotlinx.json)
        }

        commonTest.dependencies {
            implementation(projects.ktorTestUtils)
            implementation(projects.trixnityTestUtils)

            implementation(libs.ktor.client.mock)
        }
    }
}