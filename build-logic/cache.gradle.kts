import java.net.URI

class CachePlugin : Plugin<Settings> {

    private class CacheConfig(
        val url: URI,
        val username: String,
        val password: String,
        val insecure: Boolean,
    )

    private fun Settings.cacheConfig(kind: String) =
        providers.environmentVariable("GRADLE_${kind}_CACHE_URL").map(URI::create).map {
            val username = providers.environmentVariable("GRADLE_${kind}_CACHE_USERNAME").get()
            val password = providers.environmentVariable("GRADLE_${kind}_CACHE_PASSWORD").get()
            val insecure = providers.environmentVariable("GRADLE_${kind}_CACHE_INSECURE").map(String::toBoolean).getOrElse(false)

            CacheConfig(it, username, password, insecure)
        }

    override fun apply(target: Settings) {

        with(target) {
            val isBuildLogic = rootProject.name == "build-logic"

            val rootSettingsDirectory = if (isBuildLogic)
                layout.settingsDirectory.dir("..")
            else
                layout.settingsDirectory

            buildCache {
                val buildCacheConfig = cacheConfig("BUILD").orNull

                local {
                    isEnabled = buildCacheConfig == null
                    directory = rootSettingsDirectory.dir(".gradle/build-cache")
                }

                remote<HttpBuildCache> {
                    isEnabled = buildCacheConfig != null

                    if (buildCacheConfig != null) {
                        url = buildCacheConfig.url
                        isAllowInsecureProtocol = buildCacheConfig.insecure
                        isPush = true
                        credentials {
                            username = buildCacheConfig.username
                            password = buildCacheConfig.password
                        }
                    }
                }
            }

            pluginManagement {
                if (!isBuildLogic)
                    includeBuild("build-logic")

                repositories {
                    cacheConfig("DEPENDENCY").orNull?.also {
                        maven {
                            url = it.url
                            isAllowInsecureProtocol = it.insecure
                            authentication {
                                credentials {
                                    username = it.username
                                    password = it.password
                                }
                            }
                        }
                    }

                    mavenCentral()
                    gradlePluginPortal()
                    google()
                }
            }

            dependencyResolutionManagement {
                repositories {
                    cacheConfig("DEPENDENCY").orNull?.also {
                        maven {
                            url = it.url
                            isAllowInsecureProtocol = it.insecure
                            authentication {
                                credentials {
                                    username = it.username
                                    password = it.password
                                }
                            }
                        }
                    }
                    mavenCentral()
                    gradlePluginPortal()
                    google()
                }

                versionCatalogs {
                    register("libs") {
                        if (isBuildLogic)
                            from(rootSettingsDirectory.files("gradle/libs.versions.toml"))
                    }
                }
            }
        }
    }
}

apply<CachePlugin>()