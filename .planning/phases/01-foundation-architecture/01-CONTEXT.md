# Phase 1: Foundation & Architecture - Context

**Gathered:** 2026-05-25
**Status:** Ready for planning

<domain>
## Phase Boundary

Set up the Android project from scratch so it compiles and runs with all architectural layers in place: domain models, `CalculationStrategy` interface + `PositionSizingStrategy` implementation, Hilt DI wiring, Room database stub, and DataStore preferences stub. Every subsequent phase builds on this testable, extensible base. UI work, calculator logic, and persistence logic are NOT part of this phase — only the skeletons and wiring are.

</domain>

<decisions>
## Implementation Decisions

### Package Structure
- **D-01:** Feature-based package organization: `com.albuferax.calculator`, `com.albuferax.history`, `com.albuferax.settings` (plus `com.albuferax.domain` for shared domain objects and `com.albuferax.data` for Room/DataStore infrastructure)
- **D-02:** Single module (`app`). No multi-module setup — app is small enough that one module is simpler and faster to build

### the agent's Discretion
- Domain model field names and exact Kotlin data class shape for `Calculation` entity
- Hilt component scoping decisions (which scope for DB, DAO, repository)
- Whether to include a bare-bones `MainActivity` + Compose `NavHost` skeleton or leave UI wiring for Phase 2
- Unit test baseline setup (JUnit, Hilt test rules)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Architecture constraints
- `.planning/REQUIREMENTS.md` §Architecture — ARCH-01: Strategy interface requirement
- `.planning/research/STACK.md` — Full recommended tech stack with versions (Kotlin 2.3.21, AGP 8.x, Compose BOM 2026.05.01, Room 2.8.4, Hilt 2.55, KSP 2.3.21-1.0.31, DataStore 1.1.4, etc.)
- `.planning/research/ARCHITECTURE.md` — Architectural decisions and patterns for this project

### Project context
- `.planning/PROJECT.md` — Core value, constraints, out-of-scope items
- `.planning/ROADMAP.md` §Phase 1 — Success criteria (4 specific criteria this phase must meet)

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- None — greenfield project, no existing code

### Established Patterns
- None yet — this phase establishes the patterns all future phases follow

### Integration Points
- Phase 2 will inject `CalculationStrategy` into `CalculatorViewModel` — the interface contract defined here must be clean enough to accept injection without ViewModel changes
- Phase 3 will use `CalculationRepository` to persist and load `Calculation` entities — Room entity schema defined here becomes the contract

</code_context>

<specifics>
## Specific Ideas

No specific requirements — open to standard approaches within the locked stack (see STACK.md).

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 01-foundation-architecture*
*Context gathered: 2026-05-25*
