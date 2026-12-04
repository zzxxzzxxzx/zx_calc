package com.example.calculator.data

import com.example.calculator.model.HistoryItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HistoryHelper {
    const val MAX_UNPINNED_HISTORY = 50

    fun normalizeHistory(
        history: List<HistoryItem>,
        maxUnpinned: Int = MAX_UNPINNED_HISTORY
    ): List<HistoryItem> {
        val pinned = history
            .filter { it.isPinned }
            .sortedByDescending { it.timestamp }
        val unpinned = history
            .filter { !it.isPinned }
            .sortedByDescending { it.timestamp }
            .take(maxUnpinned.coerceAtLeast(0))
        return pinned + unpinned
    }

    fun exportHistoryToCsv(history: List<HistoryItem>): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val sb = StringBuilder()
        sb.append("Timestamp,Expression,Result,Pinned,Note\n")
        history.forEach { item ->
            val formattedTime = dateFormat.format(Date(item.timestamp))
            sb.append(escapeCsvField(formattedTime)).append(',')
            sb.append(escapeCsvField(item.expression)).append(',')
            sb.append(escapeCsvField(item.result)).append(',')
            sb.append(if (item.isPinned) "Yes" else "No").append(',')
            sb.append(escapeCsvField(item.note)).append('\n')
        }
        return sb.toString()
    }

    private fun escapeCsvField(value: String): String {
        val sanitized = value.replace("\r\n", " ").replace("\n", " ").replace("\r", " ")
        return if (sanitized.contains(',') || sanitized.contains('"')) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }
}
