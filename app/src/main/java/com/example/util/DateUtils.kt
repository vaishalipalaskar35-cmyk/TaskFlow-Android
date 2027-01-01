package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CalendarDayData(
    val isoDate: String,
    val dayNumber: Int,
    val dayName: String,
    val isToday: Boolean
)

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd"
    private const val MONTH_YEAR_PATTERN = "MMMM yyyy"
    private const val SHORT_DATE_PATTERN = "MMM d"
    private const val FRIENDLY_DATE_PATTERN = "EEE, MMM d"
    private const val TIME_12H_PATTERN = "h:mm a"

    private fun localFormatter(pattern: String): SimpleDateFormat =
        SimpleDateFormat(pattern, Locale.US)

    private fun utcIsoFormatter(): SimpleDateFormat =
        SimpleDateFormat(ISO_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    fun todayIso(): String = localFormatter(ISO_PATTERN).format(Date())

    fun offsetDaysIso(offsetDays: Int, baseIso: String = todayIso()): String {
        val cal = calendarFromIso(baseIso)
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return localFormatter(ISO_PATTERN).format(cal.time)
    }

    fun calendarFromIso(iso: String): Calendar {
        val cal = Calendar.getInstance()
        val parsed = runCatching { localFormatter(ISO_PATTERN).parse(iso) }.getOrNull()
        cal.time = parsed ?: Date()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    /** Returns the 7 days (Mon..Sun) for the week containing [anchorIso]. */
    fun weekDatesFor(anchorIso: String): List<CalendarDayData> {
        val today = todayIso()
        val cal = calendarFromIso(anchorIso)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = when (dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        cal.add(Calendar.DAY_OF_YEAR, -daysFromMonday)

        val isoFmt = localFormatter(ISO_PATTERN)
        val dayNameFmt = localFormatter("EEE")
        return (0..6).map {
            val iso = isoFmt.format(cal.time)
            val data = CalendarDayData(
                isoDate = iso,
                dayNumber = cal.get(Calendar.DAY_OF_MONTH),
                dayName = dayNameFmt.format(cal.time),
                isToday = iso == today
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            data
        }
    }

    fun monthYearLabel(iso: String): String {
        val cal = calendarFromIso(iso)
        return localFormatter(MONTH_YEAR_PATTERN).format(cal.time)
    }

    fun weekOfYearLabel(iso: String): String {
        val cal = calendarFromIso(iso)
        cal.firstDayOfWeek = Calendar.MONDAY
        return "Week ${cal.get(Calendar.WEEK_OF_YEAR)}"
    }

    fun shortDateLabel(iso: String): String {
        if (iso.isBlank()) return ""
        val cal = calendarFromIso(iso)
        return localFormatter(SHORT_DATE_PATTERN).format(cal.time)
    }

    fun friendlyDateLabel(iso: String): String {
        if (iso.isBlank()) return "No date"
        val today = todayIso()
        return when (iso) {
            today -> "Today"
            offsetDaysIso(1, today) -> "Tomorrow"
            offsetDaysIso(-1, today) -> "Yesterday"
            else -> localFormatter(FRIENDLY_DATE_PATTERN).format(calendarFromIso(iso).time)
        }
    }

    fun isPastDate(iso: String, referenceIso: String = todayIso()): Boolean {
        if (iso.isBlank()) return false
        return iso < referenceIso
    }

    /** Converts a local ISO date string to UTC midnight millis for Material3 DatePicker. */
    fun isoToUtcMillis(iso: String): Long {
        val parsed = runCatching { utcIsoFormatter().parse(iso) }.getOrNull()
        return parsed?.time ?: utcIsoFormatter().parse(todayIso())?.time ?: System.currentTimeMillis()
    }

    /** Converts Material3 DatePicker UTC midnight millis back to ISO yyyy-MM-dd. */
    fun utcMillisToIso(utcMillis: Long): String = utcIsoFormatter().format(Date(utcMillis))

    fun formatTime12h(hour24: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
        return localFormatter(TIME_12H_PATTERN).format(cal.time)
    }

    fun parseTime12h(timeStr: String, defaultHour: Int = 9, defaultMinute: Int = 0): Pair<Int, Int> {
        if (timeStr.isBlank()) return defaultHour to defaultMinute
        val parsed = runCatching { localFormatter(TIME_12H_PATTERN).parse(timeStr.trim()) }.getOrNull()
            ?: return defaultHour to defaultMinute
        val cal = Calendar.getInstance().apply { time = parsed }
        return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
    }

    fun buildTimeRange(startTime: String, endTime: String): String {
        return when {
            startTime.isNotBlank() && endTime.isNotBlank() -> "$startTime – $endTime"
            startTime.isNotBlank() -> startTime
            endTime.isNotBlank() -> "Until $endTime"
            else -> ""
        }
    }

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
