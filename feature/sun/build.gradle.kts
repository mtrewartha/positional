plugins {
    alias(libs.plugins.positional.library.jvm)
    alias(libs.plugins.positional.metro)
}

dependencies {
    api(projects.core.di)
    api(projects.core.measurement)
    api(libs.kotlinx.datetime)
    api(libs.metro.runtime)

    testFixturesApi(projects.core.measurement)
    testFixturesApi(libs.kotlinx.datetime)

    testImplementation(projects.core.test)
    testImplementation(testFixtures(projects.core.measurement))
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotlinx.coroutines.core)
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
        )
    }
}
