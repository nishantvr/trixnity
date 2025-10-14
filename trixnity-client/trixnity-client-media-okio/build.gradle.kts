plugins {
    multiplatform
    serialization
}

kotlin {
    withJsNode()
    withJavaBased()
    withNatives()

    sourceSets {
        configureEach {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }

        commonMain.dependencies {
            implementation(projects.trixnityClient)

            api(libs.okio)
        }

        jsMain.dependencies {
            implementation(libs.okio.nodefilesystem)
        }
        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
            implementation(libs.okio.fakefilesystem)
        }
    }
}
