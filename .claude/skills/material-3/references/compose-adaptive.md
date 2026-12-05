# Compose Adaptive UI (MD3-ADP)

Source: Google AST `adaptive` (Apache-2.0), complements `layout-and-responsive.md` and `navigation-patterns.md`.

## Prerequisites

- **Compose** for all affected screens (otherwise `migrate-xml-to-compose.md` first).
- **Navigation 3** for scene/multi-pane layouts.

## MUST

- Adaptive layouts via **window size classes** / Material3 adaptive scaffolds; fixed `width(600.dp)` breakpoints must not be the only strategy.
- Navigation adapts to the form factor: bottom bar (phone portrait) → navigation rail (tablet/unfolded foldable).
- Multi-pane only if the content justifies it (master-detail, no empty second column).

## Workflow (subset depending on the task)

1. **Verify the UI:** `@Preview` for phone, foldable, tablet, desktop (`FormFactorPreviews` pattern); screenshot tests where sensible.
2. **Adaptive navigation:** `NavigationSuiteScaffold` / adaptive nav bar↔rail; rail at the screen edge on large handhelds.
3. **Multi-pane:** `ListDetailPaneScaffold`, `SupportingPaneScaffold`; Nav 3 scenes for a back stack per pane.
4. **List columns:** Grid/FlexBox or `LazyVerticalGrid` instead of a narrow phone list on tablets.
5. **App bar on scroll:** `exitUntilCollapsed` / scroll behavior for more content space.

## Form factor previews

```kotlin
@Preview(name = "Phone", device = Devices.PHONE, showBackground = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet", device = Devices.TABLET, showBackground = true)
@Preview(name = "Desktop", device = Devices.DESKTOP, showBackground = true)
annotation class FormFactorPreviews
```

## MediaQuery / Grid / FlexBox

- **MediaQuery API** for pointers (mouse) and text input (keyboard); do not assume touch only.
- **Grid/FlexBox** for a responsive column count instead of a manual `when (windowSizeClass)`.
- **Nav 3 scenes** for pane-specific back stacks in master-detail.

## Relevance by form factor

| Form factor | Typical adaptation |
|------------|-------------------|
| Phone | bottom nav, single pane |
| Tablet / foldable | nav rail, list-detail for lists |
| Desktop (rare) | rail + wider content columns |

Wear/XR: see the `wear-compose-m3`, `xr-glimmer` skills of the `android` plugin.

## MUST NOT

- Scaling a phone layout 1:1 to watch/XR.
- Adaptive navigation without inset/safe area handling.
- Two parallel navigation systems (Nav 2 host + Nav 3 display) on the same screen.

## See also

- `references/layout-and-responsive.md`
- `references/navigation-patterns.md`
- AST mirror: `vendor/ast/jetpack-compose/adaptive/`

