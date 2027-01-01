plugins {
    alias(libs.plugins.positional.library.android)
}

android {
    namespace = "io.trewartha.positional.compass"
}

dependencies {
    api(projects.core.measurement)
    api(libs.kotlinx.coroutines.core)

    testFixturesImplementation(projects.core.measurement)
    testFixturesImplementation(testFixtures(projects.core.measurement))
    testFixturesImplementation(projects.core.test)

    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric.core)
    testImplementation(libs.robolectric.junitPlatform)
    testImplementation(libs.robolectric.shadows.framework)
    testImplementation(libs.turbine)
}
