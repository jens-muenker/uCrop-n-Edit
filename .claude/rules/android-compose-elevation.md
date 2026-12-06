---
description: MD3 elevation instead of hard shadows in Compose (CMP-18.2.7)
paths:
  - "ucrop/src/**/compose/**/*.kt"
  - "ucrop/src/**/*Screen.kt"
  - "ucrop/src/**/*Content.kt"
---

# Compose Elevation (CMP-18.2.7)

Authoritative details: @.claude/skills/android-code-style/references/ui-jetpack-compose.md (CMP-18.2.5–18.2.8)

## MUST

- Depth via M3 `Surface`/`Card`: `tonalElevation` primary (theme elevation tokens)
- `shadowElevation` only secondary on light surfaces — never alone
- Screen chrome: top bar + `HorizontalDivider(outlineVariant)`; avoid chrome `shadowElevation`

## MUST NOT

- Hard offset shadows (`drawBehind` rectangles, fake drop-shadow `Box` padding tricks)
- `modifier.shadow()` for card chrome
- Magic `2.dp` elevation literals in feature composables (CMP-18.2.8)

## Exceptions

- Brand logos with intentional offset shadow
- Stacked card UIs that intentionally use flat elevation tokens
