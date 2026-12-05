plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.sonarqube)
}

sonar {
    properties {
        property("sonar.projectKey", "datanerd_SoarLog")
        property("sonar.organization", "datanerd")
        // Lint doesn't run in CI yet, so there is no report to import. Remove this line when lint is back in CI.
        property("sonar.androidLint.reportPaths", "")
        // Launcher icons and fonts under res are binary files, not source text.
        property("sonar.exclusions", "**/*.webp,**/*.png,**/*.jpg,**/*.ttf,**/*.otf")
    }
}
