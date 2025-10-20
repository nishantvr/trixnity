import net.folivo.trixnity.conventions.Plugins
import org.gradle.plugin.use.PluginDependenciesSpec
import org.gradle.plugin.use.PluginDependencySpec

// In toplevel so it can be easily discovered and used in the plugins { } dsl

inline val PluginDependenciesSpec.multiplatform: PluginDependencySpec
    get() = id(Plugins.ORG_JETBRAINS_KOTLIN_MULTIPLATFORM)

inline val PluginDependenciesSpec.android: PluginDependencySpec
    get() = id(Plugins.COM_ANDROID_LIBRARY)

inline val PluginDependenciesSpec.serialization: PluginDependencySpec
    get() = id(Plugins.ORG_JETBRAINS_KOTLIN_PLUGIN_SERIALIZATION)

inline val PluginDependenciesSpec.download: PluginDependencySpec
    get() = id(Plugins.DE_UNDERCOUCH_DOWNLOAD)

inline val PluginDependenciesSpec.mokkery: PluginDependencySpec
    get() = id(Plugins.DEV_MOKKERY)

inline val PluginDependenciesSpec.room: PluginDependencySpec
    get() = id(Plugins.ANDROIDX_ROOM)

inline val PluginDependenciesSpec.ksp: PluginDependencySpec
    get() = id(Plugins.COM_GOOGLE_DEVTOOLS_KSP)

inline val PluginDependenciesSpec.kover: PluginDependencySpec
    get() = id(Plugins.ORG_JETBRAINS_KOTLINX_KOVER)

inline val PluginDependenciesSpec.dokka: PluginDependencySpec
    get() = id(Plugins.ORG_JETBRAINS_DOKKA)