# Changelog

All changes of this project are listed in this file. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versions follow [Semantic Versioning](https://semver.org/).

## [6.0.1] - unreleased

### Fixed
- Cropping the whole image could return a picture one or more pixels smaller than the source, for example 2999 x 4000 instead of 3000 x 4000 in landscape (#77)

## [6.0.0] - 2026-12-28

### Changed (breaking)
- The minimum SDK is API 24 (Android 7.0, previously 23), which `androidx.core` 1.20 requires (#65).

### Added
- Side layout for landscape and large tablets, following Material 3 Expressive: the tabs move into a navigation rail and toolbar and controls into a panel next to the image, so the image uses the full height. The library chooses the layout by the size of its own area; portrait on phones is unchanged (#69).

### Changed
- Updated `androidx.core:core-ktx` to 1.20.0 (#65), `activity-compose` to 1.13.1, `fragment-ktx` to 1.9.2 and Gradle to 9.9.4.
- The library no longer ships a rule that keeps all of its classes, and its release build is not minified, so R8 can shrink it together with the app (#68).
- `activity-compose`, `fragment-ktx` and `okhttp` are published as `api` dependencies because the public API uses their types (#68).
- `ui-tooling-preview` is no longer a dependency of the published library (#68).
- The library ships a baseline profile (#68).
- The icons `ucrop_ic_angle` and `ucrop_ic_done` are vector drawables instead of PNG files (#68).

### Fixed
- Moving the sharpness wheel could crash with an `OutOfMemoryError`. The preview now computes one picture at a time and keeps the previous one if the memory is not sufficient (#67).
- Saving a large animated GIF could run out of memory. The canvas limit now also follows the memory of the app, and larger files follow `GifOversizeBehavior` (#68).
- Every gesture frame recomposed the whole crop screen (#68).
- Running out of memory while applying the EXIF rotation led to a wrongly oriented image; a smaller picture is loaded instead (#68).
- The frames of the animated preview stayed in memory while the app was in the background (#68).
- The result is written through a temporary file instead of being encoded in memory (#68).
- A crop with a fixed aspect ratio could be one pixel off, for example 1331 x 1332 for 1:1 (#68).
- Rotating the device or resizing the window keeps the selected part of the image. Previously the image was not mapped along with the frame. Apps no longer need to lock the orientation of `UCropActivity` (#69).
- The toolbar keeps clear of a display cutout at the side (#69).

## [5.0.1] - 2026-12-10

### Changed
- Updated the Android Gradle Plugin to 9.5.3, Gradle to 9.9.3, Kotlin and the Compose compiler plugin to 2.5.0 and MockK to 1.14.13.

### Fixed
- The release workflow no longer fails when the GitHub release already exists.

## [5.0.0] - 2026-12-07

### Changed (breaking)
- The UI is completely rebuilt with Jetpack Compose. The view classes `UCropView`, `OverlayView`, `CropImageView`, `GestureCropImageView`, `TransformImageView`, `HorizontalProgressWheelView`, `AspectRatioTextView` and `ControlLayout` and all XML layouts are removed.
- `UCropActivity` is now a `ComponentActivity` (previously `AppCompatActivity`). AppCompat is no longer needed. The activity is declared in the library manifest, apps no longer have to declare it themselves.
- The minimum SDK is API 23 (previously 21) because current AndroidX and Compose versions require it. The build uses Java 21, AGP 9.5 and Gradle 9.9.
- The native variant is discontinued. Only the non-native variant remains, on the branches `main` and `develop`.
- Helper classes (`BitmapLoadUtils`, `FileUtils`, `EglUtils`, `CubicEasing`, `ImageHeaderParser`, `BitmapLoadTask`, `BitmapCropTask`) are no longer public. The freestyle crop mode no longer has a "pass through" mode.
- The resources `ucrop_color_*`, `ucrop_default_*` and the styles/attributes of the views are removed. Colors and sizes are set via `UCrop.Options`.

### Changed
- The control panel follows Material 3 Expressive: the selected tab gets a pill-shaped indicator with spring animations, the tab bar and the wheel area are taller so the selected icon and label are no longer cramped, and the panel has larger rounded corners (#50).
- The UI follows the system dark mode. Colors that are not set through `UCrop.Options` use light or dark defaults; explicitly set colors apply to both themes. Text and icons on custom surfaces are chosen for contrast. See `docs/Theming.md` (#50).

### Fixed
- The tab bar now extends behind the navigation bar instead of leaving a gap below it (#50).
- The easing curves `easeOut` and `easeInOut` had been ported incorrectly and ran linearly or distorted.
- With a maximum result size set, the image was not downscaled correctly.
- Cropping with sharpness lost brightness, contrast and saturation, and the filtered result ignored format and quality (always JPEG 100). Filters are now applied before saving.
- HTTP errors while loading internet images are reported.

### Added
- `UCrop.Options.setKeepGifAnimation(true)` crops, rotates and filters animated GIFs without losing the animation (#2).
- Settings for animated GIFs: animated preview, size limits and behavior above them (`GifOversizeBehavior`), dithering, number of colors, alpha threshold, speed, loop count and frame step.
- `UCrop.Options.setTabBarColor(Int)` and `setTabIconColor(Int)` set the background of the tab bar and the icons of the unselected tabs (#50).
- `UCrop.Options.setRotationEnabled(false)` hides the rotate tab and disables the rotation gesture (#45).
- Wheel, 90 degree button, reset button and gesture of the rotation can be switched off individually; zooming can be switched off with `setScaleEnabled(false)`, `setScaleGestureEnabled(false)` and `setDoubleTapZoomEnabled(false)`.
- Sharpness filter without RenderScript (pure Kotlin), TalkBack actions for the wheels.
- Unit tests with more than 80 % line coverage, CI with GitHub Actions, Trivy and Renovate.
- The Apache License 2.0 text as `LICENSE` file, the license section in the README and the matching license in the published POM.

## Earlier versions

Entries up to 4.1.1 come from the README.

## [4.1.1-non-native]
- added wrapper controls color: https://github.com/jens-muenker/uCrop-n-Edit/issues/35
- fixed https://github.com/jens-muenker/uCrop-n-Edit/issues/37
- updated dependencies and gradle

## [4.1.1]
- added wrapper controls color: https://github.com/jens-muenker/uCrop-n-Edit/issues/35
- updated dependencies and gradle

## [4.1.0-non-native]
- fixed https://github.com/jens-muenker/uCrop-n-Edit/issues/32
- refactored code
- updated dependencies and gradle

## [4.1.0]
- fixed https://github.com/jens-muenker/uCrop-n-Edit/issues/32
- refactored code
- updated dependencies and gradle

## [4.0.4-non-native]
- improved support for edge-to-edge displays (thanks to [MankinChung](https://github.com/MankinChung) https://github.com/jens-muenker/uCrop-n-Edit/pull/28)
- updated dependencies and gradle

## [4.0.4]
- improved support for edge-to-edge displays (thanks to [MankinChung](https://github.com/MankinChung) https://github.com/jens-muenker/uCrop-n-Edit/pull/28)
- updated dependencies and gradle

## [4.0.3-non-native]
- add support for edge-to-edge displays
- fixed #24

## [4.0.3]
- add support for edge-to-edge displays
- fixed #24

## [4.0.2-non-native]
- fixed #20 and #21
- fixed an Android API error

## [4.0.2]
- fixed #20 and #21
- fixed an Android API error

## [4.0.1-non-native]
- fixed a file size bug (https://github.com/Yalantis/uCrop/pull/926)

## [4.0.0-non-native]
- replaced native libraries with Kotlin implementations
- added support for webp (and possibly other [Android-supported image formats](https://developer.android.com/media/platform/supported-formats#image-formats), but I have not tested it yet)
- migrated AsyncTask to Kotlin Coroutines
- updated deprecated code to modern APIs

## [3.0.9]
- updated `compileSdk` and `targetSdk` to Android API level 35 (Android 15)
- recompiled native libraries to support 16kB page sizes for improved compatibility and performance - [Learn more](https://developer.android.com/guide/practices/page-sizes#ndk-build_1)
- modified ProGuard rules to reduce APK sizes (https://github.com/jens-muenker/uCrop-n-Edit/issues/16)

## [3.0.8]

- set sourceCompatibility and targetCompatibility to Java 17 as requested by the community (see issue #14)
- updated libpng and libjpeg (used by CImg) to their latest versions 

## [3.0.7]

- added bundle proguard rules in AAR (https://github.com/Yalantis/uCrop/pull/881)
- updated CImg to 3.4.0
- set minSdkVersion to 21
- removed support for armeabi
- updated dependencies and gradle

## [3.0.6]

- removed onActivityResult (https://github.com/jens-muenker/uCrop-n-Edit/issues/6)
- updated dependencies and gradle (https://github.com/jens-muenker/uCrop-n-Edit/issues/3)
- set sourceCompatibility and targetCompatibility to java version 21

## [3.0.5]

- added support for destination uri as a content provider uri (https://github.com/Yalantis/uCrop/pull/886)
- updated dependencies and gradle

## [3.0.4]

- updated dependencies
- added Vietnamese localization (https://github.com/Yalantis/uCrop/pull/845)
- updated French localization (https://github.com/Yalantis/uCrop/pull/838)
- updated Italian localization (https://github.com/Yalantis/uCrop/pull/878)
- updated German localization

## [3.0.3]

- transleted sample to kotlin
- added option to set titlebar text gravity and size (https://github.com/Yalantis/uCrop/pull/856)

## [3.0.2]

- downgraded gradle to 7.4 (Because jitpack.io does not support higher versions at the moment)

## [3.0.1]

- updated to newest gradle version
- added option to pass an extra-bundle to the intent. This will be passed back after the cropping.

**3.0.0** - Based on <a href="https://github.com/krokyze/uCrop-n-Edit">uCrop'n'Edit</a> 2.2.8 and <a href="https://github.com/Yalantis/uCrop">uCrop</a> 2.2.8:

- updated to newest gradle version
- updated libarys to newest versions
- added an AcivityResultLauncher for UCrop
- fixed a bug mentioned in the <a href="https://github.com/Yalantis/uCrop">uCrop</a> pull requests (https://github.com/Yalantis/uCrop/pull/809)

# License

This software is licensed under the Apache License, Version 2.0. See the <a href="https://www.apache.org/licenses/LICENSE-2.0">LICENSE</a> file for details.

    Copyright 2024, Jens Münker

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.

For <a href="https://github.com/Yalantis/uCrop">uCrop</a>:

    Copyright 2017, Yalantis

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
