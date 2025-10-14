import net.folivo.trixnity.conventions.Plugins
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

fun KotlinMultiplatformExtension.withDefaults() {
    withWeb()
    withNatives()
    withJavaBased()
}


fun KotlinMultiplatformExtension.withWeb() {
    // TODO: wasm in the future

    withJsBrowser()
    withJsNode()
}


fun KotlinMultiplatformExtension.withJavaBased() {
    jvm()
    project.pluginManager.withPlugin(Plugins.COM_ANDROID_LIBRARY) { androidTarget() }
}


fun KotlinMultiplatformExtension.withNatives() {
    withApple()
    withLinux()
    withWindows()
}


fun KotlinMultiplatformExtension.withApple() {
    withMacos()
    withIos()
}


fun KotlinMultiplatformExtension.withLinux() {
    // TODO: arm64 in the future

    linuxX64()
}


fun KotlinMultiplatformExtension.withWindows() {
    mingwX64()
}


fun KotlinMultiplatformExtension.withMacos() {
    macosX64()
    macosArm64()
}


fun KotlinMultiplatformExtension.withIos() {
    iosX64()
    iosArm64()
    iosSimulatorArm64()
}


fun KotlinMultiplatformExtension.withJsBrowser() {
    js { browser() }
}


fun KotlinMultiplatformExtension.withJsNode() {
    js { nodejs() }
}








