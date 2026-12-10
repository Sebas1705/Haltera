plugins {
    alias(libs.plugins.kmp.core)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.compose.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidHostTest.dependencies {
            implementation(kotlin("test"))
            implementation(project(":core:screenshot"))
        }
    }
}

compose.resources {
    packageOfResClass = "es.sebas1705.haltera.core.ui.resources"
    publicResClass = false
}
