import net.folivo.trixnity.conventions.trixnitySubprojects

plugins {
    `java-platform`
    `version-catalog`
}

javaPlatform {
    allowDependencies()
}

val otherTrixnitySubprojects = trixnitySubprojects - project

dependencies {
    constraints {
        otherTrixnitySubprojects.forEach { api(it) }
    }
}

catalog {
    versionCatalog {
        version("trixnity", version.toString())

        otherTrixnitySubprojects.forEach {
            library(it.name.removePrefix("trixnity-"), it.group.toString(), it.name).versionRef("trixnity")
        }
    }
}

publishing {
    publications {
        register<MavenPublication>("trixnityPlatform") {
            artifactId = "trixnity-bom"
            from(components["javaPlatform"])
        }
        register<MavenPublication>("trixnityVersionCatalog") {
            artifactId = "trixnity-version-catalog"
            from(components["versionCatalog"])
        }
    }
}