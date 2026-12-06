# Compose Styles API (MD3-STY)

Source: Google AST `styles` (Apache-2.0), complements `theming-and-dynamic-color.md`.

## Status

**Experimental:** only for **custom components** and **custom themes**, not for standard Material Design components.

## Prerequisites

| Requirement | Value |
|-------------|------|
| `compileSdk` | ≥ 37 |
| Compose BOM | `2026.04.01+` or `foundation` ≥ `1.12.0-alpha01` |
| Opt-in | `-opt-in=androidx.compose.foundation.style.ExperimentalFoundationStyleApi` |

```kotlin
// build.gradle.kts (module)
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-opt-in=androidx.compose.foundation.style.ExperimentalFoundationStyleApi")
    }
}
```

## When to use

- Own design system with reusable **component styles** instead of duplicated `Modifier` chains.
- Migration of layout properties (padding, background, size) to unified `Style` definitions.
- State-based styles (`pressed`, `hovered`, `focused`) via `Modifier.styleable`.

## When **not** to use

- Standard M3 buttons, text fields, cards: use `MaterialTheme` + M3 composables there.
- Projects that have not completed the Compose migration.
- Projects still on Material 2 (`androidx.compose.material.MaterialTheme`): MD3 first.

## Core concepts

1. **`ComponentStyles` object:** central `Style` definitions per custom component.
2. **`Modifier.styleable`:** bind a style to a composable, animate states.
3. **Theme integration:** provide styles via `CompositionLocal` / custom theme.
4. **Styles vs. modifiers:** style for reusable token combinations; modifier for one-off layout adjustments.

## Migration workflow (short)

1. Analyze the theme structure (`Theme.kt`, `LocalColorScheme`, typography, shapes).
2. Create `ComponentStyles.kt` with one `Style` per custom component.
3. Move hardcoded `Modifier.padding/background/size` into styles step by step.
4. Put state transitions (pressed/hovered) into style definitions instead of inline `clickable` modifiers.

## Project note

The project uses **Material 3** (`MaterialTheme`). Use the Styles API only for **project-specific** custom components with their own design tokens, not as a replacement for M3 theming.

## MUST NOT

- Enabling the Styles API without opt-in and without compileSdk 37.
- Replacing M3 component styles where `MaterialTheme` is enough.
- Experimental APIs in merge-blocking MUST rules without justification in the PR.

## See also

- `references/theming-and-dynamic-color.md`
- `references/color-system.md`, `references/typography-and-shape.md`
- AST mirror: `vendor/ast/jetpack-compose/theming/styles/`
