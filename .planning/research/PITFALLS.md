# Pitfalls Research

**Domain:** Android Utility / Calculator App (Kotlin, Jetpack Compose, Room DB, Share Intent)
**Researched:** 2026-05-25
**Confidence:** HIGH (Room/Compose from official Android Developers docs + training; Share intents from Android training data; Architecture from well-established community patterns)

---

## Critical Pitfalls

### Pitfall 1: Room Database Access on the Main Thread

**What goes wrong:**
Calling Room DAO methods directly (e.g., inside a Button `onClick` handler or `ViewModel` `init`) on the main thread causes an immediate `IllegalStateException` crash: *"Cannot access database on the main thread since it may potentially lock the UI for a long period of time."*

**Why it happens:**
Room enforces off-main-thread DB access by default. Beginners wire the DAO call directly to a click event or call it in a `runBlocking {}` block to "make it simpler." This works in tests but crashes in production builds (Room's main-thread check is enabled by default).

**How to avoid:**
- Always call DAO methods inside a coroutine: `viewModelScope.launch { dao.insert(calc) }`
- Use `Flow<List<T>>` return types in DAOs — Room automatically emits on a background thread; collect in the ViewModel with `viewModelScope`
- Never use `allowMainThreadQueries()` — it's a debug escape hatch only

**Warning signs:**
- `IllegalStateException: Cannot access database on the main thread` in logcat
- Using `runBlocking {}` around DAO calls anywhere in production code
- DAO methods returning `List<T>` directly (not `Flow<List<T>>` or `suspend fun`)

**Phase to address:** Foundation / Persistence phase (when Room + DAO are first wired up)

---

### Pitfall 2: No Room Migration Strategy → Crash on Schema Change

**What goes wrong:**
During development you change the `@Entity` class (rename a column, add a field). On the next launch Room detects a schema version mismatch and throws `IllegalStateException: Room cannot verify the data integrity` — the app crashes for any user who has an older DB on their device.

**Why it happens:**
The database version in `@Database(version = 1)` is not incremented, or it is incremented but no `Migration` object is provided. Calling `fallbackToDestructiveMigration()` silently deletes all saved data, which is fine during dev but catastrophic in production.

**How to avoid:**
- Increment `version` every time the schema changes, even during development
- For early phases (dev only): `.fallbackToDestructiveMigration()` is acceptable — but **remove or replace before first real install on a non-dev device**
- For any schema change after the first sideloaded install: write an explicit `Migration(oldVersion, newVersion)` object with `ALTER TABLE` SQL
- Keep a `SCHEMA_CHANGELOG.md` comment in the Database class noting what changed per version

**Warning signs:**
- `Room cannot verify the data integrity` crash
- Any `@Entity` field change without a corresponding `@Database(version = X+1)` bump
- `fallbackToDestructiveMigration()` still present when preparing a real APK

**Phase to address:** Persistence phase (set up migration from day 1); revisit at any phase that touches the data model

---

### Pitfall 3: Room as Singleton Not Wired to Application Lifecycle

**What goes wrong:**
The `RoomDatabase` instance is created with `Room.databaseBuilder()` inside a `ViewModel` or `Activity` rather than as an application-scoped singleton. Multiple instances can be created, causing write conflicts and wasted memory. On configuration change (rotation) the ViewModel re-creates, spawning a second DB instance.

**Why it happens:**
Copy-paste from tutorials that don't use dependency injection, creating the database in the closest convenient scope.

**How to avoid:**
- Create `AppDatabase` as a singleton in a `companion object` with double-checked locking, or use Hilt/Koin to scope it to the application
- Minimal correct pattern (no DI framework needed for this app size):
  ```kotlin
  companion object {
      @Volatile private var INSTANCE: AppDatabase? = null
      fun getInstance(context: Context): AppDatabase =
          INSTANCE ?: synchronized(this) {
              INSTANCE ?: Room.databaseBuilder(
                  context.applicationContext,  // ← applicationContext, never Activity context
                  AppDatabase::class.java, "albufera.db"
              ).build().also { INSTANCE = it }
          }
  }
  ```
- Pass the DAO (not the DB) into the ViewModel via a Repository

**Warning signs:**
- `Room.databaseBuilder()` called inside an `Activity`, `Fragment`, or `ViewModel`
- `context` (not `context.applicationContext`) passed to `databaseBuilder`
- Multiple "Creating new Room DB instance" log lines appearing on rotation

**Phase to address:** Foundation / Architecture phase (establish singleton before any feature is wired)

---

### Pitfall 4: Calculation Logic Embedded in ViewModel — Blocks Future Extensibility

**What goes wrong:**
The position-size formula (`shares = (portfolioSize * riskPct) / (price - stop)`) is written directly in the ViewModel as a few lines of math. When a second calculation method is added (e.g., Kelly Criterion, fixed-lot sizing), the ViewModel becomes a branching mess of `if (method == X)` conditionals.

**Why it happens:**
The formula seems too simple to abstract. The project requirement says "extensible for further calculation methods" — but developers delay the abstraction until it's painful to add.

**How to avoid:**
- Extract a `CalculationStrategy` interface from day 1:
  ```kotlin
  interface CalculationStrategy {
      val name: String
      fun calculate(input: CalculationInput): CalculationResult
  }
  class PositionSizeStrategy : CalculationStrategy { ... }
  ```
- ViewModel holds a `currentStrategy: CalculationStrategy` and calls `strategy.calculate(input)`
- Adding a new method = add a new class, zero ViewModel changes

**Warning signs:**
- Formula is a raw expression directly in `ViewModel.calculate()`
- ViewModel has `when (calculationType)` or `if (method == "positionSize")` branches
- `CalculationInput` and `CalculationResult` are not domain objects (just bare primitives)

**Phase to address:** Foundation / Architecture phase (the Strategy pattern costs ~10 minutes to set up and avoids a rewrite later)

---

### Pitfall 5: Decimal Input Crashes on Non-English Locales (Comma vs Period)

**What goes wrong:**
`"1.234".toDouble()` throws `NumberFormatException` on devices set to German, Spanish, or French locale, where the decimal separator is `,` not `.`. The trading user enters `1,234.56` or `1.234,56` and the app crashes silently or shows a wrong result.

**Why it happens:**
Kotlin/Java `String.toDouble()` and `String.toFloat()` use the system locale's `NumberFormat` — but in many cases they are hardcoded to expect `.` as the decimal point. TextField input from the user is locale-sensitive but parsing is not.

**How to avoid:**
- Sanitize before parsing: replace commas with periods and strip grouping separators
  ```kotlin
  fun String.toSafeDouble(): Double? =
      this.replace(',', '.').trim().toDoubleOrNull()
  ```
- Use `KeyboardType.Decimal` on TextFields to restrict input, but still sanitize
- **Never** call `.toDouble()` directly on user input — always use `toDoubleOrNull()` and handle `null`

**Warning signs:**
- Any `text.toDouble()` or `text.toFloat()` in the codebase (use `toDoubleOrNull()` instead)
- App not tested on a device/emulator with German locale
- No null/error state handling in the calculation result

**Phase to address:** Calculator UI phase (implement defensive parsing from the first text field)

---

### Pitfall 6: Division-by-Zero When Stop Equals Current Price

**What goes wrong:**
The formula `shares = risk / (price - stop)` divides by zero when `price == stop`. This is a realistic user error (entering the same value in both fields). In Kotlin, `Double` division by zero yields `Infinity` or `NaN`, which gets displayed as the result — confusing to the trader.

**Why it happens:**
Input validation is deferred ("we'll add it later") or only the "happy path" is implemented.

**How to avoid:**
- Validate before calculating: `if (price <= stop) return CalculationResult.Error("Stop must be below current price")`
- Model the result as a sealed class: `sealed class CalculationResult { data class Success(...); data class Error(val message: String) }`
- Display an inline error message in the UI, not a crash or `Infinity`

**Warning signs:**
- Calculator function returns a raw `Double` rather than a `Result`/sealed type
- No validation guard before the division operation
- UI displays the raw Double without checking for `isNaN()` / `isInfinite()`

**Phase to address:** Calculator UI phase (define `CalculationResult` sealed class before the first formula is wired up)

---

### Pitfall 7: Share Intent Crashes on Devices with No Text-Share Receiver

**What goes wrong:**
Calling `startActivity(Intent(Intent.ACTION_SEND))` directly without wrapping it in `Intent.createChooser()` can crash on some AOSP-based devices or custom ROMs that have no default handler for the action. The exception is `ActivityNotFoundException`.

**Why it happens:**
The "happy path" — Samsung/Pixel devices always have a share handler. Custom ROM or stripped-down corporate devices may not.

**How to avoid:**
```kotlin
val shareIntent = Intent.createChooser(
    Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    },
    "Berechnung teilen"
)
context.startActivity(shareIntent)
```
- `Intent.createChooser` always provides a chooser dialog — no crash even with one receiver
- Wrap with `try/catch ActivityNotFoundException` as a safety net with a user-facing Toast

**Warning signs:**
- `startActivity(Intent(Intent.ACTION_SEND, ...))` called without `createChooser`
- No `try/catch ActivityNotFoundException` around `startActivity`
- Share called from inside a `@Composable` directly (must use `LocalContext.current` and call from a lambda, not during composition)

**Phase to address:** Share feature phase

---

### Pitfall 8: State Lost on Screen Rotation (Configuration Change)

**What goes wrong:**
The user fills in all four fields, rotates the device, and everything is blank again. If the ViewModel holds `MutableState<String>` fields initialized to `""`, rotation creates a new ViewModel and discards what was typed (unless using `rememberSaveable` or ViewModel's `SavedStateHandle`).

**Why it happens:**
`ViewModel` *does* survive rotation — but only if the same ViewModel instance is returned by `viewModel()`. If state is held in a `@Composable` with `remember {}` (not `rememberSaveable {}`), it is lost.

**How to avoid:**
- Hold calculator input state in the ViewModel (not in local Composable state)
- For transient UI state that must survive process death: use `SavedStateHandle` in ViewModel or `rememberSaveable` in Compose
- For the "last used depot size / risk" persistence: save to DataStore/SharedPreferences, not just ViewModel memory

**Warning signs:**
- Input TextFields backed by `remember { mutableStateOf("") }` instead of ViewModel state
- ViewModel initialized without `SavedStateHandle` parameter
- App tested only in portrait mode

**Phase to address:** Calculator UI phase (state architecture must be correct from the first TextField)

---

### Pitfall 9: SharedPreferences on Main Thread for "Last Inputs"

**What goes wrong:**
The requirement says "last used depot size and risk % are pre-filled". If this is done with `SharedPreferences.edit().putString(...).commit()` (sync commit) on the main thread it blocks the UI thread on write. `apply()` is async but has silent failure modes. On Android 12+, the preferred solution is Jetpack DataStore.

**Why it happens:**
`SharedPreferences` is universally known and feels appropriate for two string values. `commit()` vs `apply()` subtlety is often missed.

**How to avoid:**
- Use `DataStore<Preferences>` (Jetpack) instead of `SharedPreferences` — it's coroutine-native and off-main-thread by design
- Read preferences in the ViewModel via `dataStore.data.first()` in a coroutine
- Write on every successful calculation: `viewModelScope.launch { dataStore.edit { it[KEY_DEPOT] = depotSize } }`

**Warning signs:**
- `SharedPreferences.edit().commit()` anywhere in the code (sync = blocks main thread)
- Preferences read in `Activity.onCreate()` without coroutine
- `SharedPreferences` used while `DataStore` is the project dependency

**Phase to address:** Persistence phase (set up DataStore for last inputs at the same time as Room for saved calculations)

---

### Pitfall 10: Excessive Recomposition Due to Unstable State in Compose

**What goes wrong:**
The ViewModel exposes a complex data class (e.g., `CalculationState`) as a `StateFlow`. If the data class is mutable or not annotated `@Stable`/`@Immutable`, Compose cannot skip recomposition and every keystroke re-renders the entire screen. In a calculator this is unlikely to cause visible lag, but it's a bad habit that compounds as the app grows.

**Why it happens:**
Compose's stability inference is not always obvious — data classes with `List` fields are considered unstable by default.

**How to avoid:**
- Use `@Immutable` or `@Stable` annotations on ViewModel state data classes
- Prefer `ImmutableList` (from `kotlinx.collections.immutable`) over `MutableList` in state
- Keep state as simple as possible: separate `val` fields in the ViewModel exposed as individual `StateFlow`s, or one `@Immutable data class`

**Warning signs:**
- Layout Inspector → "Recomposition counts" shows numbers jumping on every keypress for unrelated composables
- State class has `var` fields or contains `MutableList`
- No `@Immutable` / `@Stable` annotation on the main state data class

**Phase to address:** Calculator UI phase (annotate state classes at creation time)

---

## Technical Debt Patterns

| Shortcut | Immediate Benefit | Long-term Cost | When Acceptable |
|----------|-------------------|----------------|-----------------|
| `fallbackToDestructiveMigration()` in Room | No migration boilerplate during dev | Silently wipes user data after any schema change post-launch | Only during development, before first real device install |
| Formula inline in ViewModel (no Strategy) | Less code up front | Requires ViewModel rewrite when second calculation type is added | Never — setup cost is ~10 min |
| `SharedPreferences` instead of DataStore | Universally known API | Sync `commit()` blocks main thread; deprecated pattern on API 31+ | Never for new code on Android 12+ |
| `remember {}` for input state (not ViewModel) | Simpler Composable | State lost on rotation; impossible to test without UI test | Never for user-entered values |
| `toDouble()` instead of `toDoubleOrNull()` | One less null check | `NumberFormatException` crash on invalid/locale input | Never on user-supplied strings |

---

## Integration Gotchas

| Integration | Common Mistake | Correct Approach |
|-------------|----------------|------------------|
| Android Share Intent | `startActivity(Intent(ACTION_SEND))` directly | `startActivity(Intent.createChooser(intent, title))` + catch `ActivityNotFoundException` |
| Room + Coroutines | `runBlocking { dao.insert() }` in Activity | `viewModelScope.launch { dao.insert() }` |
| DataStore + Compose | Read `dataStore.data.first()` in Composable body | Collect in ViewModel, expose as `StateFlow` |
| Compose + Context (for Share) | Call `context.startActivity()` during composition | Trigger from `onClick` lambda, get context via `LocalContext.current` |
| Room + ViewModel | Pass `AppDatabase` directly to ViewModel | Pass the DAO or Repository; ViewModel should not know about Room internals |

---

## Performance Traps

| Trap | Symptoms | Prevention | When It Breaks |
|------|----------|------------|----------------|
| Room query returning all saved calculations without `Flow` | List doesn't refresh after delete without explicit re-query | Use `Flow<List<CalculationEntity>>` from DAO | Immediately noticeable when delete doesn't update list |
| Loading all saved calculations in `Activity.onCreate()` on main thread | Slight jank on app start | Use ViewModel + `collectAsStateWithLifecycle` | Even with 50 records (DB startup cost) |
| Rebuilding share string in Composable body | String rebuilt on every recomposition | Build share string in ViewModel, expose as state | Not a crash, but wasteful |

---

## UX Pitfalls

| Pitfall | User Impact | Better Approach |
|---------|-------------|-----------------|
| No `KeyboardType.Decimal` on number inputs | System keyboard shows QWERTY; user must switch manually | Set `keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)` |
| "Calculate" button always enabled | User taps with empty fields, sees raw error or `NaN` | Disable button (or show inline validation) when required fields are empty/invalid |
| No confirmation before deleting a saved calculation | Accidental swipe-to-delete destroys named trade | Show a confirmation dialog or Snackbar with "Undo" |
| Share text is raw numbers without labels | WhatsApp message reads: `52.10 0.5 10000 1000 192` | Format share text as labeled block: `Kurs: 52.10 EUR\nStop: 51.10 EUR\nAnteile: 192` |
| Save dialog does not pre-fill a suggested name | User must type a name from scratch each time | Pre-fill with timestamp or last ticker symbol |

---

## "Looks Done But Isn't" Checklist

- [ ] **Calculator:** Formula produces correct result — verify edge case: `price == stop` shows error, not `Infinity`
- [ ] **Save flow:** Calculation is saved to Room AND the list screen refreshes immediately (not only after relaunch)
- [ ] **Pre-fill:** Depot size and risk % are correctly restored after app kill-and-reopen (DataStore persists across process death)
- [ ] **Share:** Share chooser opens on a test device AND on an emulator with no extra apps installed
- [ ] **Delete:** After deleting a saved calculation, the list updates without restart
- [ ] **Rotation:** All input fields still contain entered values after rotating device
- [ ] **Locale:** All decimal inputs parse correctly on a German-locale device (comma as decimal separator)
- [ ] **Extensibility:** Adding a second `CalculationStrategy` requires only a new class — zero changes to ViewModel or UI

---

## Recovery Strategies

| Pitfall | Recovery Cost | Recovery Steps |
|---------|---------------|----------------|
| Formula baked into ViewModel (no Strategy) | MEDIUM | Extract formula to `PositionSizeStrategy`, introduce interface, update ViewModel to delegate — 1-2h refactor |
| DB schema changed without migration | MEDIUM | Increment version, write `Migration` SQL; if already on devices: one-time `fallbackToDestructiveMigration` + user warning |
| Share crashes on certain devices | LOW | Wrap in `try/catch ActivityNotFoundException`, show Toast fallback — 30 min fix |
| SharedPreferences sync commit causing ANR | LOW–MEDIUM | Replace with DataStore — 1-2h migration, straightforward API swap |
| State lost on rotation | MEDIUM | Move all input state from Composable `remember` to ViewModel — requires refactor of state flow in UI layer |

---

## Pitfall-to-Phase Mapping

| Pitfall | Prevention Phase | Verification |
|---------|------------------|--------------|
| Room on main thread | Persistence phase | All DAO calls use `suspend` or return `Flow`; no `runBlocking` in production code |
| No migration strategy | Persistence phase | `fallbackToDestructiveMigration()` removed before first APK delivery; at least one `Migration` object exists |
| Room not singleton | Foundation / Architecture phase | `databaseBuilder` called exactly once in the app; uses `applicationContext` |
| Calculation logic not abstracted | Foundation / Architecture phase | `CalculationStrategy` interface exists before formula is implemented |
| Decimal/locale crash | Calculator UI phase | Test suite includes German-locale input; `toDoubleOrNull()` used everywhere |
| Division-by-zero | Calculator UI phase | `price == stop` input shows inline error, not crash or `Infinity` |
| Share intent crash | Share feature phase | Share tested on emulator with only SMS app installed; `ActivityNotFoundException` caught |
| State lost on rotation | Calculator UI phase | Input fields retain values after `Activity.recreate()` call |
| SharedPreferences on main thread | Persistence phase | `SharedPreferences` not present in code; `DataStore` used for last inputs |
| Excessive recomposition | Calculator UI phase | State data classes annotated `@Immutable`; Layout Inspector shows stable recomposition counts |

---

## Sources

- Android Developers Blog — "7 Pro-tips for Room" (Florina Muntenescu, Android Developers Medium): Room singleton, migration, observable query false positives — MEDIUM confidence (official Google author, 2017 article; Room API stable since)
- Android Official Training — "Sending Simple Data to Other Apps": `Intent.createChooser` pattern — HIGH confidence (official docs, stable API)
- Jetpack Compose Official Docs — State and Recomposition, Stability: `@Stable`, `@Immutable`, `rememberSaveable` — HIGH confidence (official docs)
- Android DataStore Official Docs: Replacement for SharedPreferences — HIGH confidence (official Jetpack library)
- Project Requirements (`.planning/PROJECT.md`): Extensibility requirement, Android 12+ target, local-only persistence — grounding all architecture-related pitfalls

---
*Pitfalls research for: Android Kotlin utility app (position-size calculator, Room, Compose, Share)*
*Researched: 2026-05-25*
