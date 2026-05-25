---
plan: 01-02
phase: 01-foundation-architecture
status: complete
completed: 2026-05-25
---

## Summary

Built the pure-Kotlin domain layer with TDD: 6 source files + 1 test file, 5/5 tests green.

## Files Created

- `app/src/main/java/com/albuferax/domain/model/CalculationInput.kt` — data class (currentPrice, stopPrice, depotSize, riskPercent)
- `app/src/main/java/com/albuferax/domain/model/CalculationResult.kt` — sealed class with Success(shares, riskAmount, positionValue) and Error(message)
- `app/src/main/java/com/albuferax/domain/model/UserPrefs.kt` — data class (depotSize=0.0, riskPercent=1.0)
- `app/src/main/java/com/albuferax/domain/strategy/CalculationStrategy.kt` — interface (id, displayName, calculate)
- `app/src/main/java/com/albuferax/domain/strategy/PositionSizingStrategy.kt` — first strategy implementation
- `app/src/main/java/com/albuferax/domain/strategy/StrategyRegistry.kt` — singleton registry
- `app/src/test/java/com/albuferax/domain/strategy/PositionSizingStrategyTest.kt` — 5 unit tests

## Test Results

```
com.albuferax.domain.strategy.PositionSizingStrategyTest: tests=5 failures=0
```

| Test | Result |
|------|--------|
| calculate correct result returns success | ✓ |
| calculate stop above price returns error | ✓ |
| calculate stop equal to price returns error | ✓ |
| calculate zero depot returns zero shares | ✓ |
| strategy registry returns position sizing strategy | ✓ |

## Formula Verified

`shares = (depotSize * riskPercent / 100) / (currentPrice - stopPrice)`

Example: depotSize=10000, riskPercent=1.0, currentPrice=52.0, stopPrice=50.0
→ riskAmount = 100.0, shares = 50.0, positionValue = 2600.0 ✓

## Confirmation

- Domain package has **zero Android imports** ✓
- `CalculationResult` is a sealed class ✓
- Adding a second strategy requires only: new class file + one line in `StrategyRegistry` map ✓

## Self-Check: PASSED
