package com.albuferax.domain.model

sealed class PriceStatus {
    object Manuell : PriceStatus()
    data class Synchronisiert(val timestamp: Long) : PriceStatus()
    data class Veraltet(val timestamp: Long) : PriceStatus()
}

fun PriceStatus.isStale(now: Long, thresholdMs: Long = 15 * 60 * 1000L): Boolean = when (this) {
    is PriceStatus.Manuell -> false
    is PriceStatus.Synchronisiert -> (now - timestamp) > thresholdMs
    is PriceStatus.Veraltet -> (now - timestamp) > thresholdMs
}
