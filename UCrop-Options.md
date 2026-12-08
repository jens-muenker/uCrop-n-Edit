# UCrop Options:

    var uCrop = of(uri, Uri.fromFile(File(cacheDir, destinationFileName)))
    val options = UCrop.Options()
    
    ... set all options here ...
    
    uCrop = uCrop.withOptions(options)
    uCrop.start(this)

### Set image format:

    options.setCompressionFormat(Bitmap.CompressFormat.JPEG) 

**or**

    options.setCompressionFormat(Bitmap.CompressFormat.PNG) 

### Set compression quality:

    options.setCompressionQuality(Chosse a number between 0 and 100 (in %)) 

### Freestyle-Crop (if you want no aspect ratio):

    options.setFreeStyleCropEnabled(true/false)  

### Set titlebar textsize:
    options.setToolbarTitleTextSize(Float)

### Set titlebar text gravity:

    options.setToolbarTitleTextGravity(Gravity.START/CENTER/END)  

### Hide bottom controls:

    options.setHideBottomControls(true/false)  

## Feature options

#### Animated GIF:

    options.setKeepGifAnimation(true/false)  

Disabled by default. When enabled, crop, rotation, maximum size and filters are applied to every frame of an animated GIF, and the result is a GIF regardless of the compression format and quality.

All following settings only apply when the animation is kept.

| Option | Effect | Default |
|--------|--------|---------|
| `setGifPreviewAnimated(Boolean)` | play the animation in the editor | `false` |
| `setGifPreviewMaxMemory(bytes)` | memory of the preview frames; above it the first frame is shown | 64 MB |
| `setGifMaxFileSize(bytes)` | largest file edited as an animation | 32 MB |
| `setGifMaxCanvasPixels(pixels)` | largest canvas edited as an animation | 4096 x 4096 |
| `setGifOversizeBehavior(behavior)` | `FAIL` or `SAVE_FIRST_FRAME` for files above the limits | `FAIL` |
| `setGifDithering(Boolean)` | smooth gradients when colors are reduced | `false` |
| `setGifMaxColors(colors)` | colors per frame, 2 to 256 | 256 |
| `setGifAlphaThreshold(alpha)` | pixels below become transparent, 0 to 255 | 128 |
| `setGifSpeed(speed)` | playback speed | 1.0 |
| `setGifLoopCount(count)` | 0 endless, n repetitions, `GIF_PLAY_ONCE` | as source |
| `setGifFrameStep(step)` | keep only every n-th frame | 1 |

#### Rotation-Feature:

    options.setRotationEnabled(true/false)  

Disabling removes the rotate tab and the rotation gesture. The orientation from EXIF is still applied.

Single parts can be switched off on their own (all enabled by default). Without wheel and both buttons the rotate tab disappears.

    options.setRotationWheelEnabled(true/false)  
    options.setRotationQuarterTurnButtonEnabled(true/false)  
    options.setRotationResetButtonEnabled(true/false)  
    options.setRotationGestureEnabled(true/false)  

#### Zoom-Feature:

    options.setScaleEnabled(true/false)  
    options.setScaleGestureEnabled(true/false)  
    options.setDoubleTapZoomEnabled(true/false)  

`setScaleEnabled(false)` removes the zoom tab, the pinch gesture and the double tap. The image is still scaled so that it fills the frame.

####  Brightness-Feature:

    options.setBrightnessEnabled(true/false)  

#### Contrast-Feature:

    options.setContrastEnabled(true/false)  

#### Saturation-Feature:

    options.setSaturationEnabled(true/false)  

#### Sharpness-Feature:

    options.setSharpnessEnabled(true/false)  


## Other options:

    options.setMaxBitmapSize(640)  
    options.setMaxScaleMultiplier(5);  
    options.setImageToCropBoundsAnimDuration(666);  
    options.setDimmedLayerColor(Color.CYAN);  
    options.setCircleDimmedLayer(true);  
    options.setShowCropFrame(false);  
    options.setCropGridStrokeWidth(20);  
    options.setCropGridColor(Color.GREEN);  
    options.setCropGridColumnCount(2);  
    options.setCropGridRowCount(1);  
    options.setToolbarCropDrawable(Drawable);  
    options.setToolbarCancelDrawable(Drawable);  


## Color palette

Without any option the UI follows the system light/dark theme. Colors set here are used in both themes. Full guide: [docs/Theming.md](docs/Theming.md).

    options.setToolbarColor(Int);  
    options.setToolbarWidgetColor(Int);  
    options.setRootViewBackgroundColor(Int);  
    options.setActiveControlsWidgetColor(Int);  
    options.setWrapperControlsColor(Int);  
    options.setTabBarColor(Int);  
    options.setTabIconColor(Int);  


## Aspect ratio options

	uCrop.useSourceImageAspectRatio() // aspect from image
	
	uCrop.withAspectRatio(Float, Float) // set 9, 16 for 9:16 etc.

	uCrop.withMaxResultSize(maxWidth (Int), maxHeight (Int)) // image can not be bigger than these values
	
    options.setAspectRatioOptions(2,  // 2 is the index of the default selected ratio
	  AspectRatio("WOW", 1F, 2F),  
	  AspectRatio("MUCH", 3F, 4F),  
	  AspectRatio("RATIO", CropImageView.DEFAULT_ASPECT_RATIO, CropImageView.DEFAULT_ASPECT_RATIO),  
	  AspectRatio("SO", 16F, 9F),  
	  AspectRatio("ASPECT", 1F, 1F)
    )
    
    options.withAspectRatio(CropImageView.DEFAULT_ASPECT_RATIO, CropImageView.DEFAULT_ASPECT_RATIO) 
    options.useSourceImageAspectRatio()
