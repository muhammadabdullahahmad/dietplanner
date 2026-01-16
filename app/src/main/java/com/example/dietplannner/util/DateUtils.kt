package com.example.dietplannner.util

import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

object DateUtils {
    private val timeZone = TimeZone.currentSystemDefault()

    /**
     * Get today's date as LocalDate
     */
    fun today(): LocalDate {
        return Clock.System.now().toLocalDateTime(timeZone).date
    }

    /**
     * Get today's date as ISO string (YYYY-MM-DD)
     */
    fun todayString(): String {
        return today().toString()
    }

    /**
     * Convert LocalDate to ISO string
     */
    fun toIsoString(date: LocalDate): String {
        return date.toString()
    }

    /**
     * Parse ISO string to LocalDate
     */
    fun fromIsoString(dateString: String): LocalDate {
        return LocalDate.parse(dateString)
    }

    /**
     * Get date for a number of days ago
     */
    fun daysAgo(days: Int): LocalDate {
        return today().minus(days, DateTimeUnit.DAY)
    }

    /**
     * Get date for a number of days from now
     */
    fun daysFromNow(days: Int): LocalDate {
        return today().plus(days, DateTimeUnit.DAY)
    }

    /**
     * Get the start of current week (Monday)
     */
    fun startOfWeek(): LocalDate {
        val today = today()
        val dayOfWeek = today.dayOfWeek.ordinal // Monday = 0, Sunday = 6
        return today.minus(dayOfWeek, DateTimeUnit.DAY)
    }

    /**
     * Get the end of current week (Sunday)
     */
    fun endOfWeek(): LocalDate {
        return startOfWeek().plus(6, DateTimeUnit.DAY)
    }

    /**
     * Get a range of dates for the current week
     */
    fun currentWeekDates(): List<LocalDate> {
        val start = startOfWeek()
        return (0..6).map { start.plus(it, DateTimeUnit.DAY) }
    }

    /**
     * Get start and end date for last N days
     */
    fun lastNDaysRange(days: Int): Pair<String, String> {
        val end = today()
        val start = end.minus(days - 1, DateTimeUnit.DAY)
        return Pair(start.toString(), end.toString())
    }

    /**
     * Format date for display
     */
    fun formatForDisplay(date: LocalDate): String {
        val dayName = date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
        val monthName = date.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        return "$dayName, ${date.dayOfMonth} $monthName"
    }

    /**
     * Format date as short display (e.g., "Mon 15")
     */
    fun formatShort(date: LocalDate): String {
        val dayName = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
        return "$dayName ${date.dayOfMonth}"
    }

    /**
     * Check if date is today
     */
    fun isToday(date: LocalDate): Boolean {
        return date == today()
    }

    /**
     * Check if date is yesterday
     */
    fun isYesterday(date: LocalDate): Boolean {
        return date == today().minus(1, DateTimeUnit.DAY)
    }

    /**
     * Get relative date string
     */
    fun getRelativeDate(date: LocalDate): String {
        return when {
            isToday(date) -> "Today"
            isYesterday(date) -> "Yesterday"
            else -> formatForDisplay(date)
        }
    }
}
