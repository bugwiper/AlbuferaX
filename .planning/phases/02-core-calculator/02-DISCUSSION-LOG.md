# Phase 2: Core Calculator - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-05-25
**Phase:** 02-core-calculator
**Areas discussed:** Results layout, Input field design

---

## Results layout

| Option | Description | Selected |
|--------|-------------|----------|
| Sticky result card | Card always visible below inputs, updates live with every keystroke | ✓ |
| Fixed bottom bar | Results pinned to bottom, inputs scroll independently | |
| Inline below inputs | Results visible only when scrolled down | |

**Positioning (inputs vs card):**

| Option | Description | Selected |
|--------|-------------|----------|
| Inputs top, card bottom | Natural reading order | ✓ |
| Card top, inputs below | Card always at top, inputs scroll beneath | |

**Card content:**

| Option | Description | Selected |
|--------|-------------|----------|
| All 3 equally | Shares, risk amount, position value shown with equal prominence | ✓ |
| Shares big, rest small | Share count large, other values smaller | |
| Shares only | Other values hidden behind a tap | |

**Invalid/incomplete state:**

| Option | Description | Selected |
|--------|-------------|----------|
| Placeholder dashes | Show "—" in result fields | |
| Empty / greyed out | Card greyed out, nothing shown | ✓ |
| Hidden until valid | Card hidden, slides in on valid input | |

---

## Input field design

**Field order:**

| Option | Description | Selected |
|--------|-------------|----------|
| Kurs → Stop → Depot → Risiko | Trade inputs first, portfolio settings last | ✓ |
| Depot → Risiko → Kurs → Stop | Pre-filled settings first | |
| No strong preference | — | |

**Language:**

| Option | Description | Selected |
|--------|-------------|----------|
| German | Kurs, Stop, Depotgröße, Depotrisiko | ✓ |
| English | Entry, Stop, Account Size, Risk % | |
| Mixed | — | |

**Unit suffixes:**

| Option | Description | Selected |
|--------|-------------|----------|
| Unit suffix on fields | € or % shown inside/next to each field | ✓ |
| Units in label only | Units only in the label text | |
| No units | — | |

**Visual grouping:**

| Option | Description | Selected |
|--------|-------------|----------|
| Two groups / cards | Trade vs portfolio visually separated | |
| Single flat list | All 4 fields in one unbroken list | ✓ |
| Section headers only | Text separators, no card containers | |

---

## the agent's Discretion

- Exact validation error message wording
- Whether validation triggers per-keystroke or on focus-loss
- Keyboard IME action (Next between fields, Done on last)
- Result card greyed-out animation/style
- Typography and spacing inside result card

## Deferred Ideas

None raised during discussion.
