package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val idLocale = Locale("id", "ID")
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)
    private val prettyFormat = SimpleDateFormat("d MMM yyyy", idLocale)
    private val fullPrettyFormat = SimpleDateFormat("EEEE, d MMMM yyyy", idLocale)
    private val monthPrettyFormat = SimpleDateFormat("MMMM yyyy", idLocale)
    private val timestampFormat = SimpleDateFormat("dd MMM HH:mm", idLocale)

    fun todayIso(): String = isoFormat.format(Date())

    fun currentMonth(): String = monthFormat.format(Date())

    fun currentTimestamp(): String = timestampFormat.format(Date())

    fun monthFromDate(isoDate: String): String =
        if (isoDate.length >= 7) isoDate.substring(0, 7) else currentMonth()

    fun parseIso(iso: String): Date? = runCatching { isoFormat.parse(iso) }.getOrNull()

    fun formatPretty(iso: String): String {
        val date = parseIso(iso) ?: return iso
        return prettyFormat.format(date)
    }

    fun formatFullPretty(iso: String): String {
        val date = parseIso(iso) ?: return iso
        return fullPrettyFormat.format(date)
    }

    fun formatMonthPretty(monthIso: String): String {
        val date = parseIso("$monthIso-01") ?: return monthIso
        return monthPrettyFormat.format(date)
    }

    fun shiftDays(iso: String, delta: Int): String {
        val cal = Calendar.getInstance()
        cal.time = parseIso(iso) ?: Date()
        cal.add(Calendar.DAY_OF_YEAR, delta)
        return isoFormat.format(cal.time)
    }

    fun shiftMonths(monthIso: String, delta: Int): String {
        val cal = Calendar.getInstance()
        cal.time = parseIso("$monthIso-01") ?: Date()
        cal.add(Calendar.MONTH, delta)
        return monthFormat.format(cal.time)
    }

    fun dayNameId(iso: String): String {
        val cal = Calendar.getInstance()
        cal.time = parseIso(iso) ?: Date()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            else -> "Minggu"
        }
    }

    fun isSchoolWeekday(iso: String): Boolean {
        val cal = Calendar.getInstance()
        cal.time = parseIso(iso) ?: Date()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        return dow != Calendar.SATURDAY && dow != Calendar.SUNDAY
    }

    /**
     * Returns all effective school days (Senin-Jumat, excluding holidays)
     * from startIso inclusive to endIso inclusive.
     */
    fun getEffectiveSchoolDays(
        startIso: String,
        endIso: String,
        holidays: Set<String>
    ): List<String> {
        val start = parseIso(startIso) ?: return emptyList()
        val end = parseIso(endIso) ?: return emptyList()
        if (start.after(end)) return emptyList()

        val result = mutableListOf<String>()
        val cal = Calendar.getInstance()
        cal.time = start
        while (!cal.time.after(end)) {
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val iso = isoFormat.format(cal.time)
            if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY && iso !in holidays) {
                result.add(iso)
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    /**
     * Returns next N effective school days starting strictly after afterIso, or starting at startIso if included.
     */
    fun getTodayOrPrevWeekday(): String {
        val cal = Calendar.getInstance()
        while (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
            cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
        ) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return isoFormat.format(cal.time)
    }

    fun formatRupiah(amount: Int): String {
        val fmt = NumberFormat.getNumberInstance(idLocale)
        return "Rp${fmt.format(amount)}"
    }

    fun normalizePhoneToWa(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("62") -> digits
            digits.startsWith("0") -> "62" + digits.drop(1)
            else -> digits
        }
    }
}
