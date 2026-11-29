plugins {
    alias(libs.plugins.positional.library.android)
    alias(libs.plugins.positional.metro)
}

android {
    namespace = "io.trewartha.positional.compass"
}

dependencies {
    api(projects.core.di)
    api(projects.core.measurement)
    api(libs.kotlinx.coroutines.core)
    api(libs.metro.runtime)

    testFixturesImplementation(projects.core.measurement)
    testFixturesImplementation(testFixtures(projects.core.measurement))
    testFixturesImplementation(projects.core.test)

    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
