---
name: android-code-style
description: >
  Android/Kotlin conventions for ucrop (MVVM, Compose CMP-00–20, tests, security). Hilt/Room/Retrofit parts do not apply here.
  Use when writing or reviewing Android code, ViewModels or Compose screens.
  For MD3 tokens/components also load material-3.
paths:
  - "ucrop/src/**/*.kt"
  - "ucrop/src/**/*.xml"
  - "**/build.gradle.kts"
---

# Android Code Style (ucrop)

Package `com.yalantis.ucrop`. Where it contradicts generic Android knowledge, **this skill** applies.
Passive rules: `.claude/rules/android-*.md`. Slash: `/android-code-style [review|compose|xml|architecture|data|test]`.

Levels: **MUST** blocks the merge, **SHOULD** justify deviations in the PR, **MUST NOT** forbidden.

## Where to look for which topic

Paths relative to `references/`; read only the matching file.

| Topic | File |
|-------|------|
| MVVM, layers, project structure, date/time (AND-DT) | `architecture-and-mvvm.md` |
| Naming, packages, comments | `code-style-and-naming.md` |
| KDoc (DOC-01–DOC-09) | [`code-documentation`](../code-documentation/SKILL.md) |
| Compose (CMP-00–20) | `ui-jetpack-compose.md` (only for Compose work) |
| MD3 tokens, components, audit | [`material-3`](../material-3/SKILL.md) |
| Use cases, Result | `domain-layer.md` |
| Tests (fakes, AAA, Hilt runner, PIT) | `testing.md` |
| Security, intents, ProGuard | `security.md` |
| Performance | `performance.md` |
| Edge-to-edge/insets (only for insets work) | `edge-to-edge.md` |
| XML → Compose (only for migration) | `migrate-xml-to-compose.md` |
| PR review | `code-review-checklists.md` (points to the topic files) |

## Layer rules

| From | May know | Not |
|------|----------|-----|
| View (Fragment/`@Composable`) | ViewModel | Repository, use case, DAO, Retrofit |
| ViewModel | use cases | repository directly |
| Use case | repository interfaces (domain) | implementations |
| Repository impl | data sources, mappers | passing DTOs upwards |

## Gotchas

| Gotcha | Rule |
|--------|------|
| Repository in Fragment/composable | XML-05, CMP-01.2 |
| `_binding` not cleared | `_binding = null` in `onDestroyView()` (XML-03) |
| Wrong lifecycle scope | `viewLifecycleOwner` + `repeatOnLifecycle(STARTED)` (XML-04) |
| `collectAsState()` | `collectAsStateWithLifecycle()` (CMP-00.4) |
| Side effects in the composable body | `LaunchedEffect`/`DisposableEffect` (CMP-04) |
| Large list in `Column` | `LazyColumn` with `key` (CMP-05) |
| Room with KAPT / without migration | KSP, schema export, explicit migrations |
| Hardcoded colors, custom buttons instead of M3 | `MaterialTheme.colorScheme`, M3 components (CMP-08, CMP-18) |
| Mocks instead of fakes | prefer fakes |
| HTTP, tokens in logs | HTTPS only, no secrets in logs |
| Missing KDoc | DOC-01–DOC-04, including tests |
| `androidx.compose.material` (M2), fixed button height, `width(360.dp)` roots | forbidden |

## Compose screen pattern (MUST)

```kotlin
@Composable
fun RecipeListScreen(viewModel: RecipeListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeListContent(state = uiState, onRecipeClick = viewModel::onRecipeClicked)
}

@Composable
fun RecipeListContent(state: RecipeListUiState, onRecipeClick: (Long) -> Unit) { … }
```

Compose PR: tick off CMP-15 + CMP-18.5, load [`material-3`](../material-3/SKILL.md).

## Review mode

Output: Critical / Suggestion / Nice to have with rule ID. Checklist: `references/code-review-checklists.md` (XML-14 and CMP-15 linked).
