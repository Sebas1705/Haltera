# Screenshot tests

Key screens and the shared components are rendered on the JVM (Robolectric with native graphics) and compared
with committed PNGs by [Roborazzi](https://github.com/takahirom/roborazzi). A change to the theme, a shared
component or a screen shows up as an image diff in the pull request, so look at the diffs before merging.

## What is covered

| Module | Test | Images |
|---|---|---|
| `core/ui` | `GalleryScreenshotTest` | Type scale and colours (`gallery_theme`), buttons, cards, chips, inputs and badges (`gallery_components`), error screen |
| `feature/*`, `composeApp` | `*ScreenshotTest` | Today, session, progress, nutrition, routines, exercises and Settings with sample states |

Each capture is taken in light and dark, in English and Spanish, on a phone (411 × 891 dp). Captures that ask
for `ScreenshotDevice.TABLET` add light and dark English on a landscape tablet (1280 × 800 dp, expanded width).
Images live next to the tests in `src/androidHostTest/screenshots/<name>_<device>_<language>_<theme>.png`.

The galleries in `core/ui/.../gallery/` are also the `@ThemePreviews` (light, dark, font scale 1.5) shown in the
IDE, so previews and screenshots never drift apart.

## Commands

```sh
# Check against the committed images (what CI runs)
./gradlew testAndroidHostTest -Proborazzi.test.verify=true

# Re-record after an intended visual change, then review and commit the PNGs
./gradlew testAndroidHostTest -Proborazzi.test.record=true

# One module
./gradlew :feature:today:testAndroidHostTest -Proborazzi.test.record=true
```

Without a `roborazzi.test.*` property the tests still compose every screen but write and compare nothing.

When verify fails, Roborazzi writes `<name>_actual.png` and `<name>_compare.png` (reference, new image and
diff side by side) to `<module>/build/outputs/roborazzi/`. CI uploads that folder as the `screenshot-diffs`
artifact.

## Writing a screenshot test

1. Add `implementation(project(":core:screenshot"))` to the module's `androidHostTest` dependencies.
2. Extend `ScreenshotTest` and call `captureScreenshots("<module>_<screen>") { ... }` with the screen's
   state-driven composable (the one that takes a state and callbacks, never a Koin ViewModel).
3. Build sample states with fixed dates, never the current clock, so every run renders the same pixels.
4. Record, open every new PNG and check it, then verify.

## Rendering differences between machines

Text anti-aliasing differs slightly between Windows, macOS and Linux. Comparisons tolerate 0.1 % of changed
pixels (`CHANGE_THRESHOLD` in `core/screenshot`), far below a colour, spacing or text change. The SDK used for
rendering is fixed (`SCREENSHOT_SDK`); changing it means re-recording every image.
