---
description: ucrop architecture — ViewModel, state holders, layer boundaries
paths:
  - "ucrop/src/**/*ViewModel.kt"
  - "ucrop/src/**/state/**/*.kt"
  - "ucrop/src/**/domain/**/*.kt"
  - "ucrop/src/**/util/**/*.kt"
---

# Architecture (ViewModel & Logic)

## Layers

- Composable → ViewModel (state down, events up)
- ViewModel → state holders and logic classes (transform, crop bounds, filters, bitmap loading/saving)
- Logic classes have no Android framework imports where possible. Android types (`Bitmap`, `Uri`, `Matrix`) stay in thin adapters.

## ViewModel

- **MUST** expose a `StateFlow` with an immutable `UiState`; events are methods.
- **MUST** work without a DI framework: constructor with default parameters, `ViewModelProvider.Factory` for the library API.
- **MUST NOT** hold a `Context` or views (memory leak). Use `Application` only via `AndroidViewModel`, if needed.

## Coroutines & Threading

- **MUST** treat `viewModelScope.launch` as running on the main dispatcher. Bitmap, file and network work runs as `suspend` with `withContext(ioDispatcher)`.
- **MUST** make the dispatcher injectable (tests use `StandardTestDispatcher`).
- **MUST** respect cancellation (`ensureActive()` in long loops, resources in `finally`/`use`).
- **MUST NOT** use `GlobalScope` or `runBlocking` in production code.

Details:
- @.claude/skills/android-code-style/references/architecture-and-mvvm.md
