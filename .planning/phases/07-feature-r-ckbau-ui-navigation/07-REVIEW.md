---
phase: 07-feature-rueckbau-ui-navigation
reviewed: 2026-06-02T00:00:00Z
depth: standard
files_reviewed: 7
files_reviewed_list:
  - app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt
  - app/src/main/java/com/albuferax/MainActivity.kt
  - app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt
  - app/src/main/java/com/albuferax/ui/calculator/CalculatorUiState.kt
  - app/src/main/java/com/albuferax/di/StrategyModule.kt
  - app/src/main/java/com/albuferax/di/AppModule.kt
  - app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt
findings:
  critical: 0
  warning: 6
  info: 5
  total: 11
status: issues_found
---

# Phase 07: Code Review Report

**Reviewed:** 2026-06-02
**Depth:** standard
**Files Reviewed:** 7
**Status:** issues_found

## Summary

This teardown phase removed Save/History/Share UI, simplified navigation to a single-screen app,
and decoupled `CalculatorViewModel` from the Room persistence repository. The simplification is
largely clean. No critical (data-loss or security) issues were found. However, six warnings and
five informational items require attention:

- `AppModule` still provisions the full Room database and `SavedCalculationDao` — dead
  infrastructure that is unreachable from the simplified ViewModel, yet still compiles, runs
  migrations, and occupies disk on every install.
- The `NavHost`/`NavController` setup in `MainActivity` is over-engineered for a single
  destination with no navigation arguments.
- `PriceStatus.Veraltet` is modelled and rendered but the ViewModel never transitions to it,
  making the "stale" badge unreachable at runtime.
- `StrategyRegistry` is a dead object not wired through DI.
- Several minor correctness and quality issues in the test file.

---

## Warnings

### WR-01: AppModule provisions dead Room database infrastructure

**File:** `app/src/main/java/com/albuferax/di/AppModule.kt:20-33`

**Issue:** `AppModule` provides `AppDatabase` and `SavedCalculationDao`. After the teardown, no
ViewModel or Repository injects either binding — the entire Room database (including three
migrations) is constructed at app start for zero benefit. This wastes startup time, disk space
(`albuferax.db` is created and migrated on first launch), and creates a maintenance trap: future
developers may accidentally re-introduce coupling through this still-wired DAO.

**Fix:** Remove both `@Provides` methods, the `Room` import, and the `AppDatabase`/
`SavedCalculationDao` imports from `AppModule`. If the database is genuinely planned for a
future phase, gate it behind a separate Hilt module that is installed only when a consumer
exists.

```kotlin
// AppModule.kt — after teardown
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // UserPreferencesManager uses @Inject constructor + @Singleton —
    // no @Provides needed here.
}
```

---

### WR-02: NavController/NavHost is dead scaffolding for a single-screen app

**File:** `app/src/main/java/com/albuferax/MainActivity.kt:23-31`

**Issue:** After the teardown, the app has exactly one destination (`Screen.CALCULATOR`). The
`navController` created by `rememberNavController()` is passed to `NavHost` but is never used
for navigation (`navController.navigate(...)` nowhere in the codebase). The `Screen` object and
three navigation imports are therefore unused. The `NavController` adds an unnecessary component
to the Compose composition — it retains back-stack state, hooks predictive-back, and consumes
memory for a feature that does not exist.

**Fix:** If History/Detail screens are not planned for the immediate next phase, replace the
`NavHost` with a direct `CalculatorScreen()` call and remove the `Screen` object plus navigation
imports. If they are planned imminently, add a `// TODO` comment and leave as-is, but document
the rationale.

```kotlin
// Minimal single-screen MainActivity:
setContent {
    AlbuferaXTheme {
        CalculatorScreen()
    }
}
```

---

### WR-03: PriceStatus.Veraltet is rendered but never set — unreachable UI branch

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt:136,169`
**Also:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt:176-179`

**Issue:** The ViewModel always transitions to `PriceStatus.Synchronisiert` on a successful
fetch. It never transitions to `PriceStatus.Veraltet`. The `isStale()` extension function in
`PriceStatus.kt` exists but is not called anywhere in the ViewModel. The Screen's `when` branch
for `Veraltet` (lines 176-179) is therefore dead UI at runtime — the badge is compiled,
translated, and icon-assigned, but a user can never see it.

**Fix:** Either implement the staleness check in the ViewModel (e.g. mark price as Veraltet
after 15 minutes via a timer or on next launch) or remove the `Veraltet` branch from both
`PriceStatus.kt` and `CalculatorScreen.kt` until the feature is implemented:

```kotlin
// ViewModel — wherever nowMs() is called after a fetch, check staleness:
priceStatus = if (PriceStatus.Synchronisiert(fetchedAt).isStale(nowMs())) {
    PriceStatus.Veraltet(fetchedAt)
} else {
    PriceStatus.Synchronisiert(fetchedAt)
}
```

---

### WR-04: Search dropdown dismiss clears the query instead of hiding results

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt:112`

**Issue:** `onDismissRequest = { viewModel.onSearchQueryChanged("") }` resets the entire search
query to an empty string when the dropdown is dismissed (e.g. by tapping outside). A user who
typed "Apple", saw results, and then accidentally tapped elsewhere will lose their entire query.
`onDismissRequest` fires on any outside tap — the expected behavior is to close the dropdown
while preserving the text in the search field. The correct approach is to clear only the results
list, not the query.

**Fix:** Add a dedicated ViewModel method that collapses the results without altering the query:

```kotlin
// ViewModel:
fun onSearchResultsDismissed() {
    _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
}

// Screen:
onDismissRequest = { viewModel.onSearchResultsDismissed() }
```

---

### WR-05: CalculationStrategy binding in StrategyModule lacks @Singleton scope

**File:** `app/src/main/java/com/albuferax/di/StrategyModule.kt:17-18`

**Issue:** `bindCalculationStrategy` has no `@Singleton` annotation. `PositionSizingStrategy`
is a stateless object, but without `@Singleton` Hilt will create a new instance for every
injection point. Currently there is only one injection point (`CalculatorViewModel`) so this
causes no observable bug, but `IUserPreferencesManager` directly below it carries `@Singleton`,
making the inconsistency a latent footgun as injection points multiply. A ViewModel scoped to
the activity also outlives any unscoped binding, causing needless re-instantiation.

**Fix:** Add `@Singleton` to `bindCalculationStrategy`:

```kotlin
@Binds
@Singleton
abstract fun bindCalculationStrategy(impl: PositionSizingStrategy): CalculationStrategy
```

---

### WR-06: CalculatorViewModelTest — persistPrefs side-effect untested on profile selection

**File:** `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt:263-273`

**Issue:** Test `selecting a profile persists it to datastore` (line 263) verifies that
`fakePrefsManager.savedPrefs!!.depotProfile` equals `KONSERVATIV` after `onDepotProfileSelected`.
However, `persistPrefs()` (ViewModel line 202-215) reads `depotRisiko` via `parseLocaleDouble()`,
and the new risiko written by `onDepotProfileSelected` is `profile.riskPercent.toPlainString()`
— e.g. `"2"` for KONSERVATIV. The test does not assert that `savedPrefs.riskPercent == 2.0`.
If the persist logic ever broke the risiko write-back (while keeping the profile field intact),
this test would not catch it. Similarly, `depotSize` is not asserted.

**Fix:** Extend the assertion to cover all persisted fields:

```kotlin
val saved = fakePrefsManager.savedPrefs!!
assertEquals(DepotProfile.KONSERVATIV, saved.depotProfile)
assertEquals(2.0, saved.riskPercent, 0.001)
assertEquals(10000.0, saved.depotSize, 0.001)
```

---

## Info

### IN-01: StrategyRegistry is dead code — never used via DI

**File:** `app/src/main/java/com/albuferax/domain/strategy/StrategyRegistry.kt`

**Issue:** `StrategyRegistry` is a standalone singleton object that constructs a
`PositionSizingStrategy` directly (bypassing Hilt injection). Nothing in the codebase calls
`StrategyRegistry.get()` or `StrategyRegistry.all()`. The registry predates the Strategy/Hilt
DI setup and was not removed during the teardown. It will drift from Hilt-managed instances
(e.g. if `PositionSizingStrategy` gains an `@Inject` dependency in future).

**Fix:** Delete `StrategyRegistry.kt`. If multi-strategy selection is needed later, it should be
driven from Hilt's `@IntoMap` multi-binding pattern, not a hand-rolled map.

---

### IN-02: `formatPriceTimestamp` uses legacy Calendar and SimpleDateFormat APIs

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorScreen.kt:61-70`

**Issue:** `formatPriceTimestamp` uses `java.util.Calendar` and `java.text.SimpleDateFormat`
(not thread-safe; requires locale-aware construction). The project targets API 31+ (Android 12),
where `java.time` (`LocalDateTime`, `DateTimeFormatter`) is fully available without desugaring.
`SimpleDateFormat` is documented as not thread-safe; while this specific call site is single-
threaded (Compose main), the pattern is fragile and deviates from modern Android practice.

**Fix:**
```kotlin
private fun formatPriceTimestamp(timestamp: Long): String {
    val dt = java.time.LocalDateTime.ofInstant(
        java.time.Instant.ofEpochMilli(timestamp),
        java.time.ZoneId.systemDefault()
    )
    val today = java.time.LocalDate.now()
    return if (dt.toLocalDate() == today) {
        dt.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    } else {
        dt.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM. HH:mm"))
    }
}
```

---

### IN-03: CalculatorViewModelTest — `fakeQuoteRepository` is a class-level field initialized before `setUp`

**File:** `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt:49`

**Issue:** `fakeQuoteRepository` is declared as a class-level `val` (not inside `setUp`),
meaning the same instance is shared across all tests. `FakeCalcQuoteRepository` is currently
stateless so this causes no bug, but if it ever gains state (e.g. to simulate network errors),
tests would bleed state into each other. The asymmetry with `fakePrefsManager` (which is reset
in `setUp`) is a latent reliability trap.

**Fix:** Move `fakeQuoteRepository` initialization into `setUp` alongside `fakePrefsManager`:

```kotlin
private lateinit var fakeQuoteRepository: FakeCalcQuoteRepository

@Before
fun setUp() {
    Dispatchers.setMain(testDispatcher)
    fakePrefsManager = FakeUserPreferencesManager()
    fakeQuoteRepository = FakeCalcQuoteRepository()
}
```

---

### IN-04: `incomplete inputs` test uses depotSize=0.0 and riskPercent=0.0 — ambiguous coverage

**File:** `app/src/test/java/com/albuferax/ui/calculator/CalculatorViewModelTest.kt:125-137`

**Issue:** Test 5 seeds the prefs with `depotSize=0.0, riskPercent=0.0`. After `advanceUntilIdle`,
the ViewModel init populates the fields with `"0"` (not empty string). The subsequent
`onKursChanged("")` and `onStopChanged("")` reset those fields. The test verifies `result == null`
and `stopError == null`, which is correct — but the test comment says "incomplete inputs" while
the state that triggers `null` is actually "unparseable kurs/stop" (empty string), not a zero
risk/depot. A separate uncovered case exists: when all four fields are parseable but one is `0.0`
(e.g. `riskPercent=0.0`), `recalculate()` produces `CalculationResult.Success(shares=0.0, ...)`
rather than a validation error or `null`. This may or may not be intended behavior but it is
unverified by any test.

**Fix:** Add a test covering zero riskPercent to document the intended behavior:

```kotlin
@Test
fun `zero risk percent produces zero shares success not error`() = runTest {
    fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 0.0,
        depotProfile = DepotProfile.FREIE_EINGABE))
    val vm = createViewModel()
    advanceUntilIdle()
    vm.onKursChanged("52.0")
    vm.onStopChanged("50.0")
    advanceUntilIdle()
    val result = vm.uiState.first().result
    // Document: zero risk → zero shares is accepted, not an error
    assertTrue(result is CalculationResult.Success)
    assertEquals(0.0, (result as CalculationResult.Success).shares, 0.001)
}
```

---

### IN-05: `onSearchQueryChanged("")` called from `onDismissRequest` triggers a 300ms debounce job

**File:** `app/src/main/java/com/albuferax/ui/calculator/CalculatorViewModel.kt:112-124`

**Issue:** When the dropdown is dismissed and the screen calls
`viewModel.onSearchQueryChanged("")`, the ViewModel enters `onSearchQueryChanged`. The blank
check on line 116 short-circuits correctly — but not before `searchJob?.cancel()` is called on
line 113. If a real in-flight search job was running (user typed fast), cancelling it via dismiss
is correct. However, the `isSearching` flag on line 119 (`_uiState.update { it.copy(isSearching = true) }`)
is only reached when `query.isNotBlank()`, so it will not be set erroneously. The code is
correct, but the interaction between `onDismissRequest` firing `onSearchQueryChanged("")` (WR-04)
and this debounce path is non-obvious and couples dismiss behavior to search behavior in a
fragile way. Once WR-04 is fixed with a dedicated dismiss method, this observation becomes moot.

**Fix:** Addressed by fixing WR-04. No separate action needed.

---

_Reviewed: 2026-06-02_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
