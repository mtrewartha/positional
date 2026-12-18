plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false

    alias(libs.plugins.autonomous.dependencyAnalysis)
}

dependencyAnalysis {
    structure {
        bundle("kotest-assertions-core") { includeGroup("io.kotest") }
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
