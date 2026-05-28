# Plan 04-03 Summary

## Status: COMPLETE (pending human verify)

## What was built
- `SavedCalculationEntity` — added `symbol: String?` and `priceTimestamp: Long?` columns
- `AppDatabase` — version 2, proper MIGRATION_1_2 (no destructive migration)
- `AppModule` — uses `.addMigrations(MIGRATION_1_2)`
- `ICalculationRepository` / `CalculationRepository` — saveCalculation accepts and persists symbol
- `CalculatorViewModel` — passes linkedSymbol to saveCalculation
- `CalculatorScreen` — search field above Kurs, dropdown, status badge, refresh button

## Build result
BUILD SUCCESSFUL

## Human verify
Pending — install with `.\gradlew :app:installDebug` and test 7 scenarios from 04-03-PLAN.md
