plugins {
    multiplatform
    serialization
}

kotlin {
    withJavaBased()
    withLinux()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityApiServer)
            api(projects.trixnityApplicationserviceapi.trixnityApplicationserviceapiModel)

            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.contentNegotiation)
            implementation(libs.ktor.server.resources)
            implementation(libs.ktor.server.auth)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)

            implementation(libs.ktor.server.testHost)
        }
    }
}