package ext

import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.withType

/** Roborazzi modes, passed as Gradle properties (`-Proborazzi.test.verify=true`) to the host-test JVMs. */
private val ROBORAZZI_MODES = listOf("roborazzi.test.record", "roborazzi.test.compare", "roborazzi.test.verify")

/**
 * Screenshot tests (Roborazzi on Robolectric, helpers in `:core:screenshot`). Without a mode property they run
 * the composables but write and compare nothing, so plain `testAndroidHostTest` stays fast and OS-independent.
 *   record: ./gradlew testAndroidHostTest -Proborazzi.test.record=true
 *   verify: ./gradlew testAndroidHostTest -Proborazzi.test.verify=true   (CI)
 */
internal fun Project.configureScreenshotTests() {
    tasks.withType<Test>().configureEach {
        ROBORAZZI_MODES.forEach { name ->
            providers.gradleProperty(name).orNull?.let { systemProperty(name, it) }
            inputs.property(name, providers.gradleProperty(name).orElse("false"))
        }
        // Renders elevation shadows like a device does.
        systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}
