package com.albuferax.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DepotProfileTest {

    @Test
    fun `KONSERVATIV maps to exact label and percent`() {
        assertEquals("Konservatives Depot (2,0 %)", DepotProfile.KONSERVATIV.label)
        assertEquals(2.0, DepotProfile.KONSERVATIV.riskPercent, 0.0)
    }

    @Test
    fun `SPEKULATIV maps to exact label and percent`() {
        assertEquals("Spekulatives Depot (1,0 %)", DepotProfile.SPEKULATIV.label)
        assertEquals(1.0, DepotProfile.SPEKULATIV.riskPercent, 0.0)
    }

    @Test
    fun `HOHES_RISIKO maps to exact label and percent`() {
        assertEquals("Hohes-Risiko-Depot (0,5 %)", DepotProfile.HOHES_RISIKO.label)
        assertEquals(0.5, DepotProfile.HOHES_RISIKO.riskPercent, 0.0)
    }

    @Test
    fun `FREIE_EINGABE maps to exact label and percent`() {
        assertEquals("Freie Eingabe", DepotProfile.FREIE_EINGABE.label)
        assertEquals(0.0, DepotProfile.FREIE_EINGABE.riskPercent, 0.0)
    }

    @Test
    fun `each id equals its constant name`() {
        assertEquals("KONSERVATIV", DepotProfile.KONSERVATIV.id)
        assertEquals("SPEKULATIV", DepotProfile.SPEKULATIV.id)
        assertEquals("HOHES_RISIKO", DepotProfile.HOHES_RISIKO.id)
        assertEquals("FREIE_EINGABE", DepotProfile.FREIE_EINGABE.id)
    }

    @Test
    fun `fromId round-trips for all profiles`() {
        for (profile in DepotProfile.entries) {
            assertEquals(profile, DepotProfile.fromId(profile.id))
        }
    }

    @Test
    fun `fromId null returns FREIE_EINGABE`() {
        assertEquals(DepotProfile.FREIE_EINGABE, DepotProfile.fromId(null))
    }

    @Test
    fun `fromId unknown id returns FREIE_EINGABE`() {
        assertEquals(DepotProfile.FREIE_EINGABE, DepotProfile.fromId("GARBAGE"))
    }

    @Test
    fun `isLocked is true for presets and false for FREIE_EINGABE`() {
        assertTrue(DepotProfile.KONSERVATIV.isLocked)
        assertTrue(DepotProfile.SPEKULATIV.isLocked)
        assertTrue(DepotProfile.HOHES_RISIKO.isLocked)
        assertFalse(DepotProfile.FREIE_EINGABE.isLocked)
    }

    @Test
    fun `DEFAULT is SPEKULATIV`() {
        assertEquals(DepotProfile.SPEKULATIV, DepotProfile.DEFAULT)
    }
}
