plugins {
    alias(libs.plugins.positional.library.jvm)
}

dependencies {
    testImplementation(projects.core.test)
    testImplementation(libs.kotest.assertions.core)
}
