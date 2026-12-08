---
description: Android core rules for the ucrop library — Compose, coroutines, MUST/SHOULD
paths:
  - "ucrop/**/*.{kt,kts}"
  - "sample/**/*.{kt,kts}"
  - "**/AndroidManifest.xml"
  - "**/build.gradle*"
---

# Android Core (ucrop)

**MUST** = merge blocker, **SHOULD** = justify deviations in the PR, **MUST NOT** = forbidden. The package structure must match the `package` declaration (`com.yalantis.ucrop`).

## Stack (MUST)

- UI: **Jetpack Compose + Material 3**. New XML layouts and view classes are forbidden.
- Concurrency: **Kotlin Coroutines/Flow**. No `AsyncTask`, no custom threads.
- Networking: **OkHttp** only for loading remote images.
- DI: **no DI framework**. The library forces neither Hilt nor Koin on its users. Dependencies are passed via constructor (dispatcher, client) with sensible defaults.
- Architecture: **UDF** with a ViewModel and pure state holders. Logic (matrix, geometry, filters) lives in classes without Android imports so that it runs as plain JVM tests.
- Java 21 (toolchain), `minSdk 23`.

## Public API (MUST)

- `explicitApi()` is enabled. Everything that is not part of the API is `internal`.
- Changes to `public` declarations need a CHANGELOG entry and, if incompatible, a `!` in the commit.
- No Compose compiler or Kotlin types in the API that force users onto a specific version without this being documented.

## Top gotchas

- No file access, `Bitmap` decoding or networking in a `@Composable` or on the main thread (`Dispatchers.IO` via an injectable dispatcher)
- `collectAsStateWithLifecycle()` instead of `collectAsState()`
- Release large `Bitmap`s (`recycle`) and never keep them in UI state, only an `ImageBitmap`/reference to a cache
- Tests: fakes over mocks; Arrange-Act-Assert; **80 % line coverage** in the `ucrop` module
- Compose PR: CMP-15 + CMP-18.5 + one file/preview per composable (CMP-14.6, CMP-12.1) before merging
- HTTPS only; no tokens/URLs with credentials in logs
- KDoc (written in English, explaining WHY) on every class/function/property, public **and** private (DOC-01–DOC-04). Tests: KDoc on the test class; test methods document themselves through descriptive backtick names

## Deep reference

- Skills: @.claude/skills/android-code-style/SKILL.md, @.claude/skills/code-documentation/SKILL.md, @.claude/skills/material-3/SKILL.md
- Note: the references of the `android-code-style` skill mention Hilt, Room and Retrofit. They do **not** apply to this project; this rule does.
