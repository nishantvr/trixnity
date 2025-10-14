import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import kotlinx.kover.gradle.plugin.dsl.GroupingEntityType
import net.folivo.trixnity.conventions.trixnitySubprojects
import org.jetbrains.dokka.gradle.tasks.DokkaGenerateTask

tasks.register<Copy>("dokkaHtmlToWebsite") {
    from(tasks.dokkaGeneratePublicationHtml.flatMap(DokkaGenerateTask::outputDirectory))
    into(layout.projectDirectory.dir("website/static/api"))
}

kover {
    reports.total.log {
        format = "Total test coverage: <value>%"
        coverageUnits = CoverageUnit.INSTRUCTION
        groupBy = GroupingEntityType.APPLICATION
    }
}

dependencies {
    subprojects.forEach { kover(it) }
    trixnitySubprojects.forEach { dokka(it) }
}

