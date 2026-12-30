package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.random.Random

object DateUtils {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }

    private val displayFormat: SimpleDateFormat
        get() = SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    fun todayIso(): String = isoFormat.format(Date())

    fun addDaysIso(isoDate: String, days: Int): String {
        val parsed = runCatching { isoFormat.parse(isoDate) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, days)
        }
        return isoFormat.format(cal.time)
    }

    fun millisToIso(millis: Long): String = isoFormat.format(Date(millis))

    fun isoToMillis(isoDate: String): Long? =
        runCatching { isoFormat.parse(isoDate)?.time }.getOrNull()

    fun formatDisplay(isoDate: String): String {
        val parsed = runCatching { isoFormat.parse(isoDate) }.getOrNull() ?: return isoDate
        return displayFormat.format(parsed)
    }

    fun nightsBetween(checkIn: String, checkOut: String): Long {
        val start = isoToMillis(checkIn) ?: return 0L
        val end = isoToMillis(checkOut) ?: return 0L
        if (end <= start) return 0L
        return TimeUnit.MILLISECONDS.toDays(end - start)
    }

    fun enumerateStayDates(checkIn: String, checkOut: String): List<String> {
        val nights = nightsBetween(checkIn, checkOut).toInt().coerceIn(0, 90)
        return (0 until nights).map { addDaysIso(checkIn, it) }
    }

    fun formatInr(amount: Long): String {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        format.maximumFractionDigits = 0
        return format.format(amount)
    }

    fun generateBookingCode(): String {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val suffix = Random.nextInt(1000, 9999)
        return "LIS-$year-$suffix"
    }

    fun isValidIsoDate(date: String): Boolean {
        if (date.length != 10) return false
        return runCatching { isoFormat.parse(date) != null }.getOrDefault(false)
    }
}
