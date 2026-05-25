# Architecture Research

**Domain:** Android local-persistence calculator app (Kotlin, MVVM, Room)
**Researched:** 2026-05-25
**Confidence:** HIGH — Google's official Android Architecture Guide is stable and well-documented; patterns below are canonical.

## Standard Architecture

### System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                       UI LAYER                               │
│  ┌──────────────────────┐  ┌──────────────────────────────┐  │
│  │  CalculatorFragment  │  │    SavedCalculationsFragment │  │
│  │  + CalculatorVM      │  │    + SavedCalculationsVM     │  │
│  └──────────┬───────────┘  └──────────────┬───────────────┘  │
├─────────────┼─────────────────────────────┼────────────────-─┤
│             │        DOMAIN LAYER          │                  │
│  ┌──────────▼──────────────────────────────▼──────────────┐  │
│  │  CalculationStrategy (interface)                        │  │
│  │    PositionSizingStrategy  |  [Future strategies...]    │  │
│  │  StrategyRegistry          |  CalculationResult model   │  │
│  └──────────────────────────┬──────────────────────────────┘  │
├─────────────────────────────┼───────────────────────────────-─┤
│                             │    DATA LAYER                    │
│  ┌──────────────────────────▼──────────────────────────────┐  │
│  │  CalculationRepository                                   │  │
│  ├───────────────────────────────────────────────────────-─┤  │
│  │  Room DB                      │  SharedPreferences       │  │
│  │  SavedCalculationDao          │  UserPreferencesManager  │  │
│  │  SavedCalculationEntity       │  (depot size, risk %)    │  │
│  └─────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────-─┘
```

### Component Responsibilities

| Component | Responsibility | Typical Implementation |
|-----------|----------------|------------------------|
| `CalculatorFragment` | User input fields, result display, save/share actions | Fragment + ViewBinding |
| `CalculatorViewModel` | Input state, triggers calculation, calls repository to save | `ViewModel` + `StateFlow` |
| `SavedCalculationsFragment` | List of saved calculations, delete, share | Fragment + RecyclerView |
| `SavedCalculationsViewModel` | Exposes saved list, handles delete | `ViewModel` + `LiveData<List<>>` |
| `CalculationStrategy` (interface) | Contract for any calculation method | Kotlin interface |
| `PositionSizingStrategy` | Implements `Risiko / Delta = Anteile` formula | Implements `CalculationStrategy` |
| `StrategyRegistry` | Holds all registered strategies, selectable by ID | Singleton / object |
| `CalculationRepository` | Single data access point — Room + SharedPrefs | Class injected into VMs |
| `SavedCalculationDao` | CRUD for saved calculations | Room `@Dao` |
| `AppDatabase` | Room database declaration | Room `@Database` |
| `UserPreferencesManager` | Persists last-used depot size + risk % | `DataStore<Preferences>` or `SharedPreferences` |

## Recommended Project Structure

```
app/src/main/java/com/example/albuferax/
├── ui/
│   ├── calculator/
│   │   ├── CalculatorFragment.kt          # Input form + result
│   │   └── CalculatorViewModel.kt         # State + calculation trigger
│   ├── saved/
│   │   ├── SavedCalculationsFragment.kt   # List of saved entries
│   │   ├── SavedCalculationsViewModel.kt
│   │   └── SavedCalculationAdapter.kt     # RecyclerView adapter
│   └── MainActivity.kt                    # Single-activity host + NavComponent
├── domain/
│   ├── model/
│   │   ├── CalculationInput.kt            # Input data class
│   │   └── CalculationResult.kt           # Result data class (inputs + result + name)
│   ├── strategy/
│   │   ├── CalculationStrategy.kt         # Interface (extensibility point)
│   │   ├── PositionSizingStrategy.kt      # Risiko / Delta = Anteile
│   │   └── StrategyRegistry.kt            # Registry of all available strategies
│   └── usecase/                           # Optional, add if VMs become complex
│       └── CalculatePositionUseCase.kt
├── data/
│   ├── local/
│   │   ├── db/
│   │   │   ├── AppDatabase.kt
│   │   │   ├── SavedCalculationDao.kt
│   │   │   └── SavedCalculationEntity.kt  # Room entity (maps to domain model)
│   │   └── prefs/
│   │       └── UserPreferencesManager.kt  # Last-used depot + risk %
│   └── repository/
│       └── CalculationRepository.kt       # Combines DAO + Prefs, maps entities
└── AlbuferaXApp.kt                        # Application class (optional, for DI init)
```

### Structure Rationale

- **`domain/strategy/`:** The primary extensibility axis. Adding a new calculation = create one new class implementing `CalculationStrategy` and register it in `StrategyRegistry`. UI and data layer require zero changes.
- **`data/repository/`:** ViewModels never touch Room or SharedPreferences directly — Repository is the single boundary. Makes testing and future changes easy.
- **`ui/` per screen:** Each screen owns its Fragment + ViewModel pair. Keeps concerns local.
- **Single Activity + Navigation Component:** Android best practice for fragment-based apps. Navigation graph handles back stack, deep links, and transitions cleanly.

## Architectural Patterns

### Pattern 1: Strategy Pattern for Calculation Methods

**What:** Define a `CalculationStrategy` interface. Each calculation method (now: Position Sizing; future: Kelly Criterion, ATR-based sizing, etc.) is a separate class implementing this interface. A `StrategyRegistry` maps strategy IDs to instances.

**When to use:** Always — mandated by the requirement "Architektur ermöglicht einfaches Hinzufügen weiterer Berechnungsmethoden."

**Trade-offs:** Tiny upfront overhead; pays off the moment a second strategy is added. For a single strategy it is slightly over-engineered, but the project explicitly requires it.

**Example:**
```kotlin
// domain/strategy/CalculationStrategy.kt
interface CalculationStrategy {
    val id: String
    val displayName: String
    fun calculate(inputs: CalculationInput): CalculationResult
}

// domain/strategy/PositionSizingStrategy.kt
class PositionSizingStrategy : CalculationStrategy {
    override val id = "position_sizing_v1"
    override val displayName = "Position Sizing (Risiko / Delta)"

    override fun calculate(inputs: CalculationInput): CalculationResult {
        val riskAmount = inputs.depotSize * (inputs.riskPercent / 100.0)
        val delta = inputs.currentPrice - inputs.stopPrice
        require(delta > 0) { "Stop muss unter aktuellem Kurs liegen" }
        val shares = riskAmount / delta
        return CalculationResult(
            strategyId = id,
            inputs = inputs,
            shares = shares,
            riskAmount = riskAmount
        )
    }
}

// domain/strategy/StrategyRegistry.kt
object StrategyRegistry {
    private val strategies: Map<String, CalculationStrategy> = mapOf(
        "position_sizing_v1" to PositionSizingStrategy()
        // Future: "kelly_criterion_v1" to KellyCriterionStrategy()
    )
    fun get(id: String): CalculationStrategy = strategies[id]
        ?: error("Unknown strategy: $id")
    fun all(): List<CalculationStrategy> = strategies.values.toList()
}
```

### Pattern 2: MVVM with StateFlow (ViewModel + UI)

**What:** Google's recommended pattern for Android. ViewModel holds UI state as `StateFlow` (or `LiveData`). Fragment observes and renders. No business logic in Fragment.

**When to use:** Always for Android apps with any non-trivial state.

**Trade-offs:** Slight boilerplate. Survives configuration changes (rotation) for free.

**Example:**
```kotlin
// ui/calculator/CalculatorViewModel.kt
class CalculatorViewModel(
    private val repository: CalculationRepository
) : ViewModel() {

    private val _result = MutableStateFlow<CalculationResult?>(null)
    val result: StateFlow<CalculationResult?> = _result.asStateFlow()

    val lastPrefs: StateFlow<UserPrefs> = repository.getUserPrefs()
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPrefs())

    fun calculate(inputs: CalculationInput) {
        val strategy = StrategyRegistry.get("position_sizing_v1")
        _result.value = strategy.calculate(inputs)
    }

    fun saveResult(name: String) {
        val r = _result.value ?: return
        viewModelScope.launch { repository.saveCalculation(name, r) }
    }
}
```

### Pattern 3: Repository Pattern (Data Access)

**What:** All data operations go through a single `CalculationRepository`. ViewModels don't know whether data comes from Room or SharedPreferences/DataStore.

**When to use:** Any app with persistence. Essential here because we have two storage mechanisms (Room for saved calculations, SharedPreferences/DataStore for last-used settings).

**Trade-offs:** One extra layer. Worth it: makes swapping storage trivial, enables unit testing with a fake repository.

**Example:**
```kotlin
class CalculationRepository(
    private val dao: SavedCalculationDao,
    private val prefs: UserPreferencesManager
) {
    fun getAllSaved(): Flow<List<CalculationResult>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun saveCalculation(name: String, result: CalculationResult) =
        dao.insert(result.toEntity(name))

    suspend fun delete(id: Long) = dao.deleteById(id)

    fun getUserPrefs(): Flow<UserPrefs> = prefs.prefsFlow
    suspend fun saveUserPrefs(prefs: UserPrefs) = this.prefs.save(prefs)
}
```

## Data Flow

### Calculation Flow

```
User fills form (price, stop, depot, risk%)
    ↓
CalculatorFragment collects inputs → calls CalculatorViewModel.calculate()
    ↓
CalculatorViewModel → StrategyRegistry.get(id) → strategy.calculate(inputs)
    ↓
CalculationResult emitted via StateFlow
    ↓
CalculatorFragment observes StateFlow → renders result (shares, risk amount)
```

### Save Flow

```
User taps "Save" → enters name → confirms
    ↓
CalculatorViewModel.saveResult(name)
    ↓
CalculationRepository.saveCalculation(name, result)
    ↓
SavedCalculationDao.insert(entity)   ←→   Room DB
```

### Load + Share Flow

```
SavedCalculationsFragment shown
    ↓
SavedCalculationsViewModel observes repository.getAllSaved() (Flow<List<>>)
    ↓
RecyclerView renders list
    ↓
User taps Share → ViewModel formats text → Fragment fires Android ShareSheet Intent
```

### Preferences Restore Flow

```
App launch / CalculatorFragment created
    ↓
CalculatorViewModel.lastPrefs (StateFlow) populated from Repository
    ↓
CalculatorFragment observes → pre-fills depot size + risk % fields
    ↓
User changes depot/risk → ViewModel.saveUserPrefs() called on change
```

### State Management

```
UI State (CalculatorViewModel)
    currentInputs: CalculationInput   ← bound two-way to form fields
    result: StateFlow<Result?>         ← rendered in result card
    lastPrefs: StateFlow<UserPrefs>    ← auto-fills depot + risk on load
```

## Build Order

Build bottom-up (no dependency cycles):

| Step | What to Build | Depends On |
|------|---------------|------------|
| 1 | Domain models (`CalculationInput`, `CalculationResult`, `UserPrefs`) | Nothing |
| 2 | `CalculationStrategy` interface + `PositionSizingStrategy` | Domain models |
| 3 | `StrategyRegistry` | Strategy classes |
| 4 | Room entities + DAO + `AppDatabase` | Domain models (for mapping) |
| 5 | `UserPreferencesManager` (DataStore/SharedPrefs) | Nothing |
| 6 | `CalculationRepository` | DAO + PrefsManager + domain models |
| 7 | `CalculatorViewModel` | Repository + StrategyRegistry |
| 8 | `SavedCalculationsViewModel` | Repository |
| 9 | UI fragments + layouts | ViewModels |
| 10 | Navigation graph + `MainActivity` | Fragments |

**Rationale:** Domain layer and strategies first — they have no Android dependencies and can be unit-tested immediately. Data layer next. UI last — this minimizes integration friction and makes each layer testable in isolation.

## Anti-Patterns

### Anti-Pattern 1: Business Logic in Fragment/Activity

**What people do:** Put `shares = depot * risk / 100 / (price - stop)` directly in an `onClick` handler in the Fragment.

**Why it's wrong:** Logic is untestable, duplicated when adding a second screen, and lost on rotation if not carefully managed.

**Do this instead:** All calculation logic lives in a `CalculationStrategy` class; ViewModel orchestrates it; Fragment only renders.

### Anti-Pattern 2: Direct Room Access in ViewModel

**What people do:** Inject the `SavedCalculationDao` directly into the ViewModel.

**Why it's wrong:** ViewModel becomes tightly coupled to Room. Can't swap storage, can't mock in tests, breaks separation of concerns.

**Do this instead:** Always inject `CalculationRepository` into ViewModels. Repository owns the DAO.

### Anti-Pattern 3: Storing Domain Objects Directly in Room

**What people do:** Annotate `CalculationResult` with `@Entity` and use it directly as both domain model and DB entity.

**Why it's wrong:** Domain model and DB schema change for different reasons. Coupling them forces DB migrations on every domain refactor.

**Do this instead:** Separate `SavedCalculationEntity` (Room-annotated) from `CalculationResult` (domain). Repository maps between them.

### Anti-Pattern 4: Hardcoding the Strategy Instead of Using the Registry

**What people do:** `val shares = depot * risk / 100 / delta` inline in the ViewModel, skipping the strategy interface entirely because "there's only one formula now."

**Why it's wrong:** Adding a second method later requires touching ViewModel, UI, and DB — the exact problem the Strategy pattern prevents.

**Do this instead:** Route all calculations through `StrategyRegistry.get(id).calculate(inputs)` from day one. The overhead is one interface and one registry entry.

## Integration Points

### External Services

| Service | Integration Pattern | Notes |
|---------|---------------------|-------|
| Android ShareSheet | `Intent.ACTION_SEND` with `type = "text/plain"` | Format the saved calculation as a human-readable string in ViewModel; Fragment fires intent |

### Internal Boundaries

| Boundary | Communication | Notes |
|----------|---------------|-------|
| Fragment ↔ ViewModel | `StateFlow` / `LiveData` + suspend functions | Never pass Android context into ViewModel |
| ViewModel ↔ Repository | Suspend functions + `Flow<>` | Repository exposes Flows; ViewModel collects in `viewModelScope` |
| Repository ↔ Room | `@Dao` suspend functions + `Flow<List<>>` | Room emits new list automatically on insert/delete |
| Repository ↔ Prefs | `Flow<UserPrefs>` + suspend save | Use Jetpack DataStore (preferred over legacy SharedPreferences for Flow support) |
| Domain ↔ Data | Mapper functions (`entity.toDomain()`, `result.toEntity()`) | Keep in `data/` layer; domain layer must not import Room |

## Scaling Considerations

This is a single-user local app — "scaling" means feature extensibility, not load.

| Scale | Architecture Adjustments |
|-------|--------------------------|
| 1 calculation method | Current structure with `StrategyRegistry` singleton — sufficient |
| 2–5 calculation methods | Add `CalculationMethodSelectorFragment` or spinner in UI; each strategy is a new file in `domain/strategy/` |
| 5+ methods with complex inputs | Consider per-strategy input schema (each strategy declares its `requiredInputs(): List<InputField>`); UI renders fields dynamically |
| Export / backup feature | Add `ExportRepository` alongside `CalculationRepository`; Room supports database export natively |

## Sources

- Google Android Architecture Guide (developer.android.com/topic/architecture) — HIGH confidence (canonical)
- Android Room persistence library documentation — HIGH confidence (official)
- Jetpack DataStore documentation — HIGH confidence (official, preferred over SharedPreferences)
- Strategy pattern in Android: well-established pattern, training data HIGH confidence for this application
- Navigation Component (single-activity): Google recommendation since 2018, stable

---
*Architecture research for: Android position-sizing calculator (AlbuferaX)*
*Researched: 2026-05-25*
