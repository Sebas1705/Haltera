plugins { alias(libs.plugins.kmp.feature) }

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.compose.core)
            implementation(libs.navigation.compose)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.koin.core)
            implementation(libs.bundles.koin.compose.bundle)
            // QR code of a shared routine (spec §10.1).
            implementation(libs.qrose)

            implementation(project(":core:common"))
            implementation(project(":core:ui"))
            implementation(project(":core:units"))
            implementation(project(":core:datastore"))
            // Repository interfaces, models and use cases (implementations stay internal to data:repository).
            implementation(project(":domain:usecases"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
            implementation(project(":core:testing"))
        }
        androidHostTest.dependencies {
            implementation(kotlin("test"))
            implementation(project(":core:screenshot"))
        }
    }
}

compose.resources {
    packageOfResClass = "es.sebas1705.haltera.feature.routines.resources"
    publicResClass = false
}
