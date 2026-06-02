# Phase 6: Depot Risk Profiles - Pattern Map

**Mapped:** 2026-06-02
**Files analyzed:** 11 (1 new, 10 modified)
**Analogs found:** 11 / 11

All files in this phase modify existing, single-responsibility files whose patterns are already established in the codebase. Every new behavior has a direct in-repo analog — there is no need to fall back to RESEARCH.md patterns.

## File Classification

| New/Modified File | Role | Data Flow | Closest Analog | Match Quality |
|-------------------|------|-----------|----------------|---------------|
| `domain/model/DepotProfile.kt` (NEW) | model (domain enum) | transform | `domain/model/PriceStatus.kt` (sealed type + extension fn) | role-match |
| `ui/calculator/CalculatorUiState.kt` | state | transform | self (existing fields) | exact |
| `ui/calculator/CalculatorScreen.kt` | component | request-response | own search `Box+DropdownMenu` (:109–151) + existing `OutlinedTextField`s | exact |
| `ui/calculator/CalculatorViewModel.kt` | viewmodel | event-driven / CRUD | self (`onDepotRisikoChanged` + `init` restore + `persistPrefs`) | exact |
| `data/local/prefs/UserPreferencesManager.kt` | persistence (DataStore) | CRUD | self (`DEPOT_SIZE`/`RISK_PERCENT` keys) | exact |
| `data/local/prefs/IUserPreferencesManager.kt` | interface | — | self | exact |
| `domain/model/UserPrefs.kt` | model | — | self | exact |
| `data/local/db/AppDatabase.kt` | config (Room) | migration | self (`MIGRATION_1_2`) | exact |
| `data/local/db/SavedCalculationEntity.kt` | model (entity) + mappers | CRUD | self (`symbol`/`priceTimestamp` nullable column) | exact |
| `data/local/db/SavedCalculationDao.kt` / `ICalculationRepository.kt` / `CalculationRepository.kt` | repository | CRUD | self (`saveCalculation` signature) | exact |
| `di/AppModule.kt` | config (DI) | — | self (`.addMigrations(MIGRATION_1_2)`) | exact |
| `ui/detail/DetailViewModel.kt` + `ui/detail/DetailScreen.kt` | viewmodel + component | request-response | self (Eingaben Card :132–230, `DetailRow` :348) | exact |

## Shared Domain Decision

The agent should create one new file, `domain/model/DepotProfile.kt`, that owns the stable-identifier↔label↔percent mapping (CONTEXT D-02, agent discretion). All other files consume it. Model it as an **enum** (closest to the `PriceStatus` sealed-type pattern but simpler since each profile is a singleton with fixed scalar data). See assignment below.

## Pattern Assignments

### `domain/model/DepotProfile.kt` (NEW — domain enum, transform)

**Analog:** `domain/model/PriceStatus.kt` — a domain type in `domain/model` with a companion mapping/extension function. Follow its convention of keeping derived logic next to the type.

Pattern to follow (enum with constructor data + a NULL-safe resolver, since the entity column is nullable and pre-migration rows map to `FREIE_EINGABE` per D-06):

```kotlin
package com.albuferax.domain.model

enum class DepotProfile(val id: String, val label: String, val riskPercent: Double) {
    KONSERVATIV("KONSERVATIV", "Konservatives Depot (2,0 %)", 2.0),
    SPEKULATIV("SPEKULATIV", "Spekulatives Depot (1,0 %)", 1.0),
    HOHES_RISIKO("HOHES_RISIKO", "Hohes-Risiko-Depot (0,5 %)", 0.5),
    FREIE_EINGABE("FREIE_EINGABE", "Freie Eingabe", 0.0);

    val isLocked: Boolean get() = this != FREIE_EINGABE

    companion object {
        val DEFAULT = SPEKULATIV  // D-03 first-launch default
        // NULL / unknown stored id -> Freie Eingabe (D-06)
        fun fromId(id: String?): DepotProfile =
            entries.firstOrNull { it.id == id } ?: FREIE_EINGABE
    }
}
```

Notes: store/read only `.id` (D-02). `label` and `riskPercent` are derived at render time. The German percent strings ("2,0 %" / "1,0 %" / "0,5 %") live here per D-02/REQUIREMENTS DEPOT-02. The `0.0` for `FREIE_EINGABE` matches the success-criterion "Freie Eingabe = 0,0".

---

### `ui/calculator/CalculatorUiState.kt` (state, transform)

**Analog:** self. Add two fields mirroring the existing flat-string style (`kurs`, `depotRisiko`, lines 8–22):

```kotlin
val depotProfile: DepotProfile = DepotProfile.DEFAULT,
val isRisikoLocked: Boolean = true,   // derived from depotProfile.isLocked
```

Keep `depotRisiko: String` as-is — the profile drives its value but the field stays a String for the existing locale-parse path.

---

### `ui/calculator/CalculatorScreen.kt` (component, request-response)

**Analog:** the file's own search-field dropdown (lines 109–151) and the standard `OutlinedTextField` blocks.

**Dropdown placement** — insert a new block between the Stop field (ends line 236) and the `Spacer` before Depotgröße (line 238), per CONTEXT (":219"→":241"). CONTEXT grants discretion to use Material 3 `ExposedDropdownMenuBox` (preferred for a selection field) over the `Box+DropdownMenu` search pattern. Either is acceptable; if using the existing pattern, copy the structure at lines 109–151:

```kotlin
// existing analog: search dropdown
Box {
    OutlinedTextField( value = ..., readOnly = true, ... )
    DropdownMenu(expanded = ..., onDismissRequest = { ... }) {
        items.forEach { DropdownMenuItem(text = { Text(...) }, onClick = { ... }) }
    }
}
```

For an exposed dropdown, label it "Depot", `readOnly = true`, list `DepotProfile.entries` rendering `.label`, and call `viewModel.onDepotProfileSelected(profile)` on click.

**Locked Depotrisiko field** (D-04) — modify the existing field at lines 259–272: add `enabled = !uiState.isRisikoLocked` (Material disabled = greyed). Leave `onValueChange`, `suffix`, `keyboardOptions` unchanged.

```kotlin
OutlinedTextField(
    value = uiState.depotRisiko,
    onValueChange = { viewModel.onDepotRisikoChanged(it) },
    label = { Text("Depotrisiko") },
    suffix = { Text("%") },
    enabled = !uiState.isRisikoLocked,   // <-- D-04
    ...
)
```

---

### `ui/calculator/CalculatorViewModel.kt` (viewmodel, event-driven + CRUD)

**Analog:** self.

**Init restore** (lines 41–53) — extend the existing `prefsFlow.first()` block to also restore the profile and reconstruct lock state (DEPOT-04). When no stored profile → `DepotProfile.DEFAULT` (Spekulativ, 1,0 %):

```kotlin
prefsManager.prefsFlow.first().let { prefs ->
    val profile = prefs.depotProfile            // DepotProfile, NULL-safe via fromId in manager
    _uiState.update {
        it.copy(
            depotGroesse = prefs.depotSize.toPlainString(),
            depotRisiko = if (profile.isLocked) profile.riskPercent.toPlainString()
                          else prefs.riskPercent.toPlainString(),
            depotProfile = profile,
            isRisikoLocked = profile.isLocked
        )
    }
    recalculate()
}
```

**New handler** `onDepotProfileSelected(...)` — model on `onDepotRisikoChanged` (lines 77–81): mutate state → `recalculate()` → `persistPrefs()`:

```kotlin
fun onDepotProfileSelected(profile: DepotProfile) {
    _uiState.update { state ->
        state.copy(
            depotProfile = profile,
            isRisikoLocked = profile.isLocked,
            depotRisiko = if (profile.isLocked) profile.riskPercent.toPlainString()
                          else state.depotRisiko
        )
    }
    recalculate()
    persistPrefs()
}
```

**persistPrefs** (lines 207–214) — extend `UserPrefs(...)` construction to include the active profile id.

**Save path** (`saveCurrentCalculation` lines 93–102) — pass the active profile to the repository so it lands in the new column (see repository assignment).

---

### `data/local/prefs/UserPreferencesManager.kt` (DataStore, CRUD)

**Analog:** self. Add a `stringPreferencesKey` following the `DEPOT_SIZE`/`RISK_PERCENT` pattern (lines 22–25), read it NULL-safe in `prefsFlow` (lines 27–32), write it in `save()` (lines 34–39). Import `androidx.datastore.preferences.core.stringPreferencesKey`.

```kotlin
private object Keys {
    val DEPOT_SIZE = doublePreferencesKey("depot_size")
    val RISK_PERCENT = doublePreferencesKey("risk_percent")
    val DEPOT_PROFILE = stringPreferencesKey("depot_profile")  // <-- new
}

override val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
    UserPrefs(
        depotSize = prefs[Keys.DEPOT_SIZE] ?: 0.0,
        riskPercent = prefs[Keys.RISK_PERCENT] ?: 1.0,
        depotProfile = DepotProfile.fromId(prefs[Keys.DEPOT_PROFILE])  // NULL -> DEFAULT/FREIE per resolver
    )
}
```

Note (D-03 nuance): a missing key should resolve to `DepotProfile.DEFAULT` (SPEKULATIV) on first launch. Either give `fromId(null)` a DEFAULT branch, or read `prefs[Keys.DEPOT_PROFILE]?.let { DepotProfile.fromId(it) } ?: DepotProfile.DEFAULT`. The planner should make first-launch → SPEKULATIV explicit and distinct from a saved `FREIE_EINGABE`. `save()` writes `prefs[Keys.DEPOT_PROFILE] = userPrefs.depotProfile.id`.

`IUserPreferencesManager.kt` needs no signature change (returns `UserPrefs`).

---

### `domain/model/UserPrefs.kt` (model)

**Analog:** self. Add one field:

```kotlin
data class UserPrefs(
    val depotSize: Double = 0.0,
    val riskPercent: Double = 1.0,
    val depotProfile: DepotProfile = DepotProfile.DEFAULT
)
```

---

### `data/local/db/AppDatabase.kt` (Room config, migration)

**Analog:** `MIGRATION_1_2` (lines 17–22). Mirror it exactly — plain `ALTER TABLE ADD COLUMN`, nullable, no destructive migration (per Established Patterns). Bump `version = 2` → `3` (line 10).

```kotlin
@Database(entities = [SavedCalculationEntity::class], version = 3, exportSchema = true)
...
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE saved_calculations ADD COLUMN depotProfile TEXT")
    }
}
```

Column is nullable TEXT → existing rows stay NULL (D-06: history not rewritten).

---

### `data/local/db/SavedCalculationEntity.kt` (entity + mappers, CRUD)

**Analog:** the `symbol: String? = null` column (line 21) and its threading through `toEntity` (lines 34–50).

Add column:
```kotlin
val depotProfile: String? = null,   // stores DepotProfile.id; NULL = pre-migration row -> "Freie Eingabe" at render
```

Extend `toEntity(...)` (line 34) with a `depotProfile: String? = null` param, set on the entity — mirror exactly how `symbol`/`priceTimestamp` flow through (lines 37–49). `toDomain()` (line 26) needs no change unless the planner chooses to surface the profile there.

---

### Repository chain: `SavedCalculationDao` / `ICalculationRepository.kt` / `CalculationRepository.kt` (CRUD)

**Analog:** the existing `saveCalculation(name, input, result, symbol)` signature (`ICalculationRepository.kt:10`, impl `CalculationRepository.kt:23–28`). Add a `depotProfile: String? = null` parameter alongside `symbol`, passed into `result.toEntity(...)`. DAO `insert`/`update` are unchanged (operate on the whole entity). `DetailViewModel.saveEdits` uses `existingEntity.copy(...)` (lines 165–176) which auto-preserves the profile — no change needed there for the read-only-label decision (Claude's Discretion: editing risk does not re-classify).

---

### `ui/detail/DetailViewModel.kt` + `ui/detail/DetailScreen.kt` (read-only display, request-response)

**Analog:** the `init` mapping of entity→`DetailUiState` (lines 79–91) and the Eingaben Card (`DetailScreen.kt` lines 132–230).

**DetailViewModel** — add `val depotProfileLabel: String` (or `DepotProfile`) to `DetailUiState` (lines 26–41), populated in `init` (line 79) via `DepotProfile.fromId(entity.depotProfile).label` (NULL → "Freie Eingabe", D-06). Do **not** recompute it from the editable risk field (Claude's Discretion: label reflects save-time profile, no re-classification on edit).

**DetailScreen** — add a read-only label at the **top** of the Eingaben card's inner `Column` (after line 138, above the "Eingaben" title / symbol rows per D-05). Reuse existing typography; this is a header-like `Text`, not a `DetailRow` and not a dropdown:

```kotlin
Column(modifier = Modifier.padding(16.dp)) {
    Text(
        uiState.depotProfileLabel,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSecondaryContainer
    )
    Spacer(Modifier.height(8.dp))
    Text("Eingaben", ...)   // existing
    ...
}
```

The Depotrisiko field in detail (lines 220–228) stays fully editable — no `enabled = false` here (Phase 5 behavior preserved).

## Shared Patterns

### Stable-identifier persistence (D-02)
**Source:** new `domain/model/DepotProfile.kt` (`id`, `fromId`)
**Apply to:** `UserPreferencesManager` (DataStore string key), `SavedCalculationEntity.depotProfile` column, both ViewModels. Always store/read `.id`; derive `.label`/`.riskPercent` at render time.

### Room nullable-column migration
**Source:** `AppDatabase.MIGRATION_1_2` (lines 17–22) + DI registration `AppModule:27`
**Apply to:** `MIGRATION_2_3` and `.addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)` in `AppModule`. Never `fallbackToDestructiveMigration()`.

### German decimal formatting/parsing
**Source:** `CalculatorViewModel.toPlainString()` (line 25) + `parseLocaleDouble` (lines 185–186); `DetailViewModel` uses `.replace('.', ',')`/`.replace(',', '.')`.
**Apply to:** rendering preset percent values (2,0 / 1,0 / 0,5) into `depotRisiko` and parsing them back.

### MVVM state extension
**Source:** `HiltViewModel + MutableStateFlow<UiState> + collectAsStateWithLifecycle()` (all VMs/screens)
**Apply to:** new `depotProfile`/`isRisikoLocked` fields and `onDepotProfileSelected` handler — same `_uiState.update { it.copy(...) }` style.

## No Analog Found

None. Every file has an exact or close in-repo analog.

## DI Registration Reminder

`di/AppModule.kt:27` — update `.addMigrations(AppDatabase.MIGRATION_1_2)` to also include `MIGRATION_2_3`. This is the single most easily-missed change (the DB version bump alone will crash at runtime without the registered migration).

## Metadata

**Analog search scope:** `app/src/main/java/com/albuferax/{domain/model, ui/calculator, ui/detail, data/local/db, data/local/prefs, data/repository, di}`
**Files scanned:** 12 source files read in full (all ≤ 365 lines, single-pass)
**Pattern extraction date:** 2026-06-02
