plugins {
    alias(libs.plugins.positional.library.jvm)
}

dependencies {
    api(libs.kotest.property)
    api(libs.kotlinx.datetime)
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
        )
    }
}