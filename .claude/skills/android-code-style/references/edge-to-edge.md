# Edge-to-Edge (CMP-21)

Source: Google AST `edge-to-edge` (Apache-2.0), adapted to MVVM + hybrid XML/Compose.

## MUST

- **targetSdk** ≥ 35 for full edge-to-edge behavior.
- Every `ComponentActivity` with Compose: `enableEdgeToEdge()` **before** `setContent { }`.
- Activities with a keyboard: `android:windowSoftInputMode="adjustResize"` in the manifest.
- Critical UI **MUST** respect system insets (status/nav/IME): no covered FABs or list ends.

## SHOULD (Compose)

1. **Preferred:** `Scaffold` + pass `PaddingValues` to the content:

```kotlin
Scaffold { innerPadding ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(innerPadding),
        contentPadding = innerPadding,
    ) { /* … */ }
}
```

2. **Alternative:** Material 3 components with built-in inset handling or `Modifier.safeDrawingPadding()`.
3. **Only one** inset strategy per screen: no double padding (scaffold + manual `systemBarsPadding` without `consumeWindowInsets`).

## IME (input fields)

- `TextField` / `OutlinedTextField`: on keyboard overlap use `Modifier.imePadding()` or scaffold insets.
- In hybrid screens (fragment hosts Compose): handle the IME at the **Compose root**, not only in the XML container.

## Hybrid XML + Compose

- XML activities/fragments: system bar handling via `WindowCompat.setDecorFitsSystemWindows(window, false)` only if activity-level edge-to-edge is active.
- Compose in a `ComposeView`: solve insets in the Compose tree; do not set fragment `padding` a second time.
- See also `material-3/references/layout-and-responsive.md` (`WindowInsets`, `imePadding`).

## MUST NOT

- Fixed `padding(top = 24.dp)` as a replacement for system insets.
- Enabling edge-to-edge without inset handling on scrollable content.

## Review checklist

- [ ] `enableEdgeToEdge()` in all relevant activities?
- [ ] Lists/FABs at the bottom edge not covered by the nav bar?
- [ ] IME does not cover an active input field?
- [ ] No double inset padding?

## See also

- `ui-jetpack-compose.md` (CMP layout)
- `material-3` skill (scaffold, M3 insets)
