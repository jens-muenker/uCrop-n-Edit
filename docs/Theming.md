# Theming and colors

The editing screen follows the **system theme** (light or dark) without any setup. Every color can be replaced through `UCrop.Options`; a color you set is used in both themes.

## How the colors are chosen

For every element the library picks a color in this order:

1. The color you set through `UCrop.Options`, if any.
2. Otherwise the default of the current theme (light or dark).
3. Text and icons on a surface (toolbar, control panel) that you did not color explicitly are derived from the surface: dark content on a light surface, light content on a dark surface. A custom surface color therefore never ends up with unreadable content.

## Defaults

| Element | Light | Dark |
|---------|-------|------|
| Toolbar background | white | `#1B1D24` |
| Toolbar title and icons | black | `#E6E8EE` |
| Image area background | black | black |
| Control panel (wheel, aspect ratios) | white | `#2A2E3A` |
| Wheel lines, round buttons, unselected aspect ratios | `#20242F` | `#E6E8EE` |
| Tab bar | `#20242F` | `#14161C` |
| Unselected tab icons | `#B3BECE` | `#9AA3B5` |
| Active elements (selected tab, wheel middle line, progress) | orange `#FF6300` | light orange `#FF8A3D` |

Crop frame, grid and dimmed area keep the same defaults in both themes because they sit on top of the photo.

## Layouts

| Available area | Controls |
|----------------|----------|
| Phone in portrait, small tablet | Toolbar at the top, control panel and tab bar at the bottom |
| At least 480 dp wide and less than 480 dp high, or at least 840 dp wide | Tabs in a rail at the start, toolbar and controls in a panel at the end |

The library chooses the layout by the size of its own area, so `UCropFragment` also adapts inside a part of the window. The colors apply to the same elements in both layouts: the tab bar color to the rail, the toolbar and control panel colors to the panel. In the side layout the status bar shows the background of the image area instead of the toolbar color. With `setHideBottomControls(true)` the toolbar always stays at the top.

## Setting colors

```kotlin
val options = UCrop.Options().apply {
    setToolbarColor(ContextCompat.getColor(context, R.color.brand_surface))
    setToolbarWidgetColor(ContextCompat.getColor(context, R.color.brand_on_surface))
    setActiveControlsWidgetColor(ContextCompat.getColor(context, R.color.brand_primary))
    setWrapperControlsColor(ContextCompat.getColor(context, R.color.brand_surface_variant))
    setRootViewBackgroundColor(Color.BLACK)
}

UCrop.of(source, destination)
    .withOptions(options)
    .start(context, launcher)
```

Pass resolved colors (`ContextCompat.getColor`), not resource ids. To make your own colors follow the theme, put them in resources that have a `values-night` variant; the activity is created with the current configuration, so the matching variant is picked up automatically.

| Option | Changes |
|--------|---------|
| `setToolbarColor(Int)` | toolbar background |
| `setToolbarWidgetColor(Int)` | toolbar title and icons |
| `setActiveControlsWidgetColor(Int)` | selected tab and indicator, wheel middle line, values, progress indicator |
| `setWrapperControlsColor(Int)` | background of the area above the tab bar or of the side panel |
| `setTabBarColor(Int)` | background of the tab bar or rail |
| `setTabIconColor(Int)` | icons of the unselected tabs; derived from the tab bar color if not set |
| `setRootViewBackgroundColor(Int)` | background behind the image |
| `setLogoColor(Int)` | placeholder logo while the image loads |
| `setDimmedLayerColor(Int)` | dimmed area around the crop frame |
| `setCropFrameColor(Int)` | crop frame |
| `setCropGridColor(Int)`, `setCropGridCornerColor(Int)` | grid lines, corners in freestyle mode |

`setStatusBarColor(Int)` is deprecated and has no effect on Android 15 and newer: the status bar is transparent and shows the toolbar color, or the image area background in the side layout. The status bar icons switch between light and dark depending on that color.

## Choosing good color pairs

- Keep at least 4.5:1 contrast between the active color and the panel color (3:1 for large text and icons). Check both themes.
- If you set a dark `setWrapperControlsColor`, the wheel lines and buttons turn light automatically. There is no separate option for them; adjust the surface instead.
- If you set `setTabBarColor` without `setTabIconColor`, the unselected icons switch to a muted dark or light tone that suits the bar. Set `setTabIconColor` to control them yourself.

## Other visual options

Title text, size and alignment (`setToolbarTitle`, `setToolbarTitleTextSize`, `setToolbarTitleTextGravity`), toolbar icons (`setToolbarCancelDrawable`, `setToolbarCropDrawable`) and the visibility of controls (`setHideBottomControls`, `setRotationEnabled`, ...) are listed in [UCrop-Options.md](../UCrop-Options.md).

## Visual style

The control panel uses Material 3 Expressive shapes and motion: a pill-shaped indicator behind the selected tab, spring animations for selection changes, large rounded corners on the panel and a tab bar that extends behind the navigation bar. Touch targets are at least 48 dp.
