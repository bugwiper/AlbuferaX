package com.albuferax.domain.model

/**
 * Single source of truth for depot risk profiles (D-01, D-02).
 *
 * Each profile owns the stable [id] persisted by DataStore / Room, the exact German [label]
 * shown in the UI, and the [riskPercent] applied to the risk field. Downstream layers persist
 * and read only [id]; [label] and [riskPercent] are always derived here, so localized wording
 * or percentage changes live in exactly one place and never corrupt stored data.
 */
enum class DepotProfile(
    val id: String,
    val label: String,
    val riskPercent: Double,
) {
    KONSERVATIV("KONSERVATIV", "Konservatives Depot (2,0 %)", 2.0),
    SPEKULATIV("SPEKULATIV", "Spekulatives Depot (1,0 %)", 1.0),
    HOHES_RISIKO("HOHES_RISIKO", "Hohes-Risiko-Depot (0,5 %)", 0.5),
    FREIE_EINGABE("FREIE_EINGABE", "Freie Eingabe", 0.0);

    /** All presets lock the risk field; only [FREIE_EINGABE] leaves it editable. */
    val isLocked: Boolean get() = this != FREIE_EINGABE

    companion object {
        /** First-launch default before any selection is persisted (D-03). */
        val DEFAULT = SPEKULATIV

        /**
         * Resolves a stored profile id. Total by design: any NULL or unknown id
         * deterministically degrades to [FREIE_EINGABE] (D-06, threat T-06-01).
         */
        fun fromId(id: String?): DepotProfile = entries.firstOrNull { it.id == id } ?: FREIE_EINGABE
    }
}
