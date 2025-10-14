import com.android.utils.cxx.os.exe
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget

plugins {
    multiplatform
    serialization
    room
    ksp
}

kotlin {
    withJavaBased()
    withApple()
    withLinux()

    sourceSets {
        all {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }

        commonMain.dependencies {
            implementation(projects.trixnityClient)

            api(libs.androidx.room.runtime)
        }
        commonTest {
            dependencies {
                implementation(projects.trixnityClient.clientRepositoryTest)

                implementation(libs.androidx.sqlite.bundled)
            }
        }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

configureKsp {
    dependencies.addLater(libs.androidx.room.compiler)
}

private fun configureKsp(configure: Configuration.() -> Unit) {
    fun String.normalize() = removePrefix("ksp").replaceFirstChar(Char::lowercase)

    configurations.named { it.normalize() in kotlin.targets.names }.configureEach { configure() }
}