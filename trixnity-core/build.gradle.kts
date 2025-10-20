plugins {
    multiplatform
    serialization
}

kotlin {
    withDefaults()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityUtils)
            api(libs.kotlinx.serialization.json)
            api(libs.ktor.http)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
        }
    }
}