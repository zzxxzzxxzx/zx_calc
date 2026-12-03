package com.example.calculator.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

data class CurrencySyncResult(
    val success: Boolean,
    val statusLabel: String
)

object CurrencyRepository {

    // Base currency = USD (1.0)
    private val defaultRates = mapOf(
        "USD" to 1.0,
        "THB" to 34.50,
        "EUR" to 0.92,
        "GBP" to 0.79,
        "JPY" to 150.0,
        "CNY" to 7.24,
        "KRW" to 1395.0,
        "SGD" to 1.34,
        "AUD" to 1.54,
        "CAD" to 1.40,
        "CHF" to 0.88,
        "INR" to 84.5,
        "MYR" to 4.45,
        "VND" to 25400.0,
        "HKD" to 7.78,
        "TWD" to 32.5
    )

    private val rates = ConcurrentHashMap<String, Double>(defaultRates)

    @Volatile
    var lastUpdatedDate: String? = null
        private set

    fun getRate(code: String): Double {
        return rates[code] ?: defaultRates[code] ?: 1.0
    }

    fun loadFromCache(cacheJson: String?): String {
        if (cacheJson.isNullOrBlank()) return "Offline rates"
        return try {
            val root = JSONObject(cacheJson)
            val date = root.optString("date", "")
            val ratesObj = root.optJSONObject("rates") ?: return "Offline rates"
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = ratesObj.optDouble(k, -1.0)
                if (v > 0.0) {
                    rates[k] = v
                }
            }
            rates["USD"] = 1.0
            if (date.isNotBlank()) {
                lastUpdatedDate = date
                "Cached: $date"
            } else {
                "Cached rates"
            }
        } catch (_: Exception) {
            "Offline rates"
        }
    }

    fun exportCacheJson(): String {
        val root = JSONObject()
        root.put("date", lastUpdatedDate ?: "")
        val ratesObj = JSONObject()
        rates.forEach { (k, v) -> ratesObj.put(k, v) }
        root.put("rates", ratesObj)
        return root.toString()
    }

    fun fetchLiveRates(): CurrencySyncResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://api.frankfurter.app/latest?from=USD")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                return CurrencySyncResult(false, lastUpdatedDate?.let { "Cached: $it" } ?: "Offline rates")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val date = json.optString("date", "")
            val ratesObj = json.optJSONObject("rates")
                ?: return CurrencySyncResult(false, lastUpdatedDate?.let { "Cached: $it" } ?: "Offline rates")

            rates["USD"] = 1.0
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = ratesObj.optDouble(k, -1.0)
                if (v > 0.0) {
                    rates[k] = v
                }
            }
            if (date.isNotBlank()) {
                lastUpdatedDate = date
                CurrencySyncResult(true, "Live: $date")
            } else {
                CurrencySyncResult(true, "Live rates")
            }
        } catch (_: Exception) {
            CurrencySyncResult(false, lastUpdatedDate?.let { "Cached: $it" } ?: "Offline rates")
        } finally {
            conn?.disconnect()
        }
    }
}
