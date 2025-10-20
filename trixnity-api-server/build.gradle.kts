plugins {
    multiplatform
    serialization
}

kotlin {
    withJavaBased()
    withLinux()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityCore)

            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.contentNegotiation)
            implementation(libs.ktor.server.resources)
            implementation(libs.ktor.server.statusPages)
            implementation(libs.ktor.serialization.kotlinx.json)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)

            implementation(libs.ktor.server.testHost)
        }
    }
}