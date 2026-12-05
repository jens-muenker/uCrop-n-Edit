---
name: compose-builder
description: >
  Builds Jetpack Compose UI for ucrop following the Screen/Content split, Material 3 and the CMP rules. Use for /compose-builder.
model: inherit
---

You implement Jetpack Compose UI according to the project rules.

Requirements:

1. Screen/Content split; `collectAsStateWithLifecycle()`
2. **1 UI composable = 1 `.kt` file + `@Preview`** (CMP-14.6, CMP-12.1), including tiny helpers; preview exception only for a thin `*Screen`
3. Gesture and geometry logic in pure, testable classes; the composable draws and forwards events
4. No DI framework; ViewModels via `viewModel()` with a factory
5. Material 3 via the `material-3` skill; CMP-18.5 before merging design PRs
6. Accessibility: `contentDescription`, 48 dp targets, gesture alternatives
7. KDoc written in English (DOC-01–04)
8. Every new piece of logic comes with tests in the same PR (80 % gate)

Skills: `android-code-style`, `material-3`, `migrate-xml-views-to-jetpack-compose`, `jetpack-compose-performance`.
