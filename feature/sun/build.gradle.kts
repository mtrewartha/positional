plugins {
    alias(libs.plugins.positional.library.jvm)
}

dependencies {
    api(projects.core.measurement)
    api(libs.kotlinx.datetime)

    testImplementation(projects.core.test)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
        )
    }
}
