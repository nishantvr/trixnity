plugins {
    multiplatform
}

kotlin {
    withDefaults()

    sourceSets {
        commonMain.dependencies {
            api(libs.ktor.utils)
            api(libs.kotlinx.coroutines.core)
            api(libs.okio)
            api(libs.oshai.logging)
        }

        jsMain.dependencies {
            api(project.dependencies.platform(libs.kotlin.wrappers.bom))
            api(libs.kotlin.wrappers.browser)
        }

        commonTest.dependencies {
            implementation(projects.trixnityTestUtils)
        }

        jvmTest.dependencies {
            implementation(libs.logback.classic)
        }
    }
}