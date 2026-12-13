plugins {
    alias(libs.plugins.positional.library.jvm)
}

dependencies {
    implementation(libs.worldwind) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-reflect")
    }

    testFixturesImplementation(projects.core.test)
    testFixturesImplementation(libs.kotlin.reflect)

    testImplementation(projects.core.test)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotlinx.coroutines.core)
}
