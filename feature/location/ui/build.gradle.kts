plugins {
    alias(libs.plugins.positional.library.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.positional.metro)
}

android {
    namespace = "io.trewartha.positional.location.ui"
}

dependencies {
    constraints {
        // Older core-ktx releases repeat classes that androidx.core:core contains.
        // Remove when buildHealth reports no duplicate classes without this.
        implementation(libs.androidx.core.ktx)
    }

    api(projects.core.di)
    api(projects.core.measurement)
    api(projects.core.ui)
    api(projects.feature.location)
    api(projects.feature.settings)
    api(libs.accompanist.permissions)
    api(libs.androidx.appcompat)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.foundation.layout)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(libs.androidx.lifecycle.viewModel)
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.serialization.core)
    api(libs.metro.runtime)
    api(libs.metro.viewModel)

    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.runtime.annotation)
    implementation(libs.androidx.compose.runtime.saveable)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.compose.ui.unit)
    implementation(libs.androidx.compose.uiTooling)
    implementation(libs.androidx.compose.uiToolingPreview)
    implementation(libs.androidx.core)
    implementation(libs.androidx.lifecycle.common)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewModel.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime)
    implementation(libs.metro.viewModel.compose)
    implementation(libs.timber)

    testImplementation(testFixtures(projects.core.measurement))
    testImplementation(testFixtures(projects.feature.location))
    testImplementation(testFixtures(projects.feature.settings))
    testImplementation(libs.junit4)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric.core)
    testImplementation(libs.robolectric.shadows.framework)
    testImplementation(libs.turbine)
    testRuntimeOnly(libs.junit.vintage.engine)
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "com.google.accompanist.permissions.ExperimentalPermissionsApi",
            "kotlin.time.ExperimentalTime",
            "kotlinx.coroutines.ExperimentalCoroutinesApi",
        )
    }
}
