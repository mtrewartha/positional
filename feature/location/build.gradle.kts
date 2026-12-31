plugins {
    alias(libs.plugins.positional.library.android)
}

android {
    namespace = "io.trewartha.positional.location"
}

dependencies {
    api(projects.core.measurement)
    api(libs.kotlinx.coroutines.core)

    implementation(libs.androidx.core)
    implementation(libs.timber)

    gmsImplementation(libs.google.playServices.location)
    gmsImplementation(libs.kotlinx.coroutines.playServices)

    testFixturesImplementation(projects.core.measurement)
    testFixturesImplementation(testFixtures(projects.core.measurement))
    testFixturesImplementation(projects.core.test)
    testFixturesApi(libs.kotest.property)
    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.junit.jupiter.params)
    testImplementation(libs.junit4)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric.core)
    testImplementation(libs.robolectric.junitPlatform)
    testImplementation(libs.robolectric.shadows.framework)
    testImplementation(libs.turbine)
    testRuntimeOnly(libs.junit.vintage.engine)
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
        )
    }
}
