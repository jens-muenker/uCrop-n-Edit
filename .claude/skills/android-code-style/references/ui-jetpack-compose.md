# Jetpack Compose


**Scope:** all UI built with **`@Composable`**, **`setContent { }`**, **Material 3** and the Compose runtime (including Compose in a `ComposeView`).

**Not here:** XML layouts, ViewBinding, RecyclerView adapters → [`ui-xml-view-system.md`](ui-xml-view-system.md).

**Common rules** (MVVM, Clean Architecture) apply unchanged. This file defines **only Compose-specific** obligations.

**Design system (binding):** all Compose UI changes **MUST** comply with [Material Design 3 Expressive](https://m3.material.io/) and be checked against the project reference [material-3 SKILL.md](../../material-3/SKILL.md) before merging (section [CMP-18](#cmp-18-material-design-3-expressive--design-compliance)). Use **Jetpack Compose Material3** with design tokens and official M3 components; no ad-hoc layouts or Material 2 patterns for new UI.

**Less duplicated code:** structurally repeated UI (app bar, list rows, info scaffold etc.) **SHOULD** be centralized according to [CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates), without mixing in screen content or business logic.

**Layout basis:** `Column`/`Row`/`Box`, `Modifier`, alignment and constraints **SHOULD** follow the official layout basics ([CMP-20](#cmp-20-layout-basics-compose), [Android Developers – layout basics](https://developer.android.com/develop/ui/compose/layouts/basics)).

### Obligation levels

Same as in the XML reference: **MUST** / **SHOULD** / **MUST NOT**.

---

### CMP-00: Gradle, compiler and dependencies

| ID | Rule |
|----|---------|
| CMP-00.1 | **MUST** align Compose versions via the **Compose BOM** (`platform("androidx.compose:compose-bom:…")`), do not mix individual library versions. |
| CMP-00.2 | **MUST** enable the Kotlin **Compose compiler plugin** (`org.jetbrains.kotlin.plugin.compose`), compatible with the Kotlin version (check the compatibility map). |
| CMP-00.3 | **MUST** set `buildFeatures { compose = true }` in the module containing composables. |
| CMP-00.4 | **MUST** use `androidx.lifecycle:lifecycle-runtime-compose` for ViewModel integration and prefer **`collectAsStateWithLifecycle()`**. |
| CMP-00.5 | **MUST** use Material 3 (`androidx.compose.material3:material3`) as UI library; **MUST NOT** start new UI with the outdated `androidx.compose.material` (M2). |
| CMP-00.6 | **SHOULD** load images with **Coil** (`io.coil-kt:coil-compose`), consistent with the XML reference. |

```kotlin
// build.gradle.kts (app module, excerpt; align versions with the BOM)
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.dagger.hilt.android")
}

android {
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

---

### CMP-01: Architecture and layers (Compose UI only)

| ID | Rule |
|----|---------|
| CMP-01.1 | **MUST** follow [unidirectional data flow](https://developer.android.com/develop/ui/compose/architecture): state **down**, events **up**. |
| CMP-01.2 | **MUST NOT** call repositories, DAOs, Retrofit or use cases in `@Composable` functions. |
| CMP-01.3 | **MUST** hold screen-level state in the **ViewModel** (`StateFlow` + immutable `UiState`). |
| CMP-01.4 | **MUST** use `@HiltViewModel` + `hiltViewModel()` for Compose screens in Hilt activities/fragments (ucrop has no DI framework: use `viewModel()` with a factory). |
| CMP-01.5 | **SHOULD** use a package structure such as `…/ui/compose/<feature>/`, consistent within the feature; **shared** composables under `…/compose/common/` (see [CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates)). |
| CMP-01.6 | **MUST** separate "dumb" UI composables (`XxxContent`) from "smart" screen composables (`XxxScreen` with ViewModel). |
| CMP-01.7 | **SHOULD**, when two or more screens share a UI structure, first check whether an existing shared composable from [CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates) fits before duplicating feature code. |

```kotlin
// ✅ Mandatory split: screen vs. content
@Composable
fun RecipeListScreen(
    viewModel: RecipeListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  RecipeListContent(
        state = uiState,
        onRecipeClick = viewModel::onRecipeClicked,
        onRefresh = viewModel::refresh,
    )
}

@Composable
fun RecipeListContent(
    state: RecipeListUiState,
    onRecipeClick: (Long) -> Unit,
    onRefresh: () -> Unit,
) {
    when {
        state.isLoading -> CircularProgressIndicator()
        state.errorMessage != null -> ErrorMessage(state.errorMessage)
        else -> LazyColumn {
            items(state.items, key = { it.id }) { item ->
                RecipeRow(item = item, onClick = { onRecipeClick(item.id) })
            }
        }
    }
}
```

---

### CMP-02: State – what belongs where

| ID | Rule |
|----|---------|
| CMP-02.1 | **MUST** implement every input field with a **bound** `value` + `onValueChange` (or equivalent). |
| CMP-02.2 | **MUST** keep UI state that affects **business logic** in the ViewModel, not in `remember` on the screen. |
| CMP-02.3 | **MAY** use `remember`/`mutableStateOf` only for **purely local UI state** (dropdown open, scroll tab, animation phase). |
| CMP-02.4 | **MUST** use `rememberSaveable` for state that should survive **rotation** (search field text, active tab). |
| CMP-02.5 | **MUST NOT** use `ArrayList`, `mutableListOf()` or `var` properties in data classes as Compose state without the snapshot API. |
| CMP-02.6 | **SHOULD** hoist state: the composable receives `value` + `onValueChange`, the parent owns the state. |
| CMP-02.7 | **MUST** import `getValue`/`setValue` from `androidx.compose.runtime` when using `by remember { mutableStateOf() }`. |

| State | Storage |
|---------|-------------|
| Recipe list, loading/error status | ViewModel `StateFlow` |
| "Search" text field (survives rotation) | `rememberSaveable` or ViewModel |
| Whether a bottom sheet is expanded | `remember` |
| Form after successful save | ViewModel (navigation event) |

```kotlin
// ❌ Forbidden: input without state
OutlinedTextField(value = "", onValueChange = {})

// ✅ Mandatory
var query by rememberSaveable { mutableStateOf("") }
OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search") })
```

---

### CMP-03: Events and one-off effects

| ID | Rule |
|----|---------|
| CMP-03.1 | **MUST** model navigation, snackbar, toast as **one-off events** from the ViewModel (`SharedFlow`, `Channel`). |
| CMP-03.2 | **MUST** consume one-off events in `LaunchedEffect(Unit)` or `LaunchedEffect(viewModel)` with **one** collector, not in every child composable. |
| CMP-03.3 | **SHOULD** deduplicate events after consumption (`Channel`, `consumeAsState` with a flag, or `SharedFlow` with `replay=0`). |
| CMP-03.4 | **MUST NOT** pass a `NavController` deep into leaf composables without explicit callbacks. |

```kotlin
// ViewModel
private val _events = Channel<ProfileUiEvent>(Channel.BUFFERED)
val events = _events.receiveAsFlow()

fun onSaveSuccess() {
    viewModelScope.launch { _events.send(ProfileUiEvent.NavigateBack) }
}

// Screen
LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
        when (event) {
            ProfileUiEvent.NavigateBack -> onNavigateBack()
        }
    }
}
```

---

### CMP-04: Side effects – mandatory APIs

**MUST NOT** in the body of a `@Composable` function (without an effect API): network, DB, `startActivity`, registering listeners, `while(true)`, heavy computation.

| API | When **MUST** / **SHOULD** | When **MUST NOT** |
|-----|--------------------------|---------------------|
| `LaunchedEffect(key)` | suspend jobs bound to `key` (loading, animation) | does not replace the ViewModel for business state |
| `rememberCoroutineScope()` | `onClick` → short coroutine (snackbar) | long-running work without cancellation |
| `rememberUpdatedState` | keep a callback current in a long effect | — |
| `DisposableEffect` | listener/observer with `onDispose` | without `onDispose` |
| `SideEffect` | non-Compose API after successful recomposition | loading data |
| `produceState` | external source → `State<T>` | when ViewModel/Flow is enough |
| `derivedStateOf` | state derived from frequently changing raw state | simple calculation once per recomposition |

```kotlin
// ✅ Scroll threshold without a flood of recompositions
val listState = rememberLazyListState()
val showFab by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 2 }
}
```

---

### CMP-05: Lifecycle, identity, lists

| ID | Rule |
|----|---------|
| CMP-05.1 | **MUST** specify a stable **`key`** for `items` in `LazyColumn`/`LazyRow` (`key = { it.id }`). |
| CMP-05.2 | **MUST** wrap each item in **`key(item.id) { ItemRow() }`** for `for (item in list) { ItemRow() }`. |
| CMP-05.3 | **MUST NOT** use `items(list)` without `key` for lists with insert/reorder at the start. |
| CMP-05.4 | **SHOULD** use `LazyColumn` instead of `Column` + `verticalScroll` for large lists. |
| CMP-05.5 | **SHOULD** keep list items lean (no heavy `remember` blocks per item without `key`). |

---

### CMP-06: Recomposition and performance

| ID | Rule |
|----|---------|
| CMP-06.1 | **MUST** cache expensive calculations with `remember(keys) { … }`. |
| CMP-06.2 | **MUST** read frequently changing layout values via **lambda modifiers** (`Modifier.offset { … }`) where recommended. |
| CMP-06.3 | **MUST NOT** **write** to state after reading it in the same composable (read-then-write). |
| CMP-06.4 | **MUST** measure performance problems in a **release build with R8**, not only debug. |
| CMP-06.5 | **SHOULD** provide an app-specific **baseline profile** for critical Compose paths (startup, scroll), see [baseline profiles](https://developer.android.com/develop/ui/compose/performance/baseline-profiles). |
| CMP-06.6 | **SHOULD** check Layout Inspector / recomposition counts in Android Studio when there is jank. |

**Three phases** (reviewers must understand them): composition → layout → draw. Goal: skip unnecessary phases, see [phases](https://developer.android.com/develop/ui/compose/phases).

---

### CMP-07: Stability (compiler)

| ID | Rule |
|----|---------|
| CMP-07.1 | **MUST** pass UI models to composables as **immutable** `data class`es with `val`. |
| CMP-07.2 | **MUST NOT** use `var` in UI models for Compose parameters. |
| CMP-07.3 | **SHOULD** use `List<T>` with a stable, immutable `T`, or `@Immutable` / kotlinx immutable collections for list parameters. |
| CMP-07.4 | **SHOULD** generate Compose compiler **stability reports** and fix findings when there are skipping problems. |
| CMP-07.5 | **MUST** treat types from modules **without** the Compose compiler as unstable; define UI DTOs in the Compose module. |

---

### CMP-08: Material 3 and theme

Basics for theme and Material 3. **Expressive design compliance** (tokens, components, layout, review duty) → section [CMP-18](#cmp-18-material-design-3-expressive--design-compliance).

| ID | Rule |
|----|---------|
| CMP-08.1 | **MUST** wrap the root composable in the **app theme** (`MaterialTheme { }` with project `ColorScheme`/`Typography`/`Shapes`). |
| CMP-08.2 | **MUST** take colors/typography from `MaterialTheme.colorScheme.*` / `MaterialTheme.typography.*`; **MUST NOT** hardcode `Color(0xFF…)` in feature composables (except in the theme definition). |
| CMP-08.3 | **MUST** mark experimental M3 APIs with `@OptIn(ExperimentalMaterial3Api::class)` and justify briefly in the PR. |
| CMP-08.4 | **SHOULD** use [Material Theme Builder](https://m3.material.io/theme-builder) for consistent color roles. |
| CMP-08.5 | **MUST** use `TopAppBar`, `Scaffold`, `FloatingActionButton` and other fitting **Material 3** components instead of rebuilding them. |
| CMP-08.6 | **MUST NOT** set a **fixed height** on M3 buttons (`Button`, `FilledTonalButton`, …) (e.g. `.height(46.dp)`) when the label can be **multi-line**; the content gets cut off otherwise. |
| CMP-08.7 | **SHOULD** let the content determine the button height; optionally only `heightIn(min = …)` for a minimum size. |
| CMP-08.8 | **SHOULD** stack several buttons with longer, localized labels (`Column` + `fillMaxWidth()`) instead of placing them in narrow `Row` columns (`weight(1f)`). |
| CMP-08.9 | **MUST** configure the app theme with **`MotionScheme.expressive()`** (Material 3 Expressive); **MUST NOT** fall back to standard/legacy motion without justification. |
| CMP-08.10 | **MUST** use expressive APIs (`ExperimentalMaterial3ExpressiveApi`) with `@OptIn` and a short justification in the PR. |
| CMP-08.11 | **MUST** define color, typography and shape tokens centrally in `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`); feature composables read them only via `MaterialTheme.*`. |
| CMP-08.12 | **SHOULD** offer dynamic color on Android 12+ (`dynamicLightColorScheme` / `dynamicDarkColorScheme`) if the feature design calls for it. |

```kotlin
// ❌ Text gets cut off: fixed height + narrow column + wrapping
Row {
    FilledTonalButton(
        modifier = Modifier.weight(1f).height(46.dp),
    ) {
        Text("Hide for 1 month", maxLines = 2)
    }
    Button(modifier = Modifier.weight(1f).height(46.dp)) { … }
}

// ✅ Full width, height grows with the text
Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FilledTonalButton(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.about_me_hide_message_button),
            maxLines = 2,
            textAlign = TextAlign.Center,
        )
    }
    Button(modifier = Modifier.fillMaxWidth()) { … }
}
```

```kotlin
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
```

---

### CMP-20: Layout basics (Compose)

**Scope:** all Compose layouts. Based on the official [layout basics](https://developer.android.com/develop/ui/compose/layouts/basics), complemented by [modifiers](https://developer.android.com/develop/ui/compose/modifiers), [phases](https://developer.android.com/develop/ui/compose/phases) and the codelab [Basic layouts in Compose](https://developer.android.com/codelabs/jetpack-compose-layouts). Where it conflicts with [CMP-18](#cmp-18-material-design-3-expressive--design-compliance) or [CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates), **this section** applies.

**Core idea:** composables **describe** how the UI should look; Compose **measures and places** children based on the parent's **constraints** (composition → layout → draw, see [CMP-06](#cmp-06-recomposition-and-performance)).

#### CMP-20.1: Standard layout components

| Layout | Direction / behavior | Typical use |
|--------|----------------------|--------------------------------|
| **`Column`** | children **vertical** | info screens, forms, `Scaffold` content |
| **`Row`** | children **horizontal** | toolbars, icon+text rows, button rows (short labels) |
| **`Box`** | children **stacked** | overlays (e.g. loading overlay), badges on images |

| ID | Rule |
|----|---------|
| CMP-20.1.1 | **MUST** use **`Column`** or **`Row`** for linear arrangement; **MUST NOT** use nested `Box`es as a replacement. |
| CMP-20.1.2 | **SHOULD** use **`Box`** only for overlaying or explicit `contentAlignment` positioning, not for simple vertical lists. |
| CMP-20.1.3 | **SHOULD** use **`Spacer(Modifier.size(…))`** or `Arrangement.spacedBy` for spacing, on the 8 dp grid ([CMP-18.2.4](#cmp-182-design-tokens-color-typography-shape-spacing)). |

#### CMP-20.2: `Alignment` and `Arrangement`

According to the [layout basics](https://developer.android.com/develop/ui/compose/layouts/basics):

| Container | Horizontal axis | Vertical axis |
|-----------|-------------------|-----------------|
| **`Row`** | `horizontalArrangement` | `verticalAlignment` |
| **`Column`** | `horizontalAlignment` | `verticalArrangement` |
| **`Box`** | combined via `contentAlignment` | combined via `contentAlignment` |

| ID | Rule |
|----|---------|
| CMP-20.2.1 | **SHOULD** use `Arrangement.spacedBy(8.dp / 16.dp / 24.dp)` in `Column`/`Row` for even spacing instead of many single `Spacer`s where it fits. |
| CMP-20.2.2 | **SHOULD** center info content via `horizontalAlignment = Alignment.CenterHorizontally` on the scrolling `Column` + `fillMaxWidth()` on the child. |
| CMP-20.2.3 | **MUST NOT** use `SpaceBetween`/`SpaceAround` without a UX reason; it can create unexpected gaps on small screens. |

```kotlin
// ✅ Info screen pattern (simplified)
Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    /* screen-specific content */
}
```

#### CMP-20.3: Modifier chain

[Modifiers](https://developer.android.com/develop/ui/compose/modifiers) decorate composables (padding, size, click). **Order matters**: each function changes the `Modifier` delivered by its predecessor.

| ID | Rule |
|----|---------|
| CMP-20.3.1 | **MUST** offer `modifier: Modifier = Modifier` on every reusable composable and apply it to the **outermost layout node** ([CMP-14.4](#cmp-14-naming-and-structure), [CMP-19.6.3](#cmp-196-compose-design-patterns-reuse-without-over-engineering)). |
| CMP-20.3.2 | **SHOULD** chain typical modifiers in this **logical** order: **behavior** (`clickable`) → **layout** (`padding`, `size`/`fillMaxWidth`) → **appearance** (`clip`, `background`); do not mix arbitrarily. |
| CMP-20.3.3 | **SHOULD** use `padding` for outer spacing; `size` / `widthIn` / `heightIn` for explicit dimensions; `fillMaxWidth()` when a child should use the **full parent width**. |
| CMP-20.3.4 | **SHOULD** use `heightIn(min = …)` instead of a fixed `height` when content may grow (e.g. multi-line buttons, system font size), see [CMP-08.6](#cmp-08-material-3-and-theme). |
| CMP-20.3.5 | **MAY** use `Modifier.weight(…)` **only** inside `RowScope`/`ColumnScope`, typically for adjacent areas with flexible width/height. |
| CMP-20.3.6 | **MUST NOT** pass the same `Modifier` instance to several sibling nodes ([CMP-19.6.3](#cmp-196-compose-design-patterns-reuse-without-over-engineering)). |

```kotlin
// ✅ Interactive card row (following the Android documentation)
Column(
    modifier =
        modifier
            .clickable(onClick = onClick)
            .padding(16.dp)
            .fillMaxWidth(),
) {
  Row(verticalAlignment = Alignment.CenterVertically) { /* … */ }
}
```

#### CMP-20.4: Constraints, flexible size and scrolling

| ID | Rule |
|----|---------|
| CMP-20.4.1 | **MUST** design layouts that respect the **parent constraints** (min/max width and height); no fixed pixel widths for whole screens ([CMP-18.4.5](#cmp-184-layout-navigation-and-motion)). |
| CMP-20.4.2 | **SHOULD** limit content on tablets/foldables with `widthIn(max = 840.dp)` + `fillMaxWidth()` ([CMP-18.4.6](#cmp-184-layout-navigation-and-motion)). |
| CMP-20.4.3 | **SHOULD** use `Column` + `verticalScroll(rememberScrollState())` for short, bounded content (info screens). |
| CMP-20.4.4 | **MUST** use `LazyColumn`/`LazyRow` with `key` for long or dynamic lists; **MUST NOT** put hundreds of children into a scrollable `Column` ([CMP-05.4](#cmp-05-lifecycle-identity-lists)). |
| CMP-20.4.5 | **SHOULD** use `BoxWithConstraints` only when the layout **explicitly** depends on available width/height; otherwise prefer `fillMaxWidth`/`weight`. |

#### CMP-20.5: Material layouts and patterns

| ID | Rule |
|----|---------|
| CMP-20.5.1 | **MUST** frame screens with **`Scaffold`** (slots `topBar`, `content`, optionally `bottomBar`/`floatingActionButton`), not a custom full-screen `Column` ([CMP-18.4.1](#cmp-184-layout-navigation-and-motion), [CMP-08.5](#cmp-08-material-3-and-theme)). |
| CMP-20.5.2 | **SHOULD** build recurring info screens with a shared **info scaffold** ([CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates)) instead of assembling scaffold+scroll+padding again. |
| CMP-20.5.3 | **SHOULD** use **`LazyRow`** for horizontal lists (chips, filters); **`LazyColumn`** for vertical main lists. |
| CMP-20.5.4 | **SHOULD** offer flexible, reusable areas as **slots** (`content: @Composable ColumnScope.() -> Unit`), see [CMP-19.6.2](#cmp-196-compose-design-patterns-reuse-without-over-engineering). |

#### CMP-20.6: Frequent layout anti-patterns

| Anti-pattern | Instead |
|--------------|-------------|
| `Column` + `verticalScroll` for large/dynamic lists | `LazyColumn` + `key` ([CMP-05](#cmp-05-lifecycle-identity-lists)) |
| Fixed `width(360.dp)` at the screen root | `fillMaxWidth()` + `widthIn(max = …)` ([CMP-18.4.6](#cmp-184-layout-navigation-and-motion)) |
| `weight(1f)` in a narrow `Row` with long button labels | `Column` + `fillMaxWidth()` ([CMP-08.8](#cmp-08-material-3-and-theme)) |
| Modifier only on the inner `Text`, not on the container | root `Modifier` ([CMP-20.3.1](#cmp-203-modifier-chain)) |
| Deep `Box` nesting without overlay semantics | `Column`/`Row` ([CMP-20.1.1](#cmp-201-standard-layout-components)) |

#### CMP-20.7: Short layout checklist

- [ ] Right primitive: `Column` / `Row` / `Box` / `Lazy*`
- [ ] `Alignment` + `Arrangement` set deliberately
- [ ] One outer `modifier`; sensible chain (clickable → padding → size/fill)
- [ ] 8 dp spacing; no arbitrary `13.dp`
- [ ] Scrolling: `verticalScroll` only for short content; lists lazy
- [ ] Tablet: `widthIn(max = 840.dp)` where sensible
- [ ] `Scaffold` / shared info scaffold for screens

---

### CMP-09: CompositionLocal

| ID | Rule |
|----|---------|
| CMP-09.1 | **MAY** use `CompositionLocal` only for **cross-cutting** values (theme extension, feature flags, rarely `Context`). |
| CMP-09.2 | **MUST NOT** hide screen ViewModels or repositories behind a `CompositionLocal`. |
| CMP-09.3 | **MUST** name own locals `LocalXxx` and provide a **sensible default** in `compositionLocalOf`. |
| CMP-09.4 | **SHOULD** use `staticCompositionLocalOf` when the value never changes. |

---

### CMP-10: Navigation (Compose)

| ID | Rule |
|----|---------|
| CMP-10.1 | **MUST** use **Navigation Compose** (`androidx.navigation:navigation-compose`) or a deliberately chosen **Navigation 3** for new Compose-only features, not a mix without a concept. |
| CMP-10.2 | **MUST** keep routes/arguments typed (sealed routes, Serializable/NavType). |
| CMP-10.3 | **SHOULD** evaluate [Navigation 3](https://developer.android.com/guide/navigation/navigation-3) for large tablets/foldables (back stack list, `NavDisplay`). |
| CMP-10.4 | **MUST NOT** keep parallel back stack logic manually and via NavController without documentation. |

---

### CMP-11: View ↔ Compose interoperability

| ID | Rule |
|----|---------|
| CMP-11.1 | **MUST** embed legacy views in Compose via **`AndroidView { factory }`**; Compose in XML via **`ComposeView`**. |
| CMP-11.2 | **MUST** handle `AndroidView` updates in the `update` block with a stable `factory`; **MUST NOT** create a new view instance on every recomposition without reason. |
| CMP-11.3 | **SHOULD** migrate incrementally: leaves first (list item, widget), shared ViewModel, see [migration](https://developer.android.com/develop/ui/compose/migrate/migrate-xml-views-to-jetpack-compose). |

---

### CMP-12: `@Preview` and development

| ID | Rule |
|----|---------|
| CMP-12.1 | **MUST** provide at least one **`@Preview`** with representative state (light + dark recommended) for every UI `@Composable` file (feature and `compose/common/`, see [CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates) and [CMP-14.6](#cmp-14-naming-and-structure)). **Exception:** thin `*Screen` (only ViewModel wiring → content). |
| CMP-12.2 | **MUST** wrap previews in the app theme. |
| CMP-12.3 | **SHOULD** have light and dark previews (`@Preview(uiMode = …)`). |
| CMP-12.4 | **MUST NOT** use a ViewModel in a preview without a fake/parameter overload (`XxxContent(state = …)`). |

```kotlin
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RecipeRowPreview() {
    AppTheme {
        RecipeRow(
            item = RecipeListItem(id = 1, title = "Pasta"),
            onClick = {},
        )
    }
}
```

---

### CMP-13: UI tests (Compose)

| ID | Rule |
|----|---------|
| CMP-13.1 | **SHOULD** write UI tests with `createComposeRule()` / `createAndroidComposeRule()` for critical Compose screens. |
| CMP-13.2 | **MUST** set `Modifier.testTag("…")` for stable selectors. |
| CMP-13.3 | **MUST** use `onNodeWithTag` / semantics; **MUST NOT** test implementation details of internal layouts. |
| CMP-13.4 | **SHOULD** test state via public `Content` composables with test state, not a Hilt ViewModel in unit UI tests. |

---

### CMP-14: Naming and structure

| ID | Rule |
|----|---------|
| CMP-14.1 | **MUST** name `@Composable` functions in **PascalCase** without a `compose` prefix (`RecipeListScreen`, not `composeRecipeList`). |
| CMP-14.2 | **MUST** use the suffixes `Screen`, `Content`, `Row`/`Item` consistently. |
| CMP-14.3 | **MUST NOT** write `@Composable` functions with a return value other than `Unit` (except documented wrappers such as `rememberX`). |
| CMP-14.4 | **SHOULD** place the modifier as the first optional parameter after required ones: `fun Row(item: Item, modifier: Modifier = Modifier)`. |
| CMP-14.5 | **SHOULD** give app-wide Compose building blocks a common prefix (`AppInfoScaffold`, `AppNavigationListItem`) and put them in `compose/common/`; feature-specific ones have no prefix (`AboutMeContent`). |
| CMP-14.6 | **MUST** have exactly **one** UI `@Composable` per `.kt` file; file name = composable name. This includes feature-internal helpers (`CategoryPill`, `DayChip`, …); **MUST NOT** bundle several UI composables in one file. Preview functions in the same file do not count as a second UI composable. A thin `*Screen` still contains exactly one composable (no preview required, see [CMP-12.1](#cmp-12-preview-and-development)). |

---

### CMP-15: Code review checklist (Compose)

- [ ] BOM + Compose compiler plugin correct
- [ ] UDF: state down, events up; ViewModel for screen state
- [ ] `collectAsStateWithLifecycle()` for flows
- [ ] No repository/use case in `@Composable`
- [ ] Inputs with bound state; `rememberSaveable` where needed
- [ ] Side effects only via effect APIs
- [ ] `Lazy*` with `key`; `key { }` in loops
- [ ] Layout basics: `Column`/`Row`/`Box`, modifiers, scroll vs. lazy ([CMP-20](#cmp-20-layout-basics-compose))
- [ ] Immutable UI models; stability considered
- [ ] `MaterialTheme`/app theme; no scattered hardcoded colors
- [ ] **`MotionScheme.expressive()`** in the app theme (CMP-08.9)
- [ ] **Material 3 Expressive:** [CMP-18.5](#cmp-185-expressive-design-checklist) fully ticked off
- [ ] **MD3 reference** [material-3 SKILL.md](../../material-3/SKILL.md) checked for affected components/layouts
- [ ] Buttons: no fixed height for multi-line labels; several long CTAs stacked (CMP-08.6–08.8)
- [ ] Official M3 components, no imitations (CMP-18.3)
- [ ] 8 dp spacing; semantic color/typography/shape tokens (CMP-18.2)
- [ ] No ViewModel in a CompositionLocal
- [ ] **1 UI composable = 1 file** (CMP-14.6); file name = composable name
- [ ] Previews for every UI composable file except a thin `*Screen` (light + dark) (CMP-12.1)
- [ ] Performance: `remember`, release/baseline profile if needed
- [ ] **Structural UI duplicates:** on the second identical pattern, extraction per [CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates) checked (or justified in the PR)

---

### CMP-16: Anti-patterns (Compose)

| Anti-pattern | Instead |
|--------------|-------------|
| `runBlocking` / DB in a composable | ViewModel + `StateFlow` |
| `LaunchedEffect(true)` endless loop without cancellation | keys, `isActive`, clear exit condition |
| Global singleton state for UI | ViewModel / `rememberSaveable` |
| Huge domain object as parameter | UI model with few fields |
| `notifyDataSetChanged` equivalent: state without observable | `mutableStateOf` / Flow |
| Material 2 for new screens | Material 3 Expressive (`material3` + `MotionScheme.expressive()`) |
| Fixed button height + multi-line text | `fillMaxWidth()`, height from content; `Column` instead of `Row` if needed (CMP-08.6–08.8) |
| Custom UI components instead of M3 | official Material 3 Compose components (CMP-18.3) |
| Hardcoded colors/typography/shapes | `MaterialTheme.*` tokens (CMP-18.2) |
| Compose PR without MD3 check | CMP-15 + [CMP-18.5](#cmp-185-expressive-design-checklist) before merging |
| The same TopAppBar/ListItem/Scaffold copied into every feature | shared composable in `compose/common/` ([CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates)) |
| "God composable" with ViewModel, navigation and layout | separate Screen/Content; shared UI only structurally ([CMP-01.6](#cmp-01-architecture-and-layers-compose-ui-only), [CMP-19](#cmp-19-reusable-compose-ui--structural-duplicates)) |
| Several UI `@Composable`s in one `.kt` file | one file per UI composable + preview ([CMP-14.6](#cmp-14-naming-and-structure), [CMP-12.1](#cmp-12-preview-and-development)) |
| Premature abstraction (one screen, many special parameters) | extract only from the **second** concrete duplicate ([CMP-19.2](#cmp-192-when-to-extract-and-when-not)) |
| `showIcon` / `isCompact` / many booleans in common UI | slots or separate composables ([CMP-19.6.2](#cmp-196-compose-design-patterns-reuse-without-over-engineering)) |
| One `Modifier` for several children | root `Modifier` only ([CMP-19.6.3](#cmp-196-compose-design-patterns-reuse-without-over-engineering)) |
| Style parameters through 5 levels | `MaterialTheme` / app theme ([CMP-19.6.5](#cmp-196-compose-design-patterns-reuse-without-over-engineering)) |

---

### CMP-19: Reusable Compose UI – structural duplicates

**Scope:** Jetpack Compose. Goal: **less code** and uniform MD3 behavior, without violating [YAGNI](architecture-and-mvvm.md#yagni-you-arent-gonna-need-it) or [CMP-18](#cmp-18-material-design-3-expressive--design-compliance).

**"Content" vs. "structure":**

| Category | Examples | Reuse |
|-----------|----------|------------------|
| **Structure / chrome** (content neutral) | `TopAppBar` with back, info `Scaffold` with scroll + max width, navigation `ListItem` with icon + chevron, support card (contact + feedback) | **SHOULD** be central ([CMP-19.3](#cmp-193-location-naming-review)) |
| **Screen content** | body texts, images, forms, ad-funded areas, screen-specific CTAs | **MUST** stay in the feature's `XxxContent` |
| **Business logic** | ViewModel state, repository, intent construction with special cases | **MUST NOT** go into shared `@Composable`s; at most activity/util helpers outside the UI |

Shared UI **MUST** still satisfy [CMP-18](#cmp-18-material-design-3-expressive--design-compliance): official M3 components, `MaterialTheme` tokens, 8 dp spacing, no rebuilt buttons/app bars.

#### CMP-19.1: Binding rules

| ID | Rule |
|----|---------|
| CMP-19.1.1 | **SHOULD** extract identical or nearly identical UI structure (same M3 components, tokens, layout behavior) into a shared `@Composable` in `…/compose/common/` from the **second** occurrence. |
| CMP-19.1.2 | **MUST** parameterize shared composables **by content** (`title: String`, `onClick: () -> Unit`, `modifier`, optional `testTag`s); **MUST NOT** inject feature ViewModels, `NavController` or repositories into `compose/common/`. |
| CMP-19.1.3 | **MUST** pass callbacks and strings from outside (`stringResource` in the feature or a passed `String`); fixed screen texts **MUST NOT** be hardcoded in generic common composables, except for building blocks identical across the app. |
| CMP-19.1.4 | **MUST** bundle `@OptIn` for experimental M3 APIs **once** in the shared composable instead of duplicating it in every feature. |
| CMP-19.1.5 | **SHOULD** leave the affected feature `XxxContent` composables noticeably leaner after extraction (screen layout + content only); screen/ViewModel layer unchanged per [CMP-01](#cmp-01-architecture-and-layers-compose-ui-only). |
| CMP-19.1.6 | **MUST NOT** violate [CMP-18.3.3](#cmp-183-components-and-variants) for the sake of reuse (e.g. a custom app bar instead of `TopAppBar` "because we already have it"; the shared composable **MUST** wrap the official M3 API). |

#### CMP-19.2: When to extract and when not

| Situation | Recommendation |
|-----------|------------|
| Copy-paste of 15+ lines of TopAppBar/Scaffold/ListItem into a second screen | **Extract** |
| One-off special screen with a different layout (tabs, FAB, bottom bar) | **Do not** force it; maybe only partial building blocks (e.g. only the navigation list item) |
| Three optional parameters, only one caller | **Do not** extract yet (YAGNI) |
| Different business events, same row | shared **UI** composable; events stay in the respective ViewModel/activity |
| Different visual semantics (e.g. destructive vs. navigation) | **separate** composables or clearly named parameters, not a "universal row" |

#### CMP-19.3: Location, naming, review

| ID | Rule |
|----|---------|
| CMP-19.3.1 | **SHOULD** use the path `app/src/main/java/…/compose/common/` (or project-wide `…/ui/compose/components/`; uniform per module). |
| CMP-19.3.2 | **SHOULD** name with a common prefix + role (`AppInfoScaffold`, `AppSupportActionsCard`), see [CMP-14.5](#cmp-14-naming-and-structure). |
| CMP-19.3.3 | **MUST** document shared composables with `@Preview` (light + dark) and the app theme, see [CMP-12](#cmp-12-preview-and-development). |
| CMP-19.3.4 | **SHOULD** offer stable `Modifier.testTag`s as **optional** parameters when features use UI tests for the same structure, see [CMP-13](#cmp-13-ui-tests-compose). |

**Examples:** `AppInfoTopAppBar`, `AppInfoScaffold`, `AppNavigationListItem`, `AppSupportActionsCard` under `compose/common/`.

#### CMP-19.4: Typical candidates

| Building block | Typically contains | Does **not** contain |
|----------|------------------------|-------------------|
| Info TopAppBar | title, back, `surfaceVariant` | menu actions, search |
| Info scaffold | top bar + scroll + `widthIn(max = 840.dp)` + 16/24 dp padding | overlay ads (stay in the feature `Box`) |
| Navigation list item | icon container, title, subtitle, chevron | data loading |
| Support actions card | contact + feedback (app-wide strings) | screen-specific third row without a parameter |
| List search bar | inline `SearchBarDefaults.InputField`, optional filter | expandable `SearchBar` overlay, suggestion dropdown |

Activity helpers (e.g. identical `mailto`/Play Store intents) are **not** `@Composable`s but may be extracted into util classes/extensions on the same principle, as long as [CMP-04](#cmp-04-side-effects--mandatory-apis) is respected.

#### CMP-19.5: Checklist (extraction / review)

- [ ] The duplicate is **structure**, not just similar text
- [ ] At least **two** real callers or a clearly planned third screen in the PR
- [ ] No ViewModel/repository in `compose/common/`
- [ ] [CMP-18](#cmp-18-material-design-3-expressive--design-compliance) satisfied in the shared composable
- [ ] Light + dark preview for new common composables
- [ ] Feature `XxxContent` uses the common building block; old private copies removed
- [ ] PR briefly explains why there is **no** extraction if a duplicate stays on purpose
- [ ] Slots / one root `Modifier` / no config flag smell ([CMP-19.6](#cmp-196-compose-design-patterns-reuse-without-over-engineering))

#### CMP-19.6: Compose design patterns (reuse without over-engineering)

The following recommendations summarize established Compose practices (among others [Boynazarov – Reusable Components without Over-Abstracting](https://jamshidbekboynazarov.medium.com/designing-reusable-compose-components-without-over-abstracting-your-ui-layer-2d34cf68495b), [DEV – Custom Composable Design Patterns](https://dev.to/myougatheaxo/custom-composable-design-patterns-reusable-ui-components-in-jetpack-compose-3n97), [ProAndroidDev – Designing Effective UI Components](https://proandroiddev.com/designing-effective-ui-components-in-jetpack-compose-cb8d18f7f888)). They **complement** [CMP-19.1](#cmp-191-binding-rules)–[CMP-19.5](#cmp-195-checklist-extraction--review) and **do not replace** [CMP-18](#cmp-18-material-design-3-expressive--design-compliance) or [CMP-01](#cmp-01-architecture-and-layers-compose-ui-only).

| ID | Rule |
|----|---------|
| CMP-19.6.1 | **SHOULD** limit reuse to **UI primitives** (button row, info scaffold, navigation `ListItem`); **MUST NOT** extract whole screens or feature flows into `compose/common/`. |
| CMP-19.6.2 | **SHOULD** prefer **slots** (`content: @Composable () -> Unit`, `actions: @Composable RowScope.() -> Unit`) over many boolean/enum flags (`showIcon`, `isCompact`, `useSecondaryStyle`); configuration APIs are a duplication smell. |
| CMP-19.6.3 | **MUST** have **exactly one** outer `modifier: Modifier = Modifier` per reusable composable (after required parameters, see [CMP-14.4](#cmp-14-naming-and-structure)) and apply it to the **top layout node**; **MUST NOT** pass the same `Modifier` instance to several children. |
| CMP-19.6.4 | **SHOULD** **hoist** state only if at least two external owners must coordinate ([CMP-02](#cmp-02-state--what-belongs-where)); purely visual/ephemeral state (pressed, animation, local expansion) **MAY** stay in the component. |
| CMP-19.6.5 | **SHOULD** provide app-wide values via the **app theme / `MaterialTheme`** and `CompositionLocal` only if needed; **MUST NOT** drill design tokens through the whole hierarchy as parameters when a theme is enough ([CMP-08](#cmp-08-material-3-and-theme)). |
| CMP-19.6.6 | **SHOULD** use the **compound component pattern** for composite building blocks: a parent with slots for children (e.g. a card with `header`/`content`/`actions`) instead of a mega composable with 10+ parameters. |
| CMP-19.6.7 | **SHOULD** encapsulate complex local UI state in **`@Stable` state holders** with `rememberXxxState()` (dialog open, expand state); **MUST NOT** mix ViewModel or domain state into them. |
| CMP-19.6.8 | **SHOULD** use `LocalInspectionMode` in previews when side effects (network, DB) would break the preview, see [CMP-12](#cmp-12-preview-and-development). |

**Slot API (recommended pattern):**

```kotlin
// ✅ Layout + interaction in common; content from the feature
@Composable
fun AppInfoCard(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    content: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Card(modifier = modifier, /* MaterialTheme.shapes, surfaceContainer* */) {
        Column {
            Box(Modifier.padding(16.dp)) { title() }
            HorizontalDivider()
            Box(Modifier.padding(16.dp)) { content() }
            Row(Modifier.padding(8.dp)) { actions() }
        }
    }
}

// The call in the feature reads like a sentence
AppInfoCard(
    title = { Text(stringResource(R.string.app_info_title)) },
    content = { Text(stringResource(R.string.app_info_description)) },
)
```

**Modifier (mandatory for common composables):**

```kotlin
// ✅ One modifier at the root
@Composable
fun AppNavigationListItem(
    /* … */
    modifier: Modifier = Modifier,
) {
    ListItem(modifier = modifier.clickable(onClick = onClick)) { /* … */ }
}

// ❌ Modifier on the inner text instead of the ListItem root
// ❌ Reusing the modifier for both Button AND Card
```

#### CMP-19.7: Layer model and package structure

Following Clean Architecture / modularization recommendations (e.g. [ProAndroidDev – Project Structure Guide](https://proandroiddev.com/the-ultimate-android-project-structure-guide-for-beginners-a147367407ef)); **primarily** in the app module, optionally feature modules later:

| Layer | Package | Reuse |
|---------|------------------------|------------------|
| **Design system / theme** | `ui/theme/` (app theme, colors, typography) | app-wide; no feature logic |
| **Shared Compose UI** | `…/compose/common/` | structural chrome, wraps MD3 |
| **Feature UI** | `…/compose/<feature>/` (`AboutMeContent`, `AppInfoScreen`) | screen content, fills slots |
| **Screens (smart)** | `*Screen` + ViewModel | state, events, navigation; not in `common/` |

| ID | Rule |
|----|---------|
| CMP-19.7.1 | **SHOULD** create new screens under `…/compose/<feature>/` with `XxxScreen` + `XxxContent`; move shared parts to `compose/common/` only per [CMP-19.2](#cmp-192-when-to-extract-and-when-not). |
| CMP-19.7.2 | **SHOULD** consider module boundaries (`:core:ui`, `:feature:xyz`) analogous to the **data / domain / presentation** split as the app grows; reusable UI then belongs in `:core:ui` or `presentation/common/components`, not duplicated in feature modules. |
| CMP-19.7.3 | **MUST NOT** import data/domain layers into `compose/common/`; presentation stays thin ([CMP-01.2](#cmp-01-architecture-and-layers-compose-ui-only)). |

**Mental model (reuse flows upwards):**

```text
Screens (AboutMeContent)     ← almost never reusable
    ↑ uses
Feature building blocks      ← rarely common, often feature local
    ↑ uses
compose/common               ← structural duplicates (from the 2nd occurrence)
    ↑ uses
Material 3 + app theme       ← binding (CMP-18)
```

#### CMP-19.8: Alignment with community recommendations

| Recommendation (source) | Project rule |
|---------------------|----------------|
| Duplicate first, then extract on **same structure + responsibility + rate of change** (Medium) | [CMP-19.1.1](#cmp-191-binding-rules), [CMP-19.2](#cmp-192-when-to-extract-and-when-not), YAGNI |
| No navigation/business logic in reusable UI (Medium) | [CMP-19.1.2](#cmp-191-binding-rules), [CMP-01.2](#cmp-01-architecture-and-layers-compose-ui-only) |
| Slots instead of config flags (Medium, DEV, ProAndroidDev) | [CMP-19.6.2](#cmp-196-compose-design-patterns-reuse-without-over-engineering) |
| One `Modifier` at the top level (ProAndroidDev) | [CMP-19.6.3](#cmp-196-compose-design-patterns-reuse-without-over-engineering), [CMP-14.4](#cmp-14-naming-and-structure) |
| Theming via theme/CompositionLocal (DEV, ProAndroidDev) | [CMP-08](#cmp-08-material-3-and-theme), [CMP-19.6.5](#cmp-196-compose-design-patterns-reuse-without-over-engineering) |
| `presentation/…/common/components` (ProAndroidDev structure) | `compose/common/` ([CMP-19.3.1](#cmp-193-location-naming-review)) |
| Official M3 components instead of rebuilds (ProAndroidDev + project) | [CMP-18.3](#cmp-183-components-and-variants) |
| Layout basics (Android Developers) | [CMP-20](#cmp-20-layout-basics-compose), [Layouts basics](https://developer.android.com/develop/ui/compose/layouts/basics) |

Where blog articles contradict this document, **the project rules always apply** (especially **CMP-18** for MD3 Expressive).

#### CMP-19.9: List search

| ID | Rule |
|----|---------|
| CMP-19.9.1 | **MUST** use one shared search bar from `compose/common/` for filterable lists; no screen-local search bar. |
| CMP-19.9.2 | **MUST** use persistent inline search (`SearchBarDefaults.InputField` in a `Surface`); **MUST NOT** use the expandable M3 `SearchBar` overlay search for tab lists. |
| CMP-19.9.3 | **SHOULD** wire the filter icon via `onFilterClick`/`filterIconRes`; without a filter `onFilterClick = null`. |
| CMP-19.9.4 | **MUST** hoist the search text from the ViewModel (`UiState` + query-changed action); no isolated search state only in the composable. |
| CMP-19.9.5 | **MUST** give the list sibling below the search bar `Modifier.weight(1f)` in a `Column`; **MUST NOT** use parallel `fillMaxSize()` on search and list without distributing the height. |

---

### CMP-18: Material Design 3 Expressive – design compliance

> **Token, component and layout details:** do not duplicate them here; the [`material-3` skill](../../material-3/SKILL.md) and `../material-3/references/*` are the authoritative MD3 reference. This section defines only the **project bindings** (review duty, app theme, merge checklists).

**Scope:** every Compose UI change (new screens, refactorings, bug fixes affecting layout, theme adjustments). **Mandatory before merging:** compare with [material-3 SKILL.md](../../material-3/SKILL.md) and the reference files under [material-3/references/](../../material-3/references/).

Material 3 Expressive is the **binding design system**. It builds on the three MD3 principles:

- **Personal:** color roles from the `ColorScheme` (optional dynamic color), consistent theming via the app theme
- **Adaptive:** layouts react to window sizes (window size classes, adaptive scaffolds)
- **Expressive:** rounded shapes, tonal surfaces instead of hard shadows, spring motion via `MotionScheme.expressive()`

#### CMP-18.1: Reference and review duty

| ID | Rule |
|----|---------|
| CMP-18.1.1 | **MUST** consult the relevant sections in [material-3/SKILL.md](../../material-3/SKILL.md) for every Compose PR (component, theme, layout, navigation). |
| CMP-18.1.2 | **MUST** check before merging that the chosen component, variant and token use match the [component catalog](../../material-3/references/component-catalog.md). |
| CMP-18.1.3 | **MUST** walk through the categories of the MD3 audit in [SKILL.md § MD3 Compliance Audit](../../material-3/SKILL.md#md3-compliance-audit) for larger UI changes (color, typography, shape, elevation, components, layout, navigation, motion, accessibility, theming). |
| CMP-18.1.4 | **MUST NOT** introduce or change Compose UI without ticking off at least checklist [CMP-15](#cmp-15-code-review-checklist-compose) **and** [CMP-18.5](#cmp-185-expressive-design-checklist). |

#### CMP-18.2: Design tokens (color, typography, shape, spacing)

| ID | Rule |
|----|---------|
| CMP-18.2.1 | **MUST** take colors exclusively from semantic roles (`primary`, `onSurface`, `surfaceContainer`, `outline`, …) of `MaterialTheme.colorScheme`, see [color-system.md](../../material-3/references/color-system.md). |
| CMP-18.2.2 | **MUST** set text via the MD3 type scale (`display*`, `headline*`, `title*`, `body*`, `label*`) from `MaterialTheme.typography`, see [typography-and-shape.md](../../material-3/references/typography-and-shape.md). |
| CMP-18.2.3 | **MUST** control corner radii via `MaterialTheme.shapes` (`extraSmall` … `extraLarge`) or documented expressive tokens; **MUST NOT** scatter arbitrary `RoundedCornerShape(7.dp)` in feature code. |
| CMP-18.2.4 | **MUST** align spacing to the **8 dp grid** (`4.dp`, `8.dp`, `16.dp`, `24.dp`, …); magic numbers such as `13.dp` only with justification in the PR. |
| CMP-18.2.5 | **MUST** create depth primarily via **tonal surfaces** (`Surface`, `surfaceContainer*` roles); **MUST NOT** use elevation shadows as the only depth cue. |
| CMP-18.2.6 | **MUST NOT** use hardcoded `Color(0xFF…)`, `fontSize = 15.sp` or fixed pixel radii in feature composables (exception: theme definition in `ui/theme/`). |

#### CMP-18.3: Components and variants

| ID | Rule |
|----|---------|
| CMP-18.3.1 | **MUST** use official Material 3 Compose components (`Button`, `FilledTonalButton`, `OutlinedTextField`, `Card`, `ListItem`, `NavigationBar`, …), see [component-catalog.md](../../material-3/references/component-catalog.md). |
| CMP-18.3.2 | **MUST** choose the **correct variant** (e.g. filled vs. tonal vs. outlined button; filled vs. outlined text field) according to MD3 semantics; do not mix arbitrarily. |
| CMP-18.3.3 | **MUST NOT** visually imitate M3 components (`Box` + `clickable` instead of `Button`, custom app bar instead of `TopAppBar`/`CenterAlignedTopAppBar`). |
| CMP-18.3.4 | **SHOULD** prefer expressive components (lists, menus, search, search app bar) once available in the Compose BOM and fitting the screen. |
| CMP-18.3.5 | **MUST** keep touch targets at least **48 dp**; for smaller icons use `Modifier.minimumInteractiveComponentSize()` or padding. |

#### CMP-18.4: Layout, navigation and motion

| ID | Rule |
|----|---------|
| CMP-18.4.1 | **MUST** build the screen structure with **`Scaffold`** (or expressive/adaptive scaffold APIs) with correct slots (`topBar`, `bottomBar`, `floatingActionButton`, `content`). |
| CMP-18.4.2 | **SHOULD** consider window size classes / adaptive layouts for tablet and foldable form factors, see [layout-and-responsive.md](../../material-3/references/layout-and-responsive.md). |
| CMP-18.4.3 | **MUST** choose navigation according to window width (bottom bar, rail, drawer), see [navigation-patterns.md](../../material-3/references/navigation-patterns.md). |
| CMP-18.4.4 | **MUST** use **`MotionScheme.expressive()`** (in the app theme) for component motion; transitions (enter/exit) with MD3 easing/duration (emphasized/standard). |
| CMP-18.4.5 | **MUST NOT** use fixed phone-only layouts (`width(360.dp)`) for new screens when adaptive alternatives exist. |
| CMP-18.4.6 | **SHOULD** limit content on large displays to a readable maximum width (e.g. `widthIn(max = 840.dp)` centered). |

#### CMP-18.5: Expressive design checklist

Tick off for **every** Compose change:

- [ ] Reference [material-3/SKILL.md](../../material-3/SKILL.md) and matching `references/*.md` consulted
- [ ] App theme / `MaterialTheme`: no hardcoded colors, typography or shapes in features
- [ ] `MotionScheme.expressive()` active (Theme.kt)
- [ ] Official M3 component + correct variant (no imitation)
- [ ] Color roles semantically correct (`onX` on `X`, `surfaceContainer*` for containers)
- [ ] Type scale respected (display/headline/title/body/label)
- [ ] 8 dp spacing; no arbitrary magic dp values
- [ ] Tonal elevation instead of pure shadows
- [ ] Touch targets ≥ 48 dp; semantics/`contentDescription` for TalkBack
- [ ] Light **and** dark preview (`@Preview(uiMode = …)`)
- [ ] For tablet/foldable: adaptive layout / navigation checked

#### CMP-18.6: Frequent violations (expressive)

| Violation | Correction |
|---------|-----------|
| Material 2 (`androidx.compose.material.*`) | Material 3 (`material3`) |
| Custom rebuilt buttons/app bars | `Button`, `TopAppBar`, `NavigationBar` from M3 |
| `Color(0xFF…)` in feature composables | `MaterialTheme.colorScheme.*` |
| Fixed shadows/elevation without tonal surface | `Surface(color = …, tonalElevation = …)` |
| Standard motion / no `motionScheme` | `MotionScheme.expressive()` in the theme |
| Arbitrary font sizes | `MaterialTheme.typography.bodyMedium` or similar |
| Phone-only fixed width layout | window size class / `widthIn(max = …)` ([CMP-20.4.2](#cmp-204-constraints-flexible-size-and-scrolling)) |
| Large list in a scrollable `Column` | `LazyColumn` ([CMP-20.4.4](#cmp-204-constraints-flexible-size-and-scrolling)) |
| Compose PR without MD3 check | CMP-15 + CMP-18.5 before merging |

---

### CMP-17: Further references

Official documentation and selected deep dives; where they conflict, **this document** applies:

| Topic | Link |
|-------|------|
| **Material 3 Expressive (project reference, binding)** | [../material-3/SKILL.md](../../material-3/SKILL.md) |
| MD3 color system | [../material-3/references/color-system.md](../../material-3/references/color-system.md) |
| MD3 component catalog | [../material-3/references/component-catalog.md](../../material-3/references/component-catalog.md) |
| MD3 layout & responsive | [../material-3/references/layout-and-responsive.md](../../material-3/references/layout-and-responsive.md) |
| MD3 navigation | [../material-3/references/navigation-patterns.md](../../material-3/references/navigation-patterns.md) |
| MD3 theming & dynamic color | [../material-3/references/theming-and-dynamic-color.md](../../material-3/references/theming-and-dynamic-color.md) |
| MD3 typography & shape | [../material-3/references/typography-and-shape.md](../../material-3/references/typography-and-shape.md) |
| Material 3 (official) | https://m3.material.io/ |
| M3 Expressive (Google I/O 2026) | https://m3.material.io/blog/whats-new-at-io26 |
| Architecture / UDF | https://developer.android.com/develop/ui/compose/architecture |
| State | https://developer.android.com/develop/ui/compose/state |
| Side effects | https://developer.android.com/develop/ui/compose/side-effects |
| Lifecycle | https://developer.android.com/develop/ui/compose/lifecycle |
| Phases | https://developer.android.com/develop/ui/compose/phases |
| **Layout basics (official, binding)** | https://developer.android.com/develop/ui/compose/layouts/basics → [CMP-20](#cmp-20-layout-basics-compose) |
| Compose modifiers | https://developer.android.com/develop/ui/compose/modifiers |
| Codelab: basic layouts | https://developer.android.com/codelabs/jetpack-compose-layouts |
| Performance | https://developer.android.com/develop/ui/compose/performance |
| Stability | https://developer.android.com/develop/ui/compose/performance/stability |
| Baseline profiles | https://developer.android.com/develop/ui/compose/performance/baseline-profiles |
| Migration XML ↔ Compose | https://developer.android.com/develop/ui/compose/migrate/migrate-xml-views-to-jetpack-compose |
| Layering | https://developer.android.com/develop/ui/compose/layering |
| CompositionLocal | https://developer.android.com/develop/ui/compose/compositionlocal |
| Material 3 | https://developer.android.com/develop/ui/compose/designsystems/material3 |
| Custom design | https://developer.android.com/develop/ui/compose/designsystems/custom |
| Navigation 3 | https://developer.android.com/guide/navigation/navigation-3 |
| MVVM + Compose (Medium) | https://medium.com/@naresh.k.objects/best-practices-with-mvvm-kotlin-and-jetpack-compose-in-android-app-development-1d9eaa59f74c |
| UI Best Practices (Medium) | https://medium.com/@idaoskooei/building-better-uis-with-jetpack-compose-best-practices-and-techniques-a1c8953bc5b8 |
| Sample: im-o | https://github.com/im-o/jetpack-compose-clean-architecture |
| Sample: kamrul3288 | https://github.com/kamrul3288/JetPackCompose-Modularization-MVVM-Clean-Architecture |
| **Reusable Compose UI (without over-abstracting)** | https://jamshidbekboynazarov.medium.com/designing-reusable-compose-components-without-over-abstracting-your-ui-layer-2d34cf68495b |
| **Custom composable patterns (slots, modifier, state holder)** | https://dev.to/myougatheaxo/custom-composable-design-patterns-reusable-ui-components-in-jetpack-compose-3n97 |
| **Effective UI components (modifier, theming, slots)** | https://proandroiddev.com/designing-effective-ui-components-in-jetpack-compose-cb8d18f7f888 |
| **Project structure / presentation/common** | https://proandroiddev.com/the-ultimate-android-project-structure-guide-for-beginners-a147367407ef |
| Compose design patterns (binding) | [CMP-19.6](#cmp-196-compose-design-patterns-reuse-without-over-engineering)–[CMP-19.8](#cmp-198-alignment-with-community-recommendations) |

---
