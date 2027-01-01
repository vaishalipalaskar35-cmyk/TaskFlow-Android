package com.example

import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsTest {

    @Test
    fun weekDatesFor_returnsSevenDaysStartingMonday() {
        val days = DateUtils.weekDatesFor("2027-01-01") // Friday
        assertEquals(7, days.size)
        assertEquals("Mon", days.first().dayName)
        assertEquals("Sun", days.last().dayName)
        assertTrue(days.any { it.isoDate == "2027-01-01" })
    }

    @Test
    fun utcMillisRoundTrip_preservesIsoDate() {
        val iso = "2027-03-15"
        val millis = DateUtils.isoToUtcMillis(iso)
        assertEquals(iso, DateUtils.utcMillisToIso(millis))
    }

    @Test
    fun offsetDaysIso_shiftsCorrectlyAcrossMonthBoundary() {
        assertEquals("2027-01-01", DateUtils.offsetDaysIso(1, "2026-12-31"))
        assertEquals("2026-12-31", DateUtils.offsetDaysIso(-1, "2027-01-01"))
    }

    @Test
    fun isPastDate_comparesIsoStringsProperly() {
        assertTrue(DateUtils.isPastDate("2026-12-31", "2027-01-01"))
        assertFalse(DateUtils.isPastDate("2027-01-01", "2027-01-01"))
        assertFalse(DateUtils.isPastDate("2027-01-02", "2027-01-01"))
        assertFalse(DateUtils.isPastDate("", "2027-01-01"))
    }

    @Test
    fun buildTimeRange_formatsStartAndEndCleanly() {
        assertEquals("9:00 AM – 10:30 AM", DateUtils.buildTimeRange("9:00 AM", "10:30 AM"))
        assertEquals("9:00 AM", DateUtils.buildTimeRange("9:00 AM", ""))
        assertEquals("Until 5:00 PM", DateUtils.buildTimeRange("", "5:00 PM"))
        assertEquals("", DateUtils.buildTimeRange("", ""))
    }
}
