package com.example

import com.example.calculator.data.HistoryHelper
import com.example.calculator.model.HistoryItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryHelperTest {

    @Test
    fun testPinnedItemsStayAtTopAndAreNeverEvictedBeyond50Limit() {
        val pinnedOld = HistoryItem(
            id = "pinned-old",
            expression = "100+200",
            result = "300",
            timestamp = 1_000L,
            isPinned = true,
            note = "Budget base"
        )
        val pinnedNew = HistoryItem(
            id = "pinned-new",
            expression = "50×4",
            result = "200",
            timestamp = 5_000L,
            isPinned = true
        )
        val unpinnedItems = (1..60).map { i ->
            HistoryItem(
                id = "item-$i",
                expression = "$i+1",
                result = "${i + 1}",
                timestamp = 10_000L + i,
                isPinned = false
            )
        }

        val normalized = HistoryHelper.normalizeHistory(unpinnedItems + listOf(pinnedOld, pinnedNew))

        assertEquals(52, normalized.size)
        assertEquals("pinned-new", normalized[0].id)
        assertEquals("pinned-old", normalized[1].id)
        assertEquals("item-60", normalized[2].id)
        assertEquals("item-11", normalized.last().id)
        assertTrue(normalized.any { it.id == "pinned-old" && it.note == "Budget base" })
    }

    @Test
    fun testCsvExportEscapesCommasQuotesAndNewlines() {
        val items = listOf(
            HistoryItem(
                id = "1",
                expression = "1,000+500",
                result = "1,500",
                timestamp = 1_700_000_000_000L,
                isPinned = true,
                note = "Monthly \"rent\", split\nline2"
            ),
            HistoryItem(
                id = "2",
                expression = "2×3",
                result = "6",
                timestamp = 1_700_000_060_000L,
                isPinned = false,
                note = ""
            )
        )

        val csv = HistoryHelper.exportHistoryToCsv(items)
        val lines = csv.trimEnd().lines()

        assertEquals("Timestamp,Expression,Result,Pinned,Note", lines[0])
        assertEquals(3, lines.size)
        assertTrue(lines[1].contains("\"1,000+500\""))
        assertTrue(lines[1].contains("\"1,500\""))
        assertTrue(lines[1].contains(",Yes,"))
        assertTrue(lines[1].contains("\"Monthly \"\"rent\"\", split line2\""))
        assertTrue(lines[2].endsWith(",2×3,6,No,"))
    }
}
