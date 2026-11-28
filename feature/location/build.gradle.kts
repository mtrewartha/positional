plugins {
    alias(libs.plugins.positional.library.android)
    alias(libs.plugins.positional.metro)
}

android {
    namespace = "io.trewartha.positional.location"
}

dependencies {
    api(projects.core.di)
    api(projects.core.measurement)
    api(libs.kotlinx.coroutines.core)
    api(libs.metro.runtime)

    gmsApi(libs.google.playServices.location)

    implementation(libs.androidx.core.core)
    implementation(libs.timber)

    gmsImplementation(libs.kotlinx.coroutines.playServices)

    testFixturesImplementation(projects.core.measurement)
    testFixturesImplementation(testFixtures(projects.core.measurement))
    testFixturesImplementation(projects.core.test)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
        )
    }
}
