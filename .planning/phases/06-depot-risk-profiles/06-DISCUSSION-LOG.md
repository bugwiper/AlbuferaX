# Phase 6: Depot Risk Profiles - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-02
**Phase:** 6-depot-risk-profiles
**Areas discussed:** First-launch default, Locked field look, Detail label + old data

---

## Gray Area Selection

The ROADMAP success criteria + REQUIREMENTS (DEPOT-01…05) + STATE.md already lock the
profile set, values, dropdown position, lock/free behavior, DataStore persistence, and
Room v2→v3 migration. Four remaining gaps were offered; user selected three to discuss.

| Offered area | Discussed |
|--------------|-----------|
| First-launch default | ✓ |
| Locked field look | ✓ |
| Detail label + old data | ✓ |
| Detail edit interaction | (left to agent discretion) |

---

## First-launch default

| Option | Description | Selected |
|--------|-------------|----------|
| Freie Eingabe | Unlocked, pre-filled from existing DataStore risk (1,0 %). Matches today's behavior. | |
| Konservativ (2,0 %) | Locked at 2,0 %; nudges toward defined risk profile. | |
| Spekulativ (1,0 %) | Locked at 1,0 % — equals today's DataStore default risk. | ✓ |

**User's choice:** Spekulativ (1,0 %)
**Notes:** Preserves the current effective default risk of 1,0 % while expressing it as a defined, locked preset.

---

## Locked field look

| Option | Description | Selected |
|--------|-------------|----------|
| readOnly + lock icon | Normal colors, readOnly, lock icon in trailing slot. High-contrast value. | |
| Disabled (greyed out) | Standard Material `enabled = false`. Strongest locked signal; lower-contrast value. | ✓ |
| readOnly + helper text | readOnly, supportingText "Durch Depot-Profil gesetzt". | |

**User's choice:** Disabled (greyed out)
**Notes:** Wants the locked state to be unmistakable; accepts lower-contrast number as the trade-off.

---

## Detail label + old data

### Label placement

| Option | Description | Selected |
|--------|-------------|----------|
| Row above Depotrisiko | Read-only row just above the risk field. | |
| Top of Eingaben card | First line of the Eingaben card, header-like label. | ✓ |
| Chip near title | SuggestionChip/Surface badge near the symbol row. | |

**User's choice:** Top of Eingaben card

### Old / NULL data display

| Option | Description | Selected |
|--------|-------------|----------|
| Show nothing | Omit the Depot row when no profile stored (mirror symbol row hiding). | |
| Show 'Freie Eingabe' | Treat NULL as 'Freie Eingabe'; every calculation shows a Depot row. | ✓ |
| Show '—' | Always show a Depot row with '—' when none stored. | |

**User's choice:** Show 'Freie Eingabe'
**Notes:** Migration keeps the column NULL for existing rows (history not rewritten); UI maps NULL → "Freie Eingabe" at render time. New "Freie Eingabe" saves store the explicit identifier.

---

## Claude's Discretion

- **Detail-edit interaction** — user opted to leave this to agent discretion. Decided: the read-only profile label reflects the profile stored at save time and does not re-classify when the still-editable Depotrisiko field is edited in the detail view. No lock behavior introduced in detail.
- Dropdown widget choice (`ExposedDropdownMenuBox` vs `Box + DropdownMenu`).
- Domain modeling of the profile set (enum vs sealed class; where label/percent mapping lives).
- Exact dropdown label strings (per DEPOT-02 wording) and German percent formatting.
- DataStore key naming for the new profile preference.

## Deferred Ideas

None — discussion stayed within phase scope.
