plugins {
    alias(libs.plugins.positional.library.jvm)
    alias(libs.plugins.positional.metro)
}

dependencies {
    api(projects.core.di)
    api(projects.core.measurement)
    api(libs.kotlinx.datetime)
    api(libs.metro.runtime)

    implementation(libs.sunriseSunset)

    testFixturesApi(projects.core.measurement)

    testImplementation(testFixtures(projects.core.measurement))
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
}
