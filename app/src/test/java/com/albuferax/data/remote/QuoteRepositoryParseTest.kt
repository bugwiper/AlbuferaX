package com.albuferax.data.remote

import com.albuferax.domain.model.PriceStatus
import com.albuferax.domain.model.isStale
import org.junit.Assert.*
import org.junit.Test

class QuoteRepositoryParseTest {

    @Test
    fun `isStale - Synchronisiert at boundary - not stale`() {
        val status = PriceStatus.Synchronisiert(timestamp = 0L)
        assertFalse(status.isStale(now = 15 * 60 * 1000L))
    }

    @Test
    fun `isStale - Synchronisiert below threshold - not stale`() {
        val status = PriceStatus.Synchronisiert(timestamp = 0L)
        assertFalse(status.isStale(now = 0L))
    }

    @Test
    fun `isStale - Synchronisiert above threshold - stale`() {
        val status = PriceStatus.Synchronisiert(timestamp = 0L)
        assertTrue(status.isStale(now = 16 * 60 * 1000L))
    }

    @Test
    fun `isStale - Veraltet above threshold - stale`() {
        val status = PriceStatus.Veraltet(timestamp = 0L)
        assertTrue(status.isStale(now = 16 * 60 * 1000L))
    }

    @Test
    fun `isStale - Manuell always false`() {
        assertFalse(PriceStatus.Manuell.isStale(now = Long.MAX_VALUE))
    }
}
