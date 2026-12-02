// Screenshot-test helpers (Roborazzi on Robolectric). Only host tests depend on this module: add
// `implementation(project(":core:screenshot"))` to a module's androidHostTest dependencies. See docs/SCREENSHOTS.md.
plugins {
    alias(libs.plugins.kmp.core)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.compose.core)
            implementation(project(":core:ui"))
        }
        androidMain.dependencies {
            api(libs.junit4)
            api(libs.robolectric)
            api(libs.roborazzi)
            api(libs.roborazzi.compose)
            api(libs.androidx.compose.ui.test.junit4)
            // Declares the activity the Compose test rule launches; merged into the consumers' test manifest.
            api(libs.androidx.compose.ui.test.manifest)
        }
    }
}
