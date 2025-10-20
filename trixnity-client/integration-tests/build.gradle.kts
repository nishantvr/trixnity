plugins {
    multiplatform
    serialization
}

kotlin {
    withJavaBased()

    sourceSets {
        configureEach {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }

        commonTest.dependencies {
            implementation(projects.trixnityClient)
            implementation(projects.trixnityClient.trixnityClientRepositoryExposed)
            implementation(projects.trixnityClient.trixnityClientRepositoryRoom)
            implementation(projects.trixnityTestUtils)

            implementation(libs.androidx.sqlite.bundled)
        }

        jvmTest.dependencies {
            implementation(libs.ktor.client.java)
            implementation(libs.ktor.client.logging)
            implementation(libs.testcontainers)
            implementation(libs.testcontainers.postgresql)
            implementation(libs.testcontainers.junitJupiter)
            implementation(libs.h2)
            implementation(libs.postgresql)
            implementation(libs.hikari)
            implementation(libs.logback.classic)
            implementation(libs.openjdk.jol)
        }
    }
}