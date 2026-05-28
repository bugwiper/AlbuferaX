package com.albuferax.data.remote

import com.albuferax.domain.model.SearchResult
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuoteRepository @Inject constructor(
    private val client: OkHttpClient
) : IQuoteRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private fun buildRequest(url: String) = Request.Builder()
        .url(url)
        .header("User-Agent", "Mozilla/5.0")
        .build()

    override suspend fun searchSymbol(query: String): List<SearchResult> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val url = "https://query1.finance.yahoo.com/v1/finance/search?q=$encoded&quotesCount=10&newsCount=0"
        val body = client.newCall(buildRequest(url)).execute().use { it.body?.string() } ?: return emptyList()
        return try {
            val root = json.parseToJsonElement(body).jsonObject
            val quotes = root["quotes"]?.jsonArray ?: return emptyList()
            quotes.mapNotNull { el ->
                val obj = el.jsonObject
                val symbol = obj["symbol"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val name = obj["longname"]?.jsonPrimitive?.content
                    ?: obj["shortname"]?.jsonPrimitive?.content ?: ""
                val exchange = obj["exchDisp"]?.jsonPrimitive?.content ?: ""
                val type = obj["typeDisp"]?.jsonPrimitive?.content ?: ""
                SearchResult(symbol, name, exchange, type)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun fetchPrice(symbol: String): Double? {
        // Primary: Yahoo /v8/finance/chart
        val yahooUrl = "https://query1.finance.yahoo.com/v8/finance/chart/$symbol?interval=1d&range=1d"
        try {
            val body = client.newCall(buildRequest(yahooUrl)).execute().use { response ->
                if (!response.isSuccessful) null else response.body?.string()
            }
            if (body != null) {
                val root = json.parseToJsonElement(body).jsonObject
                val meta = root["chart"]?.jsonObject?.get("result")?.jsonArray
                    ?.firstOrNull()?.jsonObject?.get("meta")?.jsonObject
                val price = meta?.get("regularMarketPrice")?.jsonPrimitive?.doubleOrNull
                if (price != null) return price
            }
        } catch (_: Exception) {}

        // Fallback: Stooq CSV
        return try {
            val stooqUrl = "https://stooq.com/q/l/?s=$symbol&f=sd2t2ohlcv&h&e=csv"
            val csv = client.newCall(buildRequest(stooqUrl)).execute().use { it.body?.string() } ?: return null
            val lines = csv.lines()
            if (lines.size < 2) return null
            val fields = lines[1].split(",")
            fields.getOrNull(5)?.toDoubleOrNull()
        } catch (_: Exception) {
            null
        }
    }
}
