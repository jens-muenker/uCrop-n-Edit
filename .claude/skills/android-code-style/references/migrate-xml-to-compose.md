# XML → Compose Migration (CMP-22)

Source: Google AST `migrate-xml-views-to-jetpack-compose` (Apache-2.0), adapted to MVVM + hybrid XML/Compose.

## When to use

Migrate individual XML layouts to Compose step by step; **UI only**, interop with existing fragments/ViewModels remains.

## MUST

- Migrate **incrementally**: one layout/candidate per PR, no big bang.
- ViewModel and domain/data **unchanged**; only the presentation layer changes.
- Visual parity before removing XML (screenshot baseline or existing screenshot test).
- After the migration: remove the XML layout and unused ViewBinding references.

## 10-step workflow

1. **Choose a candidate:** leaves first (list item, widget, simple detail row); no complex coordinator/custom view monsters first.
2. **Analyze the layout:** hierarchy, custom views, `include`/`merge`, data binding vs. manual binding.
3. **Plan:** order, interop points (`ComposeView` in a fragment vs. a full Compose screen), document risks.
4. **Baseline:** screenshot of the XML screen (Espresso/UI Automator or manual).
5. **Dependencies:** Compose BOM, compiler plugin, `compose-ui-tooling-preview` for previews if needed.
6. **Theming:** `MaterialTheme` / app theme at the Compose root; do not carry loose colors over from XML.
7. **Migrate the layout:** declarative Compose; `Modifier` instead of `layout_*`; state from the ViewModel via `collectAsStateWithLifecycle()`.
8. **Validate:** visually against the baseline; check the same scroll/inset/IME behavior.
9. **Replace usages:** `ComposeView.setContent { }` or a screen composable; the fragment keeps the `_binding = null` lifecycle.
10. **Remove XML:** layout XML, unused styles/drawables only if really obsolete.

## Hybrid (fragment + ComposeView)

```kotlin
// Fragment: ViewBinding only for the ComposeView container
binding.composeHost.setContent {
    AppTheme {
        MigratedScreen(
            uiState = viewModel.uiState.collectAsStateWithLifecycle().value,
            onAction = viewModel::onAction,
        )
    }
}
```

- **MUST NOT:** call a repository or use case in a composable.
- **SHOULD:** Screen/Content split as in `ui-jetpack-compose.md` (CMP-15).

## Candidate priority

| Priority | Candidate | Reason |
|-----------|----------|-------|
| High | list items, chips, small cards | little state, high reuse value |
| Medium | simple detail sections | ViewModel already exists |
| Low | complex custom views, WebView embeds | high interop effort |

## MUST NOT

- Maintaining XML and Compose permanently in parallel for the **same** UI.
- Migrating without theme integration (hardcoded `Color(0xFF…)`).
- `setContent` without lifecycle awareness in fragment hosts.

## Review checklist

- [ ] One candidate, one PR?
- [ ] ViewModel API unchanged?
- [ ] Compared with the baseline screenshot?
- [ ] XML and dead binding references removed?
- [ ] MVVM boundaries respected (no repository in composables)?

## See also

- `ui-jetpack-compose.md` (CMP-11.3 migration)
- `ui-xml-view-system.md` (XML-12 Interop)
- `material-3` skill (theming)
- AST mirror: `vendor/ast/jetpack-compose/migration/migrate-xml-views-to-jetpack-compose/`
