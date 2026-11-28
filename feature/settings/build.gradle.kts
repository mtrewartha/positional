plugins {
    alias(libs.plugins.positional.library.android)
    alias(libs.plugins.wire)
    alias(libs.plugins.positional.metro)
}

android {
    namespace = "io.trewartha.positional.settings"
}

dependencies {
    api(projects.core.di)
    api(projects.core.measurement)
    api(libs.kotlinx.coroutines.core)
    api(libs.metro.runtime)
    api(libs.okio)

    implementation(libs.androidx.dataStore)
    implementation(libs.androidx.dataStore.core)
    implementation(libs.wire.runtime)

    testFixturesApi(projects.core.measurement)

    testFixturesImplementation(projects.core.test)
    testFixturesImplementation(libs.kotest.property)
    testImplementation(libs.junit4)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric.core)
    testImplementation(libs.robolectric.shadows.framework)
    testImplementation(libs.turbine)
    testRuntimeOnly(libs.junit.vintage.engine)
}

wire {
    kotlin {}
}
