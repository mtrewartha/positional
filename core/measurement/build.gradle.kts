plugins {
    alias(libs.plugins.positional.library.jvm)
}

dependencies {
    implementation(libs.worldwind) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-reflect")
    }

    testFixturesImplementation(projects.core.test)
    testFixturesImplementation(libs.kotlin.reflect)

    testImplementation(libs.kotest.property)
    testImplementation(libs.kotest.assertions.core)
}
