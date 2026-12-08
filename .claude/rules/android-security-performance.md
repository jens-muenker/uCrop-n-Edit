---
description: Android security and performance — HTTPS, R8, bitmaps, recomposition
paths:
  - "ucrop/src/**/*.kt"
  - "ucrop/build.gradle.kts"
---

# Security & Performance (ucrop)

## Security

- **MUST** use HTTPS for remote images; reject redirects to HTTP.
- **MUST NOT** log URLs containing credentials or users' file paths.
- **MUST** validate `Uri` input (scheme, `content://` access only via `ContentResolver`), no path traversal when writing the result file.
- **MUST** maintain the consumer ProGuard rules (`proguard-consumer-rules.pro`); R8 must not remove the public API.
- No permissions in the manifest that the library does not need.

## Performance

- Decode bitmaps only at the size needed (`inSampleSize`, `maxBitmapSize`), release memory, catch `OutOfMemoryError` and report it as a failure.
- Heavy work (decoding, cropping, filtering) never on the main thread and never during composition.
- Compose: `remember`/`derivedStateOf` for expensive calculations, stable parameters, `Modifier.graphicsLayer` and `drawWithCache` for drawing; no state reads during composition that recompose on every gesture frame (use the lambda variants of `Modifier.offset`/`graphicsLayer`).
- Check with the `jetpack-compose-performance` skill; measure with `perfetto-trace` if you suspect jank.

Details:
- @.claude/skills/android-code-style/references/security.md
- @.claude/skills/android-code-style/references/performance.md
