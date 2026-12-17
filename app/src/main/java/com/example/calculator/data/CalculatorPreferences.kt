package com.example.calculator.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.calculator.model.AngleMode
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption
import com.example.calculator.model.HistoryItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val Context.zxCalcDataStore: DataStore<Preferences> by preferencesDataStore(name = "zx_calc_datastore")

class CalculatorPreferences(private val context: Context) {

    private val legacyPrefs: SharedPreferences =
        context.getSharedPreferences("chroma_calc_prefs", Context.MODE_PRIVATE)

    private val widgetPrefs: SharedPreferences =
        context.getSharedPreferences("zx_calc_widget_prefs", Context.MODE_PRIVATE)

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val KEY_DARK_MODE = "pref_dark_mode"
        private const val KEY_COLOR_THEME = "pref_color_theme"
        private const val KEY_ANGLE_MODE = "pref_angle_mode"
        private const val KEY_MEMORY_VALUE = "pref_memory_value"
        private const val KEY_HISTORY_JSON = "pref_history_json"
        private const val KEY_HAPTIC_ENABLED = "pref_haptic_enabled"
        private const val KEY_CURRENCY_RATES = "pref_currency_rates"
        private const val KEY_CURRENCY_UPDATED = "pref_currency_updated"

        private val DS_DARK_MODE = stringPreferencesKey(KEY_DARK_MODE)
        private val DS_COLOR_THEME = stringPreferencesKey(KEY_COLOR_THEME)
        private val DS_ANGLE_MODE = stringPreferencesKey(KEY_ANGLE_MODE)
        private val DS_MEMORY_VALUE = longPreferencesKey(KEY_MEMORY_VALUE)
        private val DS_HISTORY_JSON = stringPreferencesKey(KEY_HISTORY_JSON)
        private val DS_HAPTIC_ENABLED = booleanPreferencesKey(KEY_HAPTIC_ENABLED)
        private val DS_CURRENCY_RATES = stringPreferencesKey(KEY_CURRENCY_RATES)
        private val DS_CURRENCY_UPDATED = stringPreferencesKey(KEY_CURRENCY_UPDATED)

        const val WIDGET_LAST_EXPR = "widget_last_expr"
        const val WIDGET_LAST_RESULT = "widget_last_result"
    }

    suspend fun loadInitialSnapshot(): PreferencesSnapshot {
        val ds = context.zxCalcDataStore.data.firstOrNull()
        val darkModeName = ds?.get(DS_DARK_MODE) ?: legacyPrefs.getString(KEY_DARK_MODE, DarkModeOption.SYSTEM.name)
        val themeName = ds?.get(DS_COLOR_THEME) ?: legacyPrefs.getString(KEY_COLOR_THEME, AppColorTheme.ELECTRIC_BLUE.name)
        val angleName = ds?.get(DS_ANGLE_MODE) ?: legacyPrefs.getString(KEY_ANGLE_MODE, AngleMode.DEG.name)
        val haptic = ds?.get(DS_HAPTIC_ENABLED) ?: legacyPrefs.getBoolean(KEY_HAPTIC_ENABLED, true)
        val memBits = ds?.get(DS_MEMORY_VALUE)
            ?: if (legacyPrefs.contains(KEY_MEMORY_VALUE)) legacyPrefs.getLong(KEY_MEMORY_VALUE, 0L) else null
        val historyJson = ds?.get(DS_HISTORY_JSON) ?: legacyPrefs.getString(KEY_HISTORY_JSON, null)
        val ratesJson = ds?.get(DS_CURRENCY_RATES)
        val ratesUpdated = ds?.get(DS_CURRENCY_UPDATED)

        return PreferencesSnapshot(
            darkMode = runCatching { DarkModeOption.valueOf(darkModeName ?: DarkModeOption.SYSTEM.name) }
                .getOrDefault(DarkModeOption.SYSTEM),
            colorTheme = runCatching { AppColorTheme.valueOf(themeName ?: AppColorTheme.ELECTRIC_BLUE.name) }
                .getOrDefault(AppColorTheme.ELECTRIC_BLUE),
            angleMode = runCatching { AngleMode.valueOf(angleName ?: AngleMode.DEG.name) }
                .getOrDefault(AngleMode.DEG),
            hapticEnabled = haptic,
            memoryValue = memBits?.let { Double.fromBits(it) },
            history = parseHistoryJson(historyJson),
            currencyRates = parseRatesJson(ratesJson),
            currencyUpdated = ratesUpdated
        )
    }

    data class PreferencesSnapshot(
        val darkMode: DarkModeOption,
        val colorTheme: AppColorTheme,
        val angleMode: AngleMode,
        val hapticEnabled: Boolean,
        val memoryValue: Double?,
        val history: List<HistoryItem>,
        val currencyRates: Map<String, Double>?,
        val currencyUpdated: String?
    )

    // --- Synchronous quick reads (used for fast first frame before DataStore emits) ---
    fun getDarkMode(): DarkModeOption =
        runCatching { DarkModeOption.valueOf(legacyPrefs.getString(KEY_DARK_MODE, DarkModeOption.SYSTEM.name)!!) }
            .getOrDefault(DarkModeOption.SYSTEM)

    fun setDarkMode(option: DarkModeOption) {
        legacyPrefs.edit().putString(KEY_DARK_MODE, option.name).apply()
        ioScope.launch { context.zxCalcDataStore.edit { it[DS_DARK_MODE] = option.name } }
    }

    fun getColorTheme(): AppColorTheme =
        runCatching { AppColorTheme.valueOf(legacyPrefs.getString(KEY_COLOR_THEME, AppColorTheme.ELECTRIC_BLUE.name)!!) }
            .getOrDefault(AppColorTheme.ELECTRIC_BLUE)

    fun setColorTheme(theme: AppColorTheme) {
        legacyPrefs.edit().putString(KEY_COLOR_THEME, theme.name).apply()
        ioScope.launch { context.zxCalcDataStore.edit { it[DS_COLOR_THEME] = theme.name } }
    }

    fun getAngleMode(): AngleMode =
        runCatching { AngleMode.valueOf(legacyPrefs.getString(KEY_ANGLE_MODE, AngleMode.DEG.name)!!) }
            .getOrDefault(AngleMode.DEG)

    fun setAngleMode(mode: AngleMode) {
        legacyPrefs.edit().putString(KEY_ANGLE_MODE, mode.name).apply()
        ioScope.launch { context.zxCalcDataStore.edit { it[DS_ANGLE_MODE] = mode.name } }
    }

    fun getHapticEnabled(): Boolean = legacyPrefs.getBoolean(KEY_HAPTIC_ENABLED, true)

    fun setHapticEnabled(enabled: Boolean) {
        legacyPrefs.edit().putBoolean(KEY_HAPTIC_ENABLED, enabled).apply()
        ioScope.launch { context.zxCalcDataStore.edit { it[DS_HAPTIC_ENABLED] = enabled } }
    }

    fun getMemoryValue(): Double? {
        if (!legacyPrefs.contains(KEY_MEMORY_VALUE)) return null
        return Double.fromBits(legacyPrefs.getLong(KEY_MEMORY_VALUE, 0L))
    }

    fun setMemoryValue(value: Double?) {
        if (value == null) {
            legacyPrefs.edit().remove(KEY_MEMORY_VALUE).apply()
            ioScope.launch { context.zxCalcDataStore.edit { it.remove(DS_MEMORY_VALUE) } }
        } else {
            val bits = value.toBits()
            legacyPrefs.edit().putLong(KEY_MEMORY_VALUE, bits).apply()
            ioScope.launch { context.zxCalcDataStore.edit { it[DS_MEMORY_VALUE] = bits } }
        }
    }

    fun getHistory(): List<HistoryItem> = parseHistoryJson(legacyPrefs.getString(KEY_HISTORY_JSON, null))

    fun saveHistory(history: List<HistoryItem>) {
        // Store pinned items first + up to 200 recent items
        val trimmed = (history.filter { it.isPinned } + history.filter { !it.isPinned }).take(200)
        val jsonArray = JSONArray()
        trimmed.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("expression", item.expression)
            obj.put("result", item.result)
            obj.put("timestamp", item.timestamp)
            obj.put("isPinned", item.isPinned)
            obj.put("note", item.note)
            jsonArray.put(obj)
        }
        val serialized = jsonArray.toString()
        legacyPrefs.edit().putString(KEY_HISTORY_JSON, serialized).apply()
        ioScope.launch { context.zxCalcDataStore.edit { it[DS_HISTORY_JSON] = serialized } }
    }

    fun clearHistory() {
        legacyPrefs.edit().remove(KEY_HISTORY_JSON).apply()
        ioScope.launch { context.zxCalcDataStore.edit { it.remove(DS_HISTORY_JSON) } }
    }

    fun saveCurrencyRates(rates: Map<String, Double>, updatedLabel: String) {
        val obj = JSONObject()
        rates.forEach { (k, v) -> obj.put(k, v) }
        val json = obj.toString()
        ioScope.launch {
            context.zxCalcDataStore.edit {
                it[DS_CURRENCY_RATES] = json
                it[DS_CURRENCY_UPDATED] = updatedLabel
            }
        }
    }

    fun saveWidgetLastCalculation(expression: String, result: String) {
        widgetPrefs.edit()
            .putString(WIDGET_LAST_EXPR, expression)
            .putString(WIDGET_LAST_RESULT, result)
            .apply()
    }

    private fun parseHistoryJson(jsonStr: String?): List<HistoryItem> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        val list = mutableListOf<HistoryItem>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    HistoryItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        expression = obj.getString("expression"),
                        result = obj.getString("result"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isPinned = obj.optBoolean("isPinned", false),
                        note = obj.optString("note", "")
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }

    private fun parseRatesJson(jsonStr: String?): Map<String, Double>? {
        if (jsonStr.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(jsonStr)
            val map = mutableMapOf<String, Double>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = obj.getDouble(key)
            }
            map.ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }
}
