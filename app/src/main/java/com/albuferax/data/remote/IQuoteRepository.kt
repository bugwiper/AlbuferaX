package com.albuferax.data.remote

import com.albuferax.domain.model.SearchResult

interface IQuoteRepository {
    suspend fun searchSymbol(query: String): List<SearchResult>
    suspend fun fetchPrice(symbol: String): Double?
}
