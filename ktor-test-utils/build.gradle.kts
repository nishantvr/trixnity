plugins {
    multiplatform
    serialization
}

kotlin {
    withDefaults()

    sourceSets {
        commonMain.dependencies {
            api(projects.trixnityClientserverapi.trixnityClientserverapiModel)

            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.resources)
        }
    }
}