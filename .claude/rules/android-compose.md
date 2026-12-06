---
description: Jetpack Compose rules CMP-00–20, UDF, Screen/Content split (ucrop)
paths:
  - "ucrop/src/**/compose/**/*.kt"
  - "ucrop/src/**/ui/**/*.kt"
  - "ucrop/src/**/*Screen.kt"
  - "ucrop/src/**/*Content.kt"
  - "sample/src/**/*.kt"
---

# Android Compose

## Mandatory patterns

- **Screen/Content split:** `XxxScreen` (smart, `viewModel()`) + `XxxContent` (dumb, state + callbacks).
- **1 UI composable = 1 file + `@Preview`** (CMP-14.6, CMP-12.1), including internal helpers; file name = composable name. Preview exception only for a thin `*Screen`.
- **UDF:** state down, events up; immutable `UiState` in the ViewModel (`StateFlow`).
- `collectAsStateWithLifecycle()` instead of `collectAsState()`.
- Side effects only in `LaunchedEffect`, `DisposableEffect` etc. (CMP-04), never in the composable body.
- Long lists: `LazyColumn`/`LazyRow` with `key` (CMP-05, CMP-20.4.4).
- A `@Composable` that mixes gestures and drawing gets split: geometry/transform in a pure (testable) class, the composable only draws.
- No Hilt annotations (library without a DI framework).

## Material 3

- Own `UCropTheme`; host apps can override it via parameters (colors, typography).
- No `Color(0xFF…)` or fixed `fontSize` in feature composables (CMP-08, CMP-18).
- Official M3 components, no `Box`+`clickable` instead of `Button` (CMP-18.3.3).
- Accessibility: `contentDescription`, touch targets of at least 48 dp, `semantics` for gesture alternatives.
- Full MD3 tokens/audit: @.claude/skills/material-3/SKILL.md

## Before merging

Check CMP-15 and CMP-18.5 in @.claude/skills/android-code-style/references/ui-jetpack-compose.md.
