plugins {
    multiplatform
    serialization
    mokkery
}

kotlin {
    withJavaBased()
    withLinux()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityApiServer)
            api(projects.trixnityServerserverapi.trixnityServerserverapiModel)

            api(libs.ktor.server.auth)

            implementation(libs.ktor.server.contentNegotiation)
            implementation(libs.ktor.server.doubleReceive)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)

            implementation(libs.ktor.server.testHost)
            implementation(libs.ktor.server.resources)
            implementation(libs.ktor.server.contentNegotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
    }
}