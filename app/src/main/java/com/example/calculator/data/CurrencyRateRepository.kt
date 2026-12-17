package com.example.calculator.data

import com.example.calculator.model.DefaultCurrencyRates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CurrencyRatesPayload(
    val rates: Map<String, Double>,
    val updatedLabel: String
)

object CurrencyRateRepository {

    private const val ENDPOINT = "https://open.er-api.com/v6/latest/USD"

    suspend fun fetchLatestRates(): Result<CurrencyRatesPayload> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(ENDPOINT)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext Result.failure(Exception("HTTP ${connection.responseCode}"))
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val ratesObj = json.getJSONObject("rates")
            val parsed = mutableMapOf<String, Double>()
            DefaultCurrencyRates.rates.keys.forEach { code ->
                if (ratesObj.has(code)) {
                    parsed[code] = ratesObj.getDouble(code)
                }
            }
            if (parsed.isEmpty()) {
                return@withContext Result.failure(Exception("Empty rates payload"))
            }
            val timeLabel = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
            Result.success(CurrencyRatesPayload(rates = parsed, updatedLabel = "Updated $timeLabel"))
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
