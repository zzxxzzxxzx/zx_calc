package com.example.calculator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.calculator.model.AngleMode
import com.example.calculator.model.AppColorTheme
import com.example.calculator.model.DarkModeOption
import com.example.calculator.model.HistoryItem
import org.json.JSONArray
import org.json.JSONObject

class CalculatorPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("chroma_calc_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DARK_MODE = "pref_dark_mode"
        private const val KEY_COLOR_THEME = "pref_color_theme"
        private const val KEY_ANGLE_MODE = "pref_angle_mode"
        private const val KEY_MEMORY_VALUE = "pref_memory_value"
        private const val KEY_HISTORY_JSON = "pref_history_json"
        private const val KEY_HAPTIC_ENABLED = "pref_haptic_enabled"
        private const val KEY_CURRENCY_CACHE_JSON = "pref_currency_cache_json"
    }

    fun getDarkMode(): DarkModeOption {
        val name = prefs.getString(KEY_DARK_MODE, DarkModeOption.SYSTEM.name)
        return try {
            DarkModeOption.valueOf(name ?: DarkModeOption.SYSTEM.name)
        } catch (e: Exception) {
            DarkModeOption.SYSTEM
        }
    }

    fun setDarkMode(option: DarkModeOption) {
        prefs.edit().putString(KEY_DARK_MODE, option.name).apply()
    }

    fun getColorTheme(): AppColorTheme {
        val name = prefs.getString(KEY_COLOR_THEME, AppColorTheme.ELECTRIC_BLUE.name)
        return try {
            AppColorTheme.valueOf(name ?: AppColorTheme.ELECTRIC_BLUE.name)
        } catch (e: Exception) {
            AppColorTheme.ELECTRIC_BLUE
        }
    }

    fun setColorTheme(theme: AppColorTheme) {
        prefs.edit().putString(KEY_COLOR_THEME, theme.name).apply()
    }

    fun getAngleMode(): AngleMode {
        val name = prefs.getString(KEY_ANGLE_MODE, AngleMode.DEG.name)
        return try {
            AngleMode.valueOf(name ?: AngleMode.DEG.name)
        } catch (e: Exception) {
            AngleMode.DEG
        }
    }

    fun setAngleMode(mode: AngleMode) {
        prefs.edit().putString(KEY_ANGLE_MODE, mode.name).apply()
    }

    fun getHapticEnabled(): Boolean {
        return prefs.getBoolean(KEY_HAPTIC_ENABLED, true)
    }

    fun setHapticEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTIC_ENABLED, enabled).apply()
    }

    fun getMemoryValue(): Double? {
        if (!prefs.contains(KEY_MEMORY_VALUE)) return null
        val bits = prefs.getLong(KEY_MEMORY_VALUE, 0L)
        return Double.fromBits(bits)
    }

    fun setMemoryValue(value: Double?) {
        if (value == null) {
            prefs.edit().remove(KEY_MEMORY_VALUE).apply()
        } else {
            prefs.edit().putLong(KEY_MEMORY_VALUE, value.toBits()).apply()
        }
    }

    fun getHistory(): List<HistoryItem> {
        val jsonStr = prefs.getString(KEY_HISTORY_JSON, null) ?: return emptyList()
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
        } catch (e: Exception) {
            // Return empty list on parse error
        }
        return HistoryHelper.normalizeHistory(list)
    }

    fun saveHistory(history: List<HistoryItem>) {
        val jsonArray = JSONArray()
        HistoryHelper.normalizeHistory(history).forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("expression", item.expression)
            obj.put("result", item.result)
            obj.put("timestamp", item.timestamp)
            obj.put("isPinned", item.isPinned)
            obj.put("note", item.note)
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY_JSON, jsonArray.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY_JSON).apply()
    }

    fun getCurrencyCacheJson(): String? {
        return prefs.getString(KEY_CURRENCY_CACHE_JSON, null)
    }

    fun saveCurrencyCacheJson(json: String) {
        prefs.edit().putString(KEY_CURRENCY_CACHE_JSON, json).apply()
    }
}
