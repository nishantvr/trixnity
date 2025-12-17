plugins {
    kotlin("multiplatform")
}

kotlin {
    jvmToolchain()
    addJvmTarget()
    addWebTarget(rootDir)
    addNativeTargets()

    sourceSets {
        val commonMain by getting

        commonMain.dependencies {
            api(projects.trixnityCryptoDriver)
            api(projects.trixnityTestUtils)
        }
    }
}