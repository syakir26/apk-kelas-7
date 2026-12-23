package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtilsId {
    private val localeId = Locale.forLanguageTag("id-ID")
    private val isoFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayFull get() = SimpleDateFormat("EEEE, d MMMM yyyy", localeId)
    private val displayShort get() = SimpleDateFormat("d MMM yyyy", localeId)
    private val displayMonth get() = SimpleDateFormat("MMMM yyyy", localeId)
    private val monthKeyFormat get() = SimpleDateFormat("yyyy-MM", Locale.US)
    private val rupiahFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(localeId).apply {
            maximumFractionDigits = 0
        }

    fun todayIso(): String = isoFormat.format(Date())

    fun currentMonthKey(): String = monthKeyFormat.format(Date())

    fun daysAgoIso(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return isoFormat.format(cal.time)
    }

    fun daysFromNowIso(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return isoFormat.format(cal.time)
    }

    fun shiftDateIso(isoDate: String, deltaDays: Int): String {
        val parsed = runCatching { isoFormat.parse(isoDate) }.getOrNull() ?: return todayIso()
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        return isoFormat.format(cal.time)
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        val parsed = runCatching { monthKeyFormat.parse(monthKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.MONTH, deltaMonths)
        }
        return monthKeyFormat.format(cal.time)
    }

    fun formatFullDate(isoDate: String): String {
        val parsed = runCatching { isoFormat.parse(isoDate) }.getOrNull() ?: return isoDate
        return displayFull.format(parsed)
    }

    fun formatShortDate(isoDate: String): String {
        val parsed = runCatching { isoFormat.parse(isoDate) }.getOrNull() ?: return isoDate
        return displayShort.format(parsed)
    }

    fun formatMonthLabel(monthKey: String): String {
        val parsed = runCatching { monthKeyFormat.parse(monthKey) }.getOrNull() ?: return monthKey
        return displayMonth.format(parsed)
    }

    fun formatRupiah(amount: Long): String {
        val formatted = rupiahFormat.format(amount)
        return formatted.replace("Rp", "Rp ").replace("  ", " ")
    }

    fun formatRupiahCompact(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            abs >= 1_000_000L -> "${sign}Rp ${String.format(Locale.US, "%.1f", abs / 1_000_000.0).replace('.', ',')} jt"
            abs >= 1_000L -> "${sign}Rp ${abs / 1_000L} rb"
            else -> "${sign}Rp $abs"
        }
    }

    fun dayName(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Senin"
        2 -> "Selasa"
        3 -> "Rabu"
        4 -> "Kamis"
        5 -> "Jumat"
        else -> "Hari $dayOfWeek"
    }

    fun isValidIsoDate(input: String): Boolean {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(input.trim())) return false
        return runCatching {
            isoFormat.apply { isLenient = false }.parse(input.trim()) != null
        }.getOrDefault(false)
    }

    /**
     * Menghitung sisa hari menuju ulang tahun berikutnya dari tanggal lahir YYYY-MM-DD.
     */
    fun daysUntilBirthday(birthDateIso: String): Int? {
        val parts = birthDateIso.split("-")
        if (parts.size != 3) return null
        val month = parts[1].toIntOrNull()?.minus(1) ?: return null
        val day = parts[2].toIntOrNull() ?: return null

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val next = Calendar.getInstance().apply {
            set(Calendar.YEAR, today.get(Calendar.YEAR))
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (next.before(today)) {
            next.add(Calendar.YEAR, 1)
        }
        val diffMs = next.timeInMillis - today.timeInMillis
        return (diffMs / (1000L * 60L * 60L * 24L)).toInt()
    }

    fun ageFromBirthDate(birthDateIso: String): Int? {
        val parts = birthDateIso.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull()?.minus(1) ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - y
        if (today.get(Calendar.MONTH) < m ||
            (today.get(Calendar.MONTH) == m && today.get(Calendar.DAY_OF_MONTH) < d)
        ) {
            age--
        }
        return age.coerceAtLeast(0)
    }

    fun shortDateFromTodayOffset(year: Int, daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        val m = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        val d = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        return "$year-$m-$d"
    }

    fun currentWeekdays(count: Int = 10): List<String> {
        val results = mutableListOf<String>()
        val cal = Calendar.getInstance()
        while (results.size < count) {
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) {
                results.add(isoFormat.format(cal.time))
            }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return results
    }

    fun sanitizeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
