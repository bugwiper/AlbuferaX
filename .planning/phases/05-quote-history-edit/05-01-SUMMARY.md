---
plan: 05-01
phase: 05-quote-history-edit
status: complete
completed: 2026-05-28
---

# Plan 05-01 Summary: Data Layer + DetailViewModel Edit Support

## What Was Built

Extended the data layer and `DetailViewModel` to support inline editing, save, and price refresh of saved calculations.

## Key Files

### Created / Modified
- `app/src/main/java/com/albuferax/data/local/db/SavedCalculationDao.kt` — added `@Update suspend fun update(entity)` 
- `app/src/main/java/com/albuferax/data/repository/ICalculationRepository.kt` — added `suspend fun update(entity: SavedCalculationEntity)`
- `app/src/main/java/com/albuferax/data/repository/CalculationRepository.kt` — implemented `update()` delegating to DAO
- `app/src/main/java/com/albuferax/ui/detail/DetailViewModel.kt` — full rewrite with `DetailUiState`, all mutators, `saveEdits()`, `refreshPrice()`

## Decisions

- `nowMs: () -> Long` extracted as internal property (not constructor param) to avoid Hilt binding error for `Function0<Long>`
- `DetailUiState` defined in the same file as `DetailViewModel` for cohesion
- Numbers initialised from entity using `toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ',')` for clean German decimal display

## Self-Check: PASSED
