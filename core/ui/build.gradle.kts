plugins {
    alias(libs.plugins.positional.library.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.positional.metro)
}

android {
    namespace = "io.trewartha.positional.core.ui"
}

dependencies {
    constraints {
        // Older core-ktx releases repeat classes that androidx.core:core contains.
        // Remove when buildHealth reports no duplicate classes without this.
        implementation(libs.androidx.core.ktx)
    }

    api(projects.core.di)
    api(libs.androidx.appcompat)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.foundation.layout)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.text)
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.datetime)
    api(libs.metro.runtime)

    implementation(libs.androidx.annotation)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.androidx.compose.runtime.annotation)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.unit)
    implementation(libs.androidx.compose.uiTooling)
    implementation(libs.androidx.compose.uiToolingPreview)
    implementation(libs.androidx.core)
    implementation(libs.composePlaceholder)
    implementation(libs.markwon)

    testImplementation(projects.core.test)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "kotlin.time.ExperimentalTime",
        )
    }
}
