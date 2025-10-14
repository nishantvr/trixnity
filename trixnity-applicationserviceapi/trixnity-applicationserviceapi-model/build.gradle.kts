plugins {
    multiplatform
    serialization
}

kotlin {
    withDefaults()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityCore)

            implementation(libs.ktor.resources)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
        }
    }
}