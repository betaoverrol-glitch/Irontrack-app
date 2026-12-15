package com.example.domain

import java.util.Calendar
import java.util.Locale

data class EthiopianDate(
    val year: Int,
    val month: Int, // 1..13
    val day: Int    // 1..30 (or 1..5/6 for Pagume)
) {
    val monthName: String
        get() = ETHIOPIAN_MONTHS.getOrElse(month - 1) { "Pagume" }

    val shortMonthName: String
        get() = ETHIOPIAN_MONTHS_SHORT.getOrElse(month - 1) { "Pag" }

    fun formatFull(): String = "$monthName $day, $year E.C."
    fun formatShort(): String = "$shortMonthName $day, $year"

    companion object {
        val ETHIOPIAN_MONTHS = listOf(
            "Meskerem", "Tikimt", "Hidar", "Tahsas",
            "Tir", "Yekatit", "Megabit", "Miyazya",
            "Ginbot", "Sene", "Hamle", "Nehase", "Pagume"
        )
        val ETHIOPIAN_MONTHS_SHORT = listOf(
            "Mes", "Tik", "Hid", "Tah",
            "Tir", "Yek", "Meg", "Miy",
            "Gin", "Sen", "Ham", "Neh", "Pag"
        )
    }
}

data class GregorianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) {
    fun toDateKey(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    val monthName: String
        get() = GREGORIAN_MONTHS.getOrElse(month - 1) { "" }

    val shortMonthName: String
        get() = monthName.take(3)

    fun formatFull(): String = "$monthName $day, $year"
    fun formatShort(): String = "$shortMonthName $day, $year"

    companion object {
        val GREGORIAN_MONTHS = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        fun parseKey(key: String): GregorianDate? {
            val parts = key.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            return GregorianDate(y, m, d)
        }
    }
}

object EthiopianCalendarConverter {
    private const val JD_EPOCH_OFFSET_AMETE_MIHRET = 1723856

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun dateKeyDaysAgo(daysAgo: Int, fromKey: String = todayKey()): String {
        val g = GregorianDate.parseKey(fromKey) ?: return fromKey
        val jdn = gregorianToJdn(g.year, g.month, g.day) - daysAgo
        return jdnToGregorian(jdn).toDateKey()
    }

    fun dateKeyFromMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun gregorianToJdn(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Int): GregorianDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return GregorianDate(year, month, day)
    }

    fun gregorianToEthiopian(date: GregorianDate): EthiopianDate {
        val jdn = gregorianToJdn(date.year, date.month, date.day)
        return jdnToEthiopian(jdn)
    }

    fun jdnToEthiopian(jdn: Int): EthiopianDate {
        val r = (jdn - JD_EPOCH_OFFSET_AMETE_MIHRET) % 1461
        val n = (r % 365) + 365 * (r / 1460)
        val year = 4 * ((jdn - JD_EPOCH_OFFSET_AMETE_MIHRET) / 1461) + (r / 365) - (r / 1460)
        val month = (n / 30) + 1
        val day = (n % 30) + 1
        return EthiopianDate(year, month, day)
    }

    fun ethiopianToJdn(date: EthiopianDate): Int {
        return (JD_EPOCH_OFFSET_AMETE_MIHRET + 365) +
            365 * (date.year - 1) +
            (date.year / 4) +
            30 * date.month +
            date.day - 31
    }

    fun ethiopianToGregorian(date: EthiopianDate): GregorianDate {
        return jdnToGregorian(ethiopianToJdn(date))
    }

    fun isEthiopianLeapYear(ethYear: Int): Boolean = ethYear % 4 == 3

    fun daysInEthiopianMonth(ethYear: Int, ethMonth: Int): Int {
        return if (ethMonth == 13) {
            if (isEthiopianLeapYear(ethYear)) 6 else 5
        } else {
            30
        }
    }

    fun daysInGregorianMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
            else -> 30
        }
    }

    /**
     * Day of week where 0 = Monday .. 6 = Sunday
     */
    fun dayOfWeekFromJdn(jdn: Int): Int {
        return ((jdn % 7) + 7) % 7
    }

    fun formatDateKey(dateKey: String, calendarSystem: CalendarSystem, short: Boolean = false): String {
        val greg = GregorianDate.parseKey(dateKey) ?: return dateKey
        return when (calendarSystem) {
            CalendarSystem.ETHIOPIAN -> {
                val eth = gregorianToEthiopian(greg)
                if (short) eth.formatShort() else eth.formatFull()
            }
            CalendarSystem.GREGORIAN -> {
                if (short) greg.formatShort() else greg.formatFull()
            }
        }
    }

    fun daysBetween(startKey: String, endKey: String): Int {
        val s = GregorianDate.parseKey(startKey) ?: return 0
        val e = GregorianDate.parseKey(endKey) ?: return 0
        return gregorianToJdn(e.year, e.month, e.day) - gregorianToJdn(s.year, s.month, s.day)
    }
}
