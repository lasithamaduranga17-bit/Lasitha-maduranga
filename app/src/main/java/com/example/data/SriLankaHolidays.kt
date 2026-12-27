package com.example.data

import java.util.Calendar
import java.util.Locale

data class HolidayInfo(
    val dateKey: String, // YYYY-MM-DD
    val name: String,
    val isCustom: Boolean = false,
)

object SriLankaHolidays {
    const val MIN_SUPPORTED_YEAR = 1900
    const val MAX_SUPPORTED_YEAR = 2999

    val MONTH_NAMES: List<Pair<Int, String>> = listOf(
        1 to "January (ජනවාරි)",
        2 to "February (පෙබරවාරි)",
        3 to "March (මාර්තු)",
        4 to "April (අප්‍රේල්)",
        5 to "May (මැයි)",
        6 to "June (ජූනි)",
        7 to "July (ජූලි)",
        8 to "August (අගෝස්තු)",
        9 to "September (සැප්තැම්බර්)",
        10 to "October (ඔක්තෝබර්)",
        11 to "November (නොවැම්බර්)",
        12 to "December (දෙසැම්බර්)",
    )

    private val VERIFIED_HOLIDAYS: Map<String, String> = mapOf(
        // --- 2026 Official Sri Lanka Public & Poya Holidays ---
        "2026-01-03" to "Duruthu Full Moon Poya Day (දුරුතු පෝය)",
        "2026-01-15" to "Tamil Thai Pongal Day (තෛපොංගල් දිනය)",
        "2026-02-01" to "Nawam Full Moon Poya Day (නවම් පෝය)",
        "2026-02-04" to "Independence Day (නිදහස් දිනය)",
        "2026-02-15" to "Maha Sivarathri Day (මහා ශිවරාත්‍රී)",
        "2026-03-02" to "Medin Full Moon Poya Day (මැදින් පෝය)",
        "2026-03-21" to "Id-Ul-Fitr / Ramazan (රාමසාන්)",
        "2026-04-01" to "Bak Full Moon Poya Day (බක් පෝය)",
        "2026-04-03" to "Good Friday (මහ සිකුරාදා)",
        "2026-04-13" to "Day Prior to New Year (අලුත් අවුරුදු පෙර දිනය)",
        "2026-04-14" to "Sinhala & Tamil New Year (සිංහල හා දෙමළ අලුත් අවුරුද්ද)",
        "2026-05-01" to "Vesak Poya & May Day (වෙසක් පෝය / මැයි දිනය)",
        "2026-05-02" to "Day Following Vesak Poya (වෙසක් පසු දිනය)",
        "2026-05-28" to "Id-Ul-Alha / Hadji (හජ්ජි උත්සවය)",
        "2026-05-30" to "Adhi Poson Full Moon Poya (අධි පොසොන් පෝය)",
        "2026-06-29" to "Poson Full Moon Poya Day (පොසොන් පෝය)",
        "2026-07-29" to "Esala Full Moon Poya Day (ඇසළ පෝය)",
        "2026-08-26" to "Milad-Un-Nabi (නබි නායකතුමාගේ උපන් දිනය)",
        "2026-08-27" to "Nikini Full Moon Poya Day (නිකිණි පෝය)",
        "2026-09-26" to "Binara Full Moon Poya Day (බිනර පෝය)",
        "2026-10-25" to "Vap Full Moon Poya Day (වප් පෝය)",
        "2026-11-08" to "Deepavali Festival Day (දීපාවලී)",
        "2026-11-24" to "Il Full Moon Poya Day (ඉල් පෝය)",
        "2026-12-23" to "Unduvap Full Moon Poya Day (උඳුවප් පෝය)",
        "2026-12-25" to "Christmas Day (නත්තල් දිනය)",

        // --- 2027 Official Sri Lanka Public & Poya Holidays ---
        "2027-01-15" to "Tamil Thai Pongal Day (තෛපොංගල් දිනය)",
        "2027-01-22" to "Duruthu Full Moon Poya Day (දුරුතු පෝය)",
        "2027-02-04" to "Independence Day (නිදහස් දිනය)",
        "2027-02-20" to "Nawam Full Moon Poya Day (නවම් පෝය)",
        "2027-03-06" to "Maha Sivarathri Day (මහා ශිවරාත්‍රී)",
        "2027-03-10" to "Id-Ul-Fitr / Ramazan (රාමසාන්)",
        "2027-03-22" to "Medin Full Moon Poya Day (මැදින් පෝය)",
        "2027-03-26" to "Good Friday (මහ සිකුරාදා)",
        "2027-04-13" to "Day Prior to New Year (අලුත් අවුරුදු පෙර දිනය)",
        "2027-04-14" to "Sinhala & Tamil New Year (සිංහල හා දෙමළ අලුත් අවුරුද්ද)",
        "2027-04-20" to "Bak Full Moon Poya Day (බක් පෝය)",
        "2027-05-01" to "May Day (මැයි දිනය)",
        "2027-05-17" to "Id-Ul-Alha / Hadji (හජ්ජි උත්සවය)",
        "2027-05-19" to "Vesak Full Moon Poya Day (වෙසක් පෝය)",
        "2027-05-20" to "Day Following Vesak Poya (වෙසක් පසු දිනය)",
        "2027-06-18" to "Poson Full Moon Poya Day (පොසොන් පෝය)",
        "2027-07-18" to "Esala Full Moon Poya Day (ඇසළ පෝය)",
        "2027-08-15" to "Milad-Un-Nabi (නබි නායකතුමාගේ උපන් දිනය)",
        "2027-08-16" to "Nikini Full Moon Poya Day (නිකිණි පෝය)",
        "2027-09-15" to "Binara Full Moon Poya Day (බිනර පෝය)",
        "2027-10-15" to "Vap Full Moon Poya Day (වප් පෝය)",
        "2027-10-28" to "Deepavali Festival Day (දීපාවලී)",
        "2027-11-13" to "Il Full Moon Poya Day (ඉල් පෝය)",
        "2027-12-13" to "Unduvap Full Moon Poya Day (උඳුවප් පෝය)",
        "2027-12-25" to "Christmas Day (නත්තල් දිනය)",
    )

    // Fixed annual Sri Lanka statutory public holidays applied to all years outside verified 2026–2027 map
    private val FIXED_ANNUAL_HOLIDAYS: Map<Pair<Int, Int>, String> = mapOf(
        (1 to 15) to "Tamil Thai Pongal Day (තෛපොංගල් දිනය)",
        (2 to 4) to "Independence Day (නිදහස් දිනය)",
        (4 to 13) to "Day Prior to New Year (අලුත් අවුරුදු පෙර දිනය)",
        (4 to 14) to "Sinhala & Tamil New Year (සිංහල හා දෙමළ අලුත් අවුරුද්ද)",
        (5 to 1) to "May Day (මැයි දිනය)",
        (12 to 25) to "Christmas Day (නත්තල් දිනය)",
    )

    fun dateKey(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun isSunday(year: Int, month: Int, day: Int): Boolean {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, day)
        return cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
    }

    fun dayShortLabel(year: Int, month: Int, day: Int): String {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, day)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "S"
            Calendar.MONDAY -> "M"
            Calendar.TUESDAY -> "T"
            Calendar.WEDNESDAY -> "W"
            Calendar.THURSDAY -> "T"
            Calendar.FRIDAY -> "F"
            Calendar.SATURDAY -> "S"
            else -> ""
        }
    }

    fun getHolidayForDate(
        year: Int,
        month: Int,
        day: Int,
        customHolidays: Map<String, CustomHoliday> = emptyMap(),
    ): HolidayInfo? {
        val key = dateKey(year, month, day)
        customHolidays[key]?.let {
            return HolidayInfo(dateKey = key, name = it.name, isCustom = true)
        }
        VERIFIED_HOLIDAYS[key]?.let {
            return HolidayInfo(dateKey = key, name = it, isCustom = false)
        }
        FIXED_ANNUAL_HOLIDAYS[month to day]?.let {
            return HolidayInfo(dateKey = key, name = it, isCustom = false)
        }
        return null
    }

    fun getHolidaysInMonth(
        year: Int,
        month: Int,
        customHolidays: List<CustomHoliday> = emptyList(),
    ): List<Pair<Int, HolidayInfo>> {
        val customMap = customHolidays.associateBy { it.dateKey }
        val totalDays = daysInMonth(year, month)
        val result = mutableListOf<Pair<Int, HolidayInfo>>()
        for (d in 1..totalDays) {
            getHolidayForDate(year, month, d, customMap)?.let { info ->
                result.add(d to info)
            }
        }
        return result
    }

    fun monthLabel(month: Int): String =
        MONTH_NAMES.firstOrNull { it.first == month }?.second ?: "Month $month"
}
