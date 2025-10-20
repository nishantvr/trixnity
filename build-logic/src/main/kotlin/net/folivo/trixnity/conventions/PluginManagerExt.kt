package net.folivo.trixnity.conventions

import org.gradle.api.plugins.PluginManager

internal fun PluginManager.withPlugins(pluginIds: List<String>, configure: () -> Unit) {
    return if (pluginIds.isEmpty()) configure()
    else withPlugin(pluginIds.first()) {
        withPlugins(pluginIds.drop(1), configure)
    }
}

internal fun PluginManager.withPlugins(vararg pluginIds: String, configure: () -> Unit) {
    return withPlugins(pluginIds.toList(), configure)
}