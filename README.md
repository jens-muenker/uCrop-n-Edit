[![](https://jitpack.io/v/jens-muenker/uCrop-n-Edit.svg)](https://jitpack.io/#jens-muenker/uCrop-n-Edit) [![](https://jitpack.io/v/jens-muenker/uCrop-n-Edit/month.svg)](https://jitpack.io/#jens-muenker/uCrop-n-Edit)
# uCrop'n'Edit - Image Cropping and Editing Library for Android

This repository is a fork of <a href="https://github.com/krokyze/uCrop-n-Edit">uCrop'n'Edit</a>, which is in turn a fork of <a href="https://github.com/Yalantis/uCrop">uCrop</a>. I fixed some bugs, updated the dependencies and gradle, and converted much of the code to Kotlin. Furthermore, I added the option to use an ActivityResultLauncher instead of onActivityResult which is deprecated. In addition, in the changelogs you can see all other features I added.

# Features

<a href="https://github.com/krokyze/uCrop-n-Edit">uCrop'n'Edit</a> extends <a href="https://github.com/Yalantis/uCrop">uCrop</a> by adding the ability to change Brightness, Contrast, Saturation, and Sharpness of images. I updated everything and added a few things. You can see all changes in the changelog.

<img align="right" src="preview.gif" width="150" height="280"/>

* image compression format (e.g. PNG, JPEG, WEBP), compression
* image compression quality [0 - 100]. PNG which is lossless, will ignore the quality setting.
* change Brightness, Contrast, Saturation, and Sharpness of images
* whether all gestures are enabled simultaneously
* maximum size for Bitmap that is decoded from source Uri and used within crop view. If you want to override the default behaviour.
* toggle whether to show crop frame/guidelines
* setup color/width/count of crop frame/rows/columns
* choose whether you want rectangle or oval(`options.setCircleDimmedLayer(true)`) crop area
* the UI colors (Toolbar, StatusBar, active widget state)
* and more...

# Support This Project
If this library is useful to you or your apps, consider supporting its development:

[!["Buy Me A Coffee"](https://www.buymeacoffee.com/assets/img/custom_images/orange_img.png)](https://buymeacoffee.com/jens.muenker)

# Branches and variants

There are only two branches: `main` (release state) and `develop` (development). The former native variant (with a C++ image library) is discontinued; versions `4.1.1` and older remain available for it through the JitPack tags. Supported formats are JPEG, PNG, BMP, **WebP** and other [formats supported by Android](https://developer.android.com/media/platform/supported-formats#image-formats).

# Usage

1. Include the library as a local library project in your build.gradle:

    ```
	allprojects {
		repositories {
			...
			maven { url 'https://jitpack.io' }
		}
	}
	
	...
	
	dependencies {
	        implementation 'com.github.jens-muenker:uCrop-n-Edit:version'
	}
    ```

2. Nothing else is needed: `UCropActivity` is declared in the manifest of the library. The UI is built with Jetpack Compose, so your app does not need AppCompat.

    
### ActivityResultLauncher


3. Create an ActivityResultLauncher and handle uCrop result.

    ```kotlin
    private val activityResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri = UCrop.getOutput(result.data!!)!!
        }
    }
    ```

4. The uCrop configuration is created using the builder pattern.

    ```kotlin
    UCrop.of(sourceUri, destinationUri)
        .withAspectRatio(16, 9)
        .withMaxResultSize(maxWidth, maxHeight)
        .start(context, activityResultLauncher)
    ```

[Here](https://github.com/jens-muenker/uCrop-n-Edit/blob/main/UCrop-Options.md) you can find possible options. The editing screen supports light and dark mode out of the box; see the [theming guide](docs/Theming.md) for all colors and how to customize them.

# Compatibility

  * Library - Android 6.0+ (API 23), built with Java 21, AGP 9 and Gradle 9
  * Sample - Android 6.0+ (API 23)

# Feedback and Contributions

If you have any ideas for uCrop'n'Edit, feel free to let me know. I will try my best to keep this up to date. If you find any bugs, please add a new issue.

# Development

```bash
./gradlew :ucrop:testDebugUnitTest :ucrop:jacocoTestCoverageVerification   # unit tests, at least 80 % line coverage
./gradlew :ucrop:lintDebug                                                  # lint
./gradlew :sample:assembleActivityDebug                                     # sample app
```

Pull requests go to `develop`; releases are merged from `develop` to `main` via `release/X.Y.Z`. CI runs build, lint, unit tests, coverage gate and a Trivy scan on GitHub-hosted runners. Dependencies are updated by Renovate.

# Changelog

See [CHANGELOG.md](CHANGELOG.md).

# License

This software is licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.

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

Based on [uCrop](https://github.com/Yalantis/uCrop):

    Copyright 2017, Yalantis

    Licensed under the Apache License, Version 2.0, see the link above.
