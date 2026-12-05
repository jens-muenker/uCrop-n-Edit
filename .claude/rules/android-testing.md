---
description: Android tests — AAA, fakes over mocks, Compose UI tests, 80 % coverage
paths:
  - "ucrop/src/test/**/*.kt"
  - "ucrop/src/androidTest/**/*.kt"
  - "sample/src/test/**/*.kt"
---

# Android Testing

## Gate

- **MUST** reach at least **80 % line coverage** in the `ucrop` module (JaCoCo verification fails the build). Exclusions only if documented in the JaCoCo configuration (previews, generated code).
- **MUST** add tests for every change to logic (matrix, geometry, filters, EXIF, bitmap I/O).

## Unit tests

- Arrange-Act-Assert.
- **SHOULD** prefer fakes over mocks; MockK only where a fake would be disproportionate.
- Logic classes as plain JVM tests (without Robolectric). Robolectric only for `Bitmap`, `Uri`, `ContentResolver`, resources and Compose UI.
- Compare floating point values with a tolerance (`assertEquals(expected, actual, delta)`).

## ViewModel and coroutine tests

- `MainDispatcherRule` (sets `Dispatchers.Main`) and `runTest` with `StandardTestDispatcher`.
- Check flows with Turbine. **MUST NOT** use `Thread.sleep`/`delay` for waiting.

## UI tests

- Compose: `createComposeRule()`, semantics, `onNodeWithTag`/`onNodeWithContentDescription`; they run as Robolectric tests in the unit test task.
- `androidTest` (emulator) does not run in CI; use it only for gesture behavior that Robolectric cannot reproduce.

## Naming and documentation

- `*Test.kt` in the mirrored package under `src/test/`. Test names describe behavior (backtick names).
- Test classes and helper classes have KDoc (purpose, class under test). Test methods need none if the name fully describes the behavior (exception to DOC-01).
