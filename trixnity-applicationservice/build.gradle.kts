plugins {
    multiplatform
    serialization
}

kotlin {
    withJavaBased()
    withLinux()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityClientserverapi.trixnityClientserverapiClient)
            api(projects.trixnityApplicationserviceapi.trixnityApplicationserviceapiServer)

            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.statusPages)
            implementation(libs.ktor.server.contentNegotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)

            implementation(projects.ktorTestUtils)
            implementation(libs.ktor.server.testHost)
        }
    }
}