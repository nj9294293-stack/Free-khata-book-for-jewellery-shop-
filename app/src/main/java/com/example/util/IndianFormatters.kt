package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToLong

object IndianFormatters {

    private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L

    /**
     * Formats an amount using the Indian numbering system:
     * e.g., 125000.0 -> "₹1,25,000", 1250.5 -> "₹1,250.50"
     */
    fun formatRupees(amount: Double, showZeroAsZero: Boolean = true): String {
        if (!showZeroAsZero && abs(amount) < 0.005) return "₹0"
        val isNegative = amount < -0.005
        val absVal = abs(amount)
        val roundedTwoDecimals = (absVal * 100.0).roundToLong()
        val whole = roundedTwoDecimals / 100L
        val paise = (roundedTwoDecimals % 100L).toInt()

        val formattedWhole = formatIndianInteger(whole)
        val prefix = if (isNegative) "-₹" else "₹"
        return if (paise == 0) {
            "$prefix$formattedWhole"
        } else {
            val paiseStr = paise.toString().padStart(2, '0')
            "$prefix$formattedWhole.$paiseStr"
        }
    }

    private fun formatIndianInteger(number: Long): String {
        val str = number.toString()
        if (str.length <= 3) return str
        val lastThree = str.substring(str.length - 3)
        val remaining = str.substring(0, str.length - 3)
        val sb = StringBuilder()
        var idx = remaining.length % 2
        if (idx > 0) {
            sb.append(remaining.substring(0, idx)).append(',')
        }
        while (idx < remaining.length) {
            sb.append(remaining.substring(idx, idx + 2)).append(',')
            idx += 2
        }
        sb.append(lastThree)
        return sb.toString()
    }

    /**
     * Formats epoch milliseconds into Indian date format DD/MM/YYYY.
     */
    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        return sdf.format(Date(millis))
    }

    /**
     * Parses DD/MM/YYYY string into epoch millis (start of day local time), or null if invalid.
     */
    fun parseDate(dateStr: String): Long? {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }
            sdf.parse(dateStr.trim())?.time
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Returns today's date normalized to local noon (avoids DST/timezone day-shift issues).
     */
    fun todayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * Returns epoch millis offset by `daysOffset` (negative for past days).
     */
    fun daysAgoMillis(daysAgo: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return cal.timeInMillis
    }

    /**
     * Returns epoch millis offset by `daysAhead` in the future.
     */
    fun daysAheadMillis(daysAhead: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, daysAhead)
        return cal.timeInMillis
    }

    /**
     * Positive = future days ahead, 0 = due today, Negative = overdue days.
     */
    fun daysDiffFromToday(targetMillis: Long): Int {
        val today = startOfDay(todayMillis())
        val target = startOfDay(targetMillis)
        return ((target - today) / MILLIS_PER_DAY).toInt()
    }

    fun formatWeight(grams: Double): String {
        if (grams <= 0.0) return "—"
        val rounded = (grams * 1000.0).roundToLong() / 1000.0
        return if (rounded % 1.0 == 0.0) {
            "${rounded.toLong()}g"
        } else {
            String.format(Locale.US, "%.3f", rounded).trimEnd('0').trimEnd('.') + "g"
        }
    }

    /**
     * Calculates elapsed days, months/days breakdown, and simple interest for a Girvi loan.
     * Simple Interest = Principal * (MonthlyRate / 100) * (ElapsedDays / 30.0)
     */
    data class GirviInterestCalculation(
        val elapsedDays: Int,
        val fullMonths: Int,
        val remainingDays: Int,
        val decimalMonths: Double,
        val calculatedInterest: Double,
        val durationLabel: String
    )

    fun calculateGirviInterest(
        principal: Double,
        monthlyRatePercent: Double,
        startMillis: Long,
        endMillis: Long = todayMillis()
    ): GirviInterestCalculation {
        val startDay = startOfDay(startMillis)
        val endDay = startOfDay(endMillis)
        val rawDays = ((endDay - startDay) / MILLIS_PER_DAY).toInt()
        val elapsedDays = max(0, rawDays)
        val fullMonths = elapsedDays / 30
        val remainingDays = elapsedDays % 30
        val decimalMonths = elapsedDays / 30.0
        val rawInterest = principal * (monthlyRatePercent / 100.0) * decimalMonths
        // Round to nearest whole rupee for practical shop counter settlement
        val roundedInterest = rawInterest.roundToLong().toDouble()

        val durationLabel = when {
            elapsedDays == 0 -> "Aaj (0 din)"
            fullMonths == 0 -> "$elapsedDays din"
            remainingDays == 0 -> "$fullMonths mahine ($elapsedDays din)"
            else -> "$fullMonths mahine $remainingDays din ($elapsedDays din)"
        }

        return GirviInterestCalculation(
            elapsedDays = elapsedDays,
            fullMonths = fullMonths,
            remainingDays = remainingDays,
            decimalMonths = decimalMonths,
            calculatedInterest = roundedInterest,
            durationLabel = durationLabel
        )
    }

    private fun startOfDay(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
